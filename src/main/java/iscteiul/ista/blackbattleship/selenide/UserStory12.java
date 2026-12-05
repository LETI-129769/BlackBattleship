package iscteiul.ista.blackbattleship.selenide;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import org.openqa.selenium.TimeoutException;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.Wait;
import static com.codeborne.selenide.Selenide.sleep;

/**
 * Page Object em Selenide para a User Story 12:
 * Valida a disponibilidade, seleção, consumo e disparo de diferentes tipos de mísseis
 * e respetivas áreas de impacto.
 */
public class UserStory12 {

    private final ElementsCollection enemyCells = $$(".opponent td[class*='cell-']");
    private final SelenideElement turnIndicator = $(".opponent .header");
    private final ElementsCollection impactedCells = $$(".opponent td[class*='cell-']:has(.hit, .no-hit)");
    private final ElementsCollection hitCells = $$(".opponent td[class*='cell-']:has(.hit)");
    private final ElementsCollection giftCells = $$(".opponent td[class*='cell-']:has(svg[data-icon='question'])");

    private final SelenideElement weaponsPanel = $("#player_weapons");
    private final ElementsCollection weaponButtons = $$("#player_weapons button");
    private final SelenideElement simpleMissileBtn = $("#player_weapons button:nth-of-type(1)");
    private final SelenideElement largeMissileBtn = $("#player_weapons button:nth-of-type(2)");
    private final SelenideElement rainMissileBtn = $("#player_weapons button:nth-of-type(3)");
    private final SelenideElement nuclearMissileBtn = $("#player_weapons button:nth-of-type(4)");

    private static final String HIT_OR_MISS_MARKER = ".hit, .no-hit";
    private String ultimoMissilSelecionado = "simple";

    private boolean botaoEstaSelecionado(SelenideElement btn) {
        return btn.exists() && btn.has(cssClass("is-selected"));
    }

    /**
     * Seleciona um míssil, confirma que ficou selecionado no painel de armas,
     * dispara sobre a célula alvo e devolve o total de novas células impactadas
     * (incluindo impactos aleatórios subsequentes no caso do míssil {@code rain}).
     *
     * @param tipo      nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @param cellIndex índice da célula alvo no tabuleiro inimigo.
     * @return número de novas células impactadas por este ataque.
     */
    public int usarMissilEContarCelulasImpactadas(String tipo, int cellIndex) {
        esperarTurnoDoJogador();

        boolean missilDeArea = !"simple".equalsIgnoreCase(tipo);
        SelenideElement btn = obterBotaoMissil(tipo).shouldBe(visible, enabled);

        btn.scrollIntoView("{block: 'center'}").click();
        ultimoMissilSelecionado = tipo.toLowerCase();
        sleep(400);

        if (!botaoEstaSelecionado(btn)) {
            btn.shouldBe(visible, enabled).click();
            sleep(400);
        }

        int impactadasAntes = contarCelulasImpactadas();
        int hitsAntes = contarCelulasAcertadas();

        clicarCelulaComScroll(cellIndex);

        int novasImpactadas = aguardarEstabilizacaoImpactos(impactadasAntes, missilDeArea);

        System.out.println("[INFO US12] Míssil='" + ultimoMissilSelecionado
                + "' | Alvo=" + cellIndex
                + " | ImpactadasAntes=" + impactadasAntes
                + " | Células novas impactadas=" + novasImpactadas);

        if (missilDeArea && novasImpactadas <= 1) {
            imprimirDebugArmas(cellIndex, impactadasAntes, novasImpactadas);
        }

        int hitsDepois = contarCelulasAcertadas();
        if (novasImpactadas > 0 && hitsDepois == hitsAntes) {
            aguardarPassagemDeTurnoParaRobot();
        }

        return Math.max(0, novasImpactadas);
    }

    /**
     * Abre o jogo e inicia uma partida contra o computador.
     */
    public void iniciarPartida() {
        GameSetupHelper.iniciarPartidaContraRobot();
        weaponsPanel.shouldBe(visible, Duration.ofSeconds(15));
        esperarTurnoDoJogador();
    }

    /**
     * Verifica se todos os 4 tipos de mísseis estão visíveis no painel de armas.
     *
     * @return {@code true} se míssil simples, grande, chuva de mísseis e nuclear estiverem visíveis.
     */
    public boolean todosOsTiposDeMisseisEstaoVisiveis() {
        try {
            weaponsPanel.shouldBe(visible, Duration.ofSeconds(15));
        } catch (UIAssertionError e) {
            return false;
        }
        return simpleMissileBtn.isDisplayed()
                && largeMissileBtn.isDisplayed()
                && rainMissileBtn.isDisplayed()
                && nuclearMissileBtn.isDisplayed();
    }

    /**
     * Verifica se um determinado tipo de míssil está ativo/disponível para seleção.
     *
     * @param tipo nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @return {@code true} se o botão estiver visível, habilitado e com munição disponível.
     */
    public boolean missilEstaDisponivel(String tipo) {
        SelenideElement btn = obterBotaoMissil(tipo);
        if (!btn.exists() || !btn.isDisplayed()) {
            return false;
        }

        boolean desativado = !btn.isEnabled()
                || btn.has(cssClass("disabled"))
                || "true".equalsIgnoreCase(btn.getAttribute("aria-disabled"));
        if (desativado) {
            return false;
        }

        if (!"simple".equalsIgnoreCase(tipo)) {
            String digits = btn.getText().replaceAll("\\D+", "");
            if (!digits.isEmpty() && Integer.parseInt(digits) <= 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Devolve a quantidade disponível de um determinado tipo de míssil durante o turno do jogador.
     *
     * @param tipo nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @return quantidade de munições disponíveis (ou {@code 0} se estiver indisponível).
     */
    public int obterQuantidadeMissil(String tipo) {
        esperarTurnoDoJogador();
        if (!missilEstaDisponivel(tipo)) {
            return 0;
        }
        String digits = obterBotaoMissil(tipo).getText().replaceAll("\\D+", "");
        return digits.isEmpty() ? 1 : Integer.parseInt(digits);
    }

    /**
     * Devolve um míssil especial disponível, dando prioridade a tipos diferentes de {@code tipoAEvitar}
     * (por exemplo, prefere {@code "rain"} ou {@code "nuclear"} face a {@code "large"}).
     *
     * @param tipoAEvitar tipo já testado que deve ter menor prioridade (pode ser {@code null}).
     * @return tipo do míssil especial disponível, ou {@code null} se nenhum estiver disponível.
     */
    public String obterMissilEspecialDisponivel(String tipoAEvitar) {
        String[] ordem = new String[]{"rain", "nuclear", "large"};
        String fallback = null;
        for (String tipo : ordem) {
            if (missilEstaDisponivel(tipo)) {
                if (tipoAEvitar == null || !tipo.equalsIgnoreCase(tipoAEvitar)) {
                    return tipo;
                }
                fallback = tipo;
            }
        }
        return fallback;
    }

    /**
     * Continua a partida recolhendo presentes ({@code ?}) e disparando mísseis simples
     * até que um dos tipos de mísseis pendentes (ex.: {@code "rain"} ou {@code "nuclear"})
     * fique disponível.
     *
     * @param tiposPendentes lista de tipos de mísseis ainda por testar.
     * @return o primeiro tipo da lista que ficar disponível, ou {@code null} se a partida terminar antes.
     */
    public String desbloquearMissilEntre(List<String> tiposPendentes) {
        esperarTurnoDoJogador();
        String disponivel = obterPrimeiroDisponivel(tiposPendentes);
        if (disponivel != null) {
            return disponivel;
        }

        int totalCells = enemyCells.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15)).size();

        for (int i = 0; i < totalCells; i++) {
            try {
                esperarTurnoDoJogador();
            } catch (UIAssertionError e) {
                break;
            }

            disponivel = obterPrimeiroDisponivel(tiposPendentes);
            if (disponivel != null) {
                return disponivel;
            }

            if (existemPresentesNoTabuleiro()) {
                recolherPresente(tiposPendentes);
                disponivel = obterPrimeiroDisponivel(tiposPendentes);
                if (disponivel != null) {
                    return disponivel;
                }
                continue;
            }

            if (i >= enemyCells.size() || celulaJaDisparada(enemyCells.get(i))) {
                continue;
            }

            usarMissilEContarCelulasImpactadas("simple", i);
        }

        return obterPrimeiroDisponivel(tiposPendentes);
    }

    /**
     * Seleciona um tipo de míssil no painel de armas durante o turno do jogador.
     *
     * @param tipo nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     */
    public void selecionarMissil(String tipo) {
        esperarTurnoDoJogador();
        SelenideElement btn = obterBotaoMissil(tipo).shouldBe(visible, enabled);
        btn.scrollIntoView("{block: 'center'}").click();
        ultimoMissilSelecionado = tipo.toLowerCase();
        sleep(700);
    }

    /**
     * Procura uma célula livre no interior do tabuleiro (preferencialmente com toda a vizinhança 3x3 livre)
     * para maximizar a área útil de um míssil especial.
     *
     * @return índice da célula escolhida, ou {@code 55} como fallback.
     */
    public int encontrarCelulaAlvoParaArea() {
        int total = enemyCells.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15)).size();
        int lado = (int) Math.round(Math.sqrt(total));

        if (lado * lado == total && lado >= 5) {
            for (int r = 2; r < lado - 2; r++) {
                for (int c = 2; c < lado - 2; c++) {
                    if (vizinhancaLivre(lado, r, c)) {
                        return r * lado + c;
                    }
                }
            }
            for (int r = 1; r < lado - 1; r++) {
                for (int c = 1; c < lado - 1; c++) {
                    int idx = r * lado + c;
                    if (!celulaJaDisparada(enemyCells.get(idx))) {
                        return idx;
                    }
                }
            }
        }

        for (int i = 0; i < total; i++) {
            if (!celulaJaDisparada(enemyCells.get(i))) {
                return i;
            }
        }
        return Math.min(55, total - 1);
    }

    /**
     * Dispara o míssil atualmente selecionado sobre uma célula do tabuleiro inimigo e devolve
     * quantas células novas foram atingidas por esse único ataque.
     *
     * @param cellIndex índice da célula alvo.
     * @return número de novas células impactadas pelo disparo.
     */
    public int dispararEContarCelulasImpactadas(int cellIndex) {
        int total = enemyCells.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15)).size();
        if (cellIndex < 0 || cellIndex >= total) {
            return 0;
        }

        esperarTurnoDoJogador();

        int impactadasAntes = contarCelulasImpactadas();
        int hitsAntes = contarCelulasAcertadas();
        boolean missilDeArea = !"simple".equalsIgnoreCase(ultimoMissilSelecionado);

        clicarCelulaComScroll(cellIndex);

        int novasImpactadas = aguardarEstabilizacaoImpactos(impactadasAntes, missilDeArea);

        if (novasImpactadas <= 0) {
            esperarTurnoDoJogador();
            selecionarMissil(ultimoMissilSelecionado);
            clicarCelulaComScroll(cellIndex);
            novasImpactadas = aguardarEstabilizacaoImpactos(impactadasAntes, missilDeArea);
        }

        System.out.println("[INFO US12] Míssil='" + ultimoMissilSelecionado
                + "' | Alvo=" + cellIndex
                + " | Células novas impactadas=" + novasImpactadas);

        if (missilDeArea && novasImpactadas <= 1) {
            imprimirDebugArmas(cellIndex, impactadasAntes, novasImpactadas);
        }

        int hitsDepois = contarCelulasAcertadas();
        if (novasImpactadas > 0 && hitsDepois == hitsAntes) {
            aguardarPassagemDeTurnoParaRobot();
        }

        return Math.max(0, novasImpactadas);
    }

    private String obterPrimeiroDisponivel(List<String> tipos) {
        for (String tipo : tipos) {
            if (missilEstaDisponivel(tipo)) {
                return tipo;
            }
        }
        return null;
    }

    private void recolherPresente(List<String> tiposPendentes) {
        esperarTurnoDoJogador();
        int impactadasAntes = contarCelulasImpactadas();
        int hitsAntes = contarCelulasAcertadas();

        SelenideElement gift = giftCells.filter(visible).first().shouldBe(visible, enabled);
        gift.scrollIntoView("{block: 'center'}").click();

        try {
            Wait().withTimeout(Duration.ofSeconds(5))
                    .until(d -> obterPrimeiroDisponivel(tiposPendentes) != null
                            || contarCelulasImpactadas() > impactadasAntes);
        } catch (TimeoutException ignored) {
            // Segue o fluxo normal
        }

        sleep(600);
        if (contarCelulasAcertadas() == hitsAntes) {
            aguardarPassagemDeTurnoParaRobot();
        }
    }

    private void clicarCelulaComScroll(int cellIndex) {
        enemyCells.get(cellIndex).scrollIntoView("{block: 'center'}").click();
    }

    private int aguardarEstabilizacaoImpactos(int impactadasAntes, boolean missilDeArea) {
        try {
            Wait().withTimeout(Duration.ofSeconds(8))
                    .until(d -> contarCelulasImpactadas() > impactadasAntes);
        } catch (TimeoutException e) {
            return 0;
        }

        int ultimoTotal = contarCelulasImpactadas();
        int verificacoesEstaveis = 0;
        int verificacoesForaDoTurno = 0;
        long tempoMax = missilDeArea ? 12000 : 4000;
        long inicio = System.currentTimeMillis();

        while (System.currentTimeMillis() - inicio < tempoMax) {
            sleep(400);
            int atual = contarCelulasImpactadas();
            if (atual > ultimoTotal) {
                ultimoTotal = atual;
                verificacoesEstaveis = 0;
                verificacoesForaDoTurno = 0;
            } else {
                verificacoesEstaveis++;
                int diferenca = ultimoTotal - impactadasAntes;

                if (missilDeArea && diferenca <= 1) {
                    if (!eTurnoDoJogador()) {
                        verificacoesForaDoTurno++;
                        if (verificacoesForaDoTurno >= 3) {
                            break;
                        }
                    } else {
                        verificacoesForaDoTurno = 0;
                        if (verificacoesEstaveis >= 15) {
                            break;
                        }
                    }
                } else {
                    int limite = missilDeArea ? 4 : 2;
                    if (verificacoesEstaveis >= limite) {
                        break;
                    }
                }
            }
        }

        return ultimoTotal - impactadasAntes;
    }

    private boolean vizinhancaLivre(int lado, int row, int col) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int idx = (row + dr) * lado + (col + dc);
                if (celulaJaDisparada(enemyCells.get(idx))) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean existemPresentesNoTabuleiro() {
        return !giftCells.filter(visible).isEmpty();
    }

    private int contarCelulasImpactadas() {
        return impactedCells.size();
    }

    private int contarCelulasAcertadas() {
        return hitCells.size();
    }

    private boolean celulaJaDisparada(SelenideElement cell) {
        return cell.$(HIT_OR_MISS_MARKER).exists();
    }

    private SelenideElement obterBotaoMissil(String tipo) {
        return switch (tipo.toLowerCase()) {
            case "large" -> largeMissileBtn;
            case "rain" -> rainMissileBtn;
            case "nuclear" -> nuclearMissileBtn;
            default -> simpleMissileBtn;
        };
    }

    private boolean eTurnoDoJogador() {
        return turnIndicator.exists() && turnIndicator.has(cssClass("attack"));
    }

    private void esperarTurnoDoJogador() {
        turnIndicator.shouldHave(cssClass("attack"), Duration.ofSeconds(15));
        sleep(500);
    }

    private void aguardarPassagemDeTurnoParaRobot() {
        try {
            turnIndicator.shouldNotHave(cssClass("attack"), Duration.ofSeconds(2));
        } catch (UIAssertionError ignored) {
            // Se o robot jogou demasiado rápido, continua
        }
    }

    private void imprimirDebugArmas(int cellIndex, int impactadasAntes, int novasImpactadas) {
        System.out.println("[DEBUG US12] Míssil=" + ultimoMissilSelecionado
                + " | Alvo=" + cellIndex
                + " | ImpactadasAntes=" + impactadasAntes
                + " | NovasImpactadas=" + novasImpactadas
                + " | TurnoJogador=" + eTurnoDoJogador());
        for (SelenideElement btn : weaponButtons) {
            System.out.println("[DEBUG US12] Botão -> enabled=" + btn.isEnabled()
                    + " | class=" + btn.getAttribute("class")
                    + " | text=" + btn.getText());
        }
    }
}