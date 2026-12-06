package testSuite129797_UserStories9to12.pages;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ElementsCollection;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.visible;

import com.codeborne.selenide.ex.UIAssertionError;
import org.openqa.selenium.TimeoutException;
import java.util.Objects;

import static com.codeborne.selenide.Condition.exist;

import org.openqa.selenium.StaleElementReferenceException;

import static com.codeborne.selenide.Condition.interactable;
import static com.codeborne.selenide.Selenide.*;

import java.util.List;

// page_url = https://papergames.io/en/battleship
public class BattleBoardPage {

    // Page Factory: localizadores declarados com @FindBy
    @FindBy(css = ".opponent td[class*='cell-']")
    private ElementsCollection enemyCells;

    @FindBy(css = ".opponent .header")
    private SelenideElement turnIndicator;

    @FindBy(css = ".opponent td[class*='cell-']:has(svg[data-icon='question'])")
    private ElementsCollection giftCells;

    @FindBy(css = "#player_weapons button")
    private ElementsCollection weaponButtons;

    @FindBy(css = ".opponent td[class*='cell-']:has(.hit, .no-hit)")
    private ElementsCollection impactedCells;

    @FindBy(css = ".opponent td[class*='cell-']:has(.hit)")
    private ElementsCollection hitCells;

    @FindBy(id = "player_weapons")
    private SelenideElement weaponsPanel;

    @FindBy(css = "#player_weapons button:nth-of-type(1)")
    private SelenideElement simpleMissileBtn;

    @FindBy(css = "#player_weapons button:nth-of-type(2)")
    private SelenideElement largeMissileBtn;

    @FindBy(css = "#player_weapons button:nth-of-type(3)")
    private SelenideElement rainMissileBtn;

    @FindBy(css = "#player_weapons button:nth-of-type(4)")
    private SelenideElement nuclearMissileBtn;

    private String ultimoMissilSelecionado = "simple";

    /**
     * Aguarda que o painel de armas fique visível e que seja o turno do jogador.
     */
    public void aguardarPainelArmasVisivel() {
        weaponsPanel.shouldBe(visible, Duration.ofSeconds(15));
        esperarTurnoEstavel();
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
     * Verifica se um determinado tipo de míssil está ativo e com munição disponível.
     *
     * @param tipo nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @return {@code true} se o botão estiver visível, habilitado e com munição disponível.
     */
    public boolean missilEstaDisponivel(String tipo) {
        try {
            SelenideElement btn = obterBotaoMissil(tipo);
            if (!btn.exists() || !btn.isDisplayed()) {
                return false;
            }
            String ariaDisabled = btn.getAttribute("aria-disabled");
            boolean desativado = !btn.isEnabled()
                    || btn.has(cssClass("disabled"))
                    || "true".equalsIgnoreCase(ariaDisabled);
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
        } catch (StaleElementReferenceException | UIAssertionError e) {
            return false;
        }
    }

    /**
     * Devolve a quantidade disponível de um determinado tipo de míssil durante o turno do jogador.
     *
     * @param tipo nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @return quantidade de munições disponíveis (ou {@code 0} se estiver indisponível).
     */
    public int obterQuantidadeMissil(String tipo) {
        esperarTurnoEstavel();
        if (!missilEstaDisponivel(tipo)) {
            return 0;
        }
        SelenideElement btn = obterBotaoMissil(tipo);
        String digits = btn.getText().replaceAll("\\D+", "");
        return digits.isEmpty() ? 1 : Integer.parseInt(digits);
    }

    /**
     * Devolve um míssil especial disponível, dando prioridade a tipos diferentes de {@code tipoAEvitar}.
     *
     * @param tipoAEvitar tipo já testado com menor prioridade (pode ser {@code null}).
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
     * Continua a partida recolhendo presentes (?) e disparando mísseis simples
     * até que um dos tipos de mísseis pendentes fique disponível.
     *
     * @param tiposPendentes lista de tipos de mísseis ainda por testar.
     * @return o primeiro tipo da lista que ficar disponível, ou {@code null} se a partida terminar antes.
     */
    public String desbloquearMissilEntre(List<String> tiposPendentes) {
        esperarTurnoEstavel();
        String disponivel = obterPrimeiroDisponivel(tiposPendentes);
        if (disponivel != null) {
            return disponivel;
        }

        enemyCells.shouldHave(sizeGreaterThan(0), Duration.ofSeconds(15));
        int totalCells = enemyCells.size();

        for (int i = 0; i < totalCells; i++) {
            try {
                esperarTurnoEstavel();
            } catch (UIAssertionError | TimeoutException e) {
                // Partida pode ter terminado entretanto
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
        esperarTurnoEstavel();
        SelenideElement btn = obterBotaoMissil(tipo);
        btn.shouldBe(interactable, Duration.ofSeconds(15))
                .scrollIntoView("{block: \"center\"}")
                .click();
        ultimoMissilSelecionado = tipo.toLowerCase();
        sleep(700);
    }

    /**
     * Seleciona um míssil, confirma que ficou selecionado, dispara sobre a célula alvo
     * e devolve o total de novas células impactadas.
     *
     * @param tipo      nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @param cellIndex índice da célula alvo no tabuleiro inimigo.
     * @return número de novas células impactadas por este ataque.
     */
    public int usarMissilEContarCelulasImpactadas(String tipo, int cellIndex) {
        esperarTurnoEstavel();

        boolean missilDeArea = !"simple".equalsIgnoreCase(tipo);
        SelenideElement btn = obterBotaoMissil(tipo);

        btn.shouldBe(interactable, Duration.ofSeconds(15))
                .scrollIntoView("{block: \"center\"}")
                .click();
        ultimoMissilSelecionado = tipo.toLowerCase();
        sleep(400);

        if (!botaoEstaSelecionado(btn)) {
            btn.shouldBe(interactable, Duration.ofSeconds(15)).click();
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
     * Procura uma célula livre no interior do tabuleiro (preferencialmente com vizinhança 3x3 livre)
     * para maximizar a área útil de um míssil especial.
     *
     * @return índice da célula escolhida, ou {@code 55} como fallback.
     */
    public int encontrarCelulaAlvoParaArea() {
        enemyCells.shouldHave(sizeGreaterThan(0), Duration.ofSeconds(15));
        ElementsCollection snapshot = enemyCells.snapshot();
        int total = snapshot.size();
        int lado = (int) Math.round(Math.sqrt(total));

        if (lado * lado == total && lado >= 5) {
            for (int r = 2; r < lado - 2; r++) {
                for (int c = 2; c < lado - 2; c++) {
                    if (vizinhancaLivre(snapshot, lado, r, c)) {
                        return r * lado + c;
                    }
                }
            }
            for (int r = 1; r < lado - 1; r++) {
                for (int c = 1; c < lado - 1; c++) {
                    int idx = r * lado + c;
                    if (!celulaJaDisparada(snapshot.get(idx))) {
                        return idx;
                    }
                }
            }
        }

        for (int i = 0; i < total; i++) {
            if (!celulaJaDisparada(snapshot.get(i))) {
                return i;
            }
        }
        return Math.min(55, total - 1);
    }

    /**
     * Dispara o míssil atualmente selecionado sobre uma célula do tabuleiro inimigo
     * e devolve quantas células novas foram atingidas por esse ataque.
     *
     * @param cellIndex índice da célula alvo.
     * @return número de novas células impactadas pelo disparo.
     */
    public int dispararEContarCelulasImpactadas(int cellIndex) {
        enemyCells.shouldHave(sizeGreaterThan(0), Duration.ofSeconds(15));
        if (cellIndex < 0 || cellIndex >= enemyCells.size()) {
            return 0;
        }

        esperarTurnoEstavel();

        int impactadasAntes = contarCelulasImpactadas();
        int hitsAntes = contarCelulasAcertadas();
        boolean missilDeArea = !"simple".equalsIgnoreCase(ultimoMissilSelecionado);

        clicarCelulaComScroll(cellIndex);

        int novasImpactadas = aguardarEstabilizacaoImpactos(impactadasAntes, missilDeArea);

        if (novasImpactadas <= 0) {
            esperarTurnoEstavel();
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

    private SelenideElement obterBotaoMissil(String tipo) {
        return switch (tipo.toLowerCase()) {
            case "large" -> largeMissileBtn;
            case "rain" -> rainMissileBtn;
            case "nuclear" -> nuclearMissileBtn;
            default -> simpleMissileBtn;
        };
    }

    private boolean botaoEstaSelecionado(SelenideElement btn) {
        try {
            return btn.exists() && btn.has(cssClass("is-selected"));
        } catch (StaleElementReferenceException | UIAssertionError e) {
            return false;
        }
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
        esperarTurnoEstavel();
        int impactadasAntes = contarCelulasImpactadas();
        int hitsAntes = contarCelulasAcertadas();

        SelenideElement gift = giftCells.filter(visible).first();
        gift.shouldBe(interactable, Duration.ofSeconds(15))
                .scrollIntoView("{block: \"center\"}")
                .click();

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
        enemyCells.get(cellIndex)
                .scrollIntoView("{block: \"center\"}")
                .click();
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

    private boolean vizinhancaLivre(ElementsCollection cells, int lado, int row, int col) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int idx = (row + dr) * lado + (col + dc);
                if (celulaJaDisparada(cells.get(idx))) {
                    return false;
                }
            }
        }
        return true;
    }

    private int contarCelulasImpactadas() {
        try {
            return impactedCells.size();
        } catch (StaleElementReferenceException e) {
            return impactedCells.size();
        }
    }

    private int contarCelulasAcertadas() {
        try {
            return hitCells.size();
        } catch (StaleElementReferenceException e) {
            return hitCells.size();
        }
    }

    private void esperarTurnoEstavel() {
        esperarTurnoDoJogador();
        sleep(500);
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

    /**
     * Avança a partida efetuando disparos normais até surgir pelo menos um presente (?)
     * no tabuleiro adversário.
     *
     * @return {@code true} se surgir um presente visível no tabuleiro; {@code false} caso contrário.
     */
    public boolean jogarAteAparecerPresente() {
        enemyCells.shouldHave(sizeGreaterThan(0), Duration.ofSeconds(15));
        int totalCells = enemyCells.size();

        for (int i = 0; i < totalCells; i++) {
            if (existemPresentesNoTabuleiro()) {
                return true;
            }

            if (ligacaoPerdida() || !aguardarTurnoDisponivel(15)) {
                return false;
            }

            // Volta a verificar após recuperar o turno, pois o '?' costuma aparecer entre jogadas
            if (existemPresentesNoTabuleiro()) {
                return true;
            }

            SelenideElement cell = enemyCells.get(i);
            if (celulaJaDisparada(cell)) {
                continue;
            }

            try {
                sleep(300); // Ritmo ligeiro para evitar rate-limit/queda do WebSocket
                String htmlAntes = cell.innerHtml();
                cell.scrollIntoView("{block: \"center\"}").click();

                boolean mudou = aguardarAlteracaoCelula(i, htmlAntes);
                if (!mudou) {
                    if (ligacaoPerdida() || !aguardarTurnoDisponivel(10)) {
                        return false;
                    }
                    if (existemPresentesNoTabuleiro()) {
                        return true;
                    }
                    cell.scrollIntoView("{block: \"center\"}").click();
                    aguardarAlteracaoCelula(i, htmlAntes);
                }

                if (existemPresentesNoTabuleiro()) {
                    return true;
                }

                if (!celulaAcertada(cell)) {
                    aguardarPassagemDeTurnoParaRobot();
                }
            } catch (UIAssertionError e) {
                if (ligacaoPerdida()) {
                    return false;
                }
                throw e;
            }
        }

        return existemPresentesNoTabuleiro();
    }

    /**
     * Verifica se existem presentes visíveis no tabuleiro inimigo.
     *
     * @return {@code true} se houver pelo menos um presente disponível.
     */
    public boolean existemPresentesNoTabuleiro() {
        try {
            return !giftCells.filter(visible).isEmpty();
        } catch (StaleElementReferenceException e) {
            return !giftCells.filter(visible).isEmpty();
        }
    }

    /**
     * Conta a quantidade atual de armas especiais disponíveis no inventário do jogador.
     *
     * @return total de armas especiais disponíveis.
     */
    public int obterTotalArmasAdicionais() {
        int total = 0;
        int totalBotoes = weaponButtons.size();

        // Começa no índice 1 para ignorar o botão 0 (tiro simples default)
        for (int i = 1; i < totalBotoes; i++) {
            SelenideElement btn = weaponButtons.get(i);
            boolean desativado = !btn.isEnabled() || btn.has(cssClass("disabled"));
            if (!btn.isDisplayed() || desativado) {
                continue;
            }
            String digits = btn.getText().replaceAll("\\D+", "");
            total += digits.isEmpty() ? 1 : Integer.parseInt(digits);
        }
        return total;
    }

    /**
     * Dispara sobre o primeiro presente visível no tabuleiro para o recolher
     * e aguarda pela atualização do inventário de armas.
     */
    public void dispararEmPresente() {
        esperarTurnoDoJogador();
        int armasAntes = obterTotalArmasAdicionais();

        SelenideElement gift = giftCells.filter(visible).first();
        gift.shouldBe(interactable, Duration.ofSeconds(15))
                .scrollIntoView("{block: \"center\"}")
                .click();

        try {
            Wait().withTimeout(Duration.ofSeconds(5))
                    .until(d -> obterTotalArmasAdicionais() > armasAntes);
        } catch (TimeoutException ignored) {
            System.out.println("[DEBUG US11] Armas não aumentaram após disparar no presente. Total botões em #player_weapons: "
                    + weaponButtons.size());
            for (SelenideElement btn : weaponButtons) {
                System.out.println("[DEBUG US11] Botão arma -> enabled=" + btn.isEnabled()
                        + " | class=" + btn.getAttribute("class")
                        + " | text=" + btn.getText());
            }
        }
    }

    /**
     * Verifica se o indicador de turno pertence atualmente ao jogador.
     *
     * @return {@code true} se for o turno de ataque do jogador.
     */
    public boolean eTurnoDoJogador() {
        return turnIndicator.should(exist).has(cssClass("attack"));
    }

    /**
     * Dispara sobre células livres do tabuleiro adversário em padrão de xadrez
     * (garante atingir qualquer navio em metade das jogadas) até obter um acerto.
     *
     * @return índice da célula onde ocorreu o acerto, ou {@code -1} se a partida terminar antes.
     */
    public int dispararAteAcertarNavio() {
        enemyCells.shouldHave(sizeGreaterThan(0), Duration.ofSeconds(15));
        int totalCells = enemyCells.size();
        int lado = (int) Math.round(Math.sqrt(totalCells));
        if (lado * lado != totalCells) {
            lado = 10;
        }

        // 1. Usa primeiro os mísseis de área disponíveis (ex.: 'large' atinge 5 células de uma vez)
        // para acertar num navio nas primeiras jogadas antes de o robot poder vencer a partida.
        int[] alvosArea = {22, 77, 27, 72, 44};
        for (int alvo : alvosArea) {
            String missilArea = obterMissilEspecialDisponivel(null);
            if (missilArea == null || alvo >= totalCells) {
                break;
            }
            if (!aguardarTurnoDisponivel(10)) {
                return -1;
            }
            int hitsAntes = contarCelulasAcertadas();
            usarMissilEContarCelulasImpactadas(missilArea, alvo);
            if (contarCelulasAcertadas() > hitsAntes) {
                int hitIdx = obterIndicePrimeiroAcerto();
                return hitIdx >= 0 ? hitIdx : alvo;
            }
        }

        // 2. Fallback em padrão de xadrez com tiro simples (recolhendo presentes se surgirem)
        for (int paridade = 0; paridade < 2; paridade++) {
            for (int i = 0; i < totalCells; i++) {
                int r = i / lado;
                int c = i % lado;
                if ((r + c) % 2 != paridade) {
                    continue;
                }

                if (!aguardarTurnoDisponivel(10)) {
                    return -1;
                }

                if (i >= enemyCells.size()) {
                    return -1;
                }

                if (existemPresentesNoTabuleiro()) {
                    recolherPresente(List.of("rain", "nuclear", "large"));
                    if (contarCelulasAcertadas() > 0) {
                        int hitIdx = obterIndicePrimeiroAcerto();
                        return hitIdx >= 0 ? hitIdx : i;
                    }
                    continue;
                }

                SelenideElement cell = enemyCells.get(i);
                if (celulaJaDisparada(cell) || celulaTemPresente(cell)) {
                    continue;
                }

                int hitsAntes = contarCelulasAcertadas();
                String htmlAntes = cell.innerHtml();
                String classAntes = cell.getAttribute("class");

                cell.scrollIntoView("{block: \"center\"}").click();

                boolean registado = aguardarMarcadorNaCelula(i) || aguardarAlteracaoCelula(i, htmlAntes);
                if (!registado) {
                    if (!aguardarTurnoDisponivel(10)) {
                        return -1;
                    }
                    SelenideElement retryCell = enemyCells.get(i);
                    htmlAntes = retryCell.innerHtml();
                    classAntes = retryCell.getAttribute("class");
                    retryCell.scrollIntoView("{block: \"center\"}").click();
                    aguardarMarcadorNaCelula(i);
                    aguardarAlteracaoCelula(i, htmlAntes);
                }

                SelenideElement cellAtual = enemyCells.get(i);
                boolean foiAgua = cellAtual.$(".no-hit").exists();
                boolean mudouSemSerAgua = !foiAgua
                        && !celulaTemPresente(cellAtual)
                        && (!Objects.equals(cellAtual.innerHtml(), htmlAntes)
                        || !Objects.equals(cellAtual.getAttribute("class"), classAntes));

                if (celulaAcertada(cellAtual) || contarCelulasAcertadas() > hitsAntes || mudouSemSerAgua) {
                    sleep(400);
                    return i;
                }

                aguardarPassagemDeTurnoParaRobot();
            }
        }
        return -1;
    }

    private int obterIndicePrimeiroAcerto() {
        int total = enemyCells.size();
        for (int i = 0; i < total; i++) {
            if (celulaAcertada(enemyCells.get(i))) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Efetua um novo disparo imediato numa célula livre para comprovar a jogada extra.
     *
     * @param nextCellIndex índice inicial a partir do qual procura uma célula livre.
     * @return {@code true} se o disparo extra for registado no tabuleiro.
     */
    public boolean efetuarDisparoExtra(int nextCellIndex) {
        enemyCells.shouldHave(sizeGreaterThan(0), Duration.ofSeconds(15));
        int totalCells = enemyCells.size();
        int inicio = Math.floorMod(nextCellIndex, totalCells);

        int targetIndex = -1;
        for (int offset = 0; offset < totalCells; offset++) {
            int candidato = (inicio + offset) % totalCells;
            SelenideElement cell = enemyCells.get(candidato);
            if (!celulaJaDisparada(cell) && !celulaTemPresente(cell)) {
                targetIndex = candidato;
                break;
            }
        }

        if (targetIndex == -1) {
            return false;
        }

        SelenideElement nextCell = enemyCells.get(targetIndex);
        String htmlAntes = nextCell.innerHtml();
        nextCell.scrollIntoView("{block: \"center\"}").click();

        return aguardarMarcadorNaCelula(targetIndex) || aguardarAlteracaoCelula(targetIndex, htmlAntes);
    }

    private boolean aguardarMarcadorNaCelula(int cellIndex) {
        try {
            Wait().withTimeout(Duration.ofSeconds(5))
                    .until(d -> celulaJaDisparada(enemyCells.get(cellIndex)));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean celulaTemPresente(SelenideElement cell) {
        return cell.$("svg[data-icon='question']").exists();
    }



    private boolean aguardarAlteracaoCelula(int cellIndex, String htmlAntes) {
        try {
            Wait().withTimeout(Duration.ofSeconds(4)).until(d -> {
                SelenideElement c = enemyCells.get(cellIndex);
                String htmlAtual = c.innerHtml();
                return celulaJaDisparada(c) || !Objects.equals(htmlAtual, htmlAntes);
            });
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void aguardarPassagemDeTurnoParaRobot() {
        try {
            turnIndicator.shouldNotHave(cssClass("attack"), Duration.ofSeconds(2));
        } catch (UIAssertionError ignored) {
            // O robot jogou demasiado rápido ou o turno manteve-se
        }
    }

    private boolean celulaAcertada(SelenideElement cell) {
        return cell.has(cssClass("hit"))
                || cell.$(".hit, .ship, .sunk, [class*='hit']:not(.no-hit), svg[data-icon='fire'], svg[data-icon='flame'], svg[data-icon='xmark'], svg[data-icon='times']").exists();
    }

    private boolean celulaJaDisparada(SelenideElement cell) {
        return cell.$(".no-hit").exists() || celulaAcertada(cell);
    }

    /**
     * Espera que seja o turno de ataque do jogador.
     */
    public void esperarTurnoDoJogador() {
        if (!aguardarTurnoDisponivel(30)) {
            if (ligacaoPerdida()) {
                throw new IllegalStateException("Ligação perdida com o servidor do PaperGames.");
            }
            turnIndicator.shouldHave(cssClass("attack"), Duration.ofSeconds(1));
        }
    }

    private boolean aguardarTurnoDisponivel(int timeoutSegundos) {
        long limite = System.currentTimeMillis() + (timeoutSegundos * 1000L);
        int semTabuleiro = 0;

        while (System.currentTimeMillis() < limite) {
            if (ligacaoPerdida() || jogoTerminou()) {
                return false;
            }
            if (!turnIndicator.exists() || enemyCells.isEmpty()) {
                semTabuleiro++;
                if (semTabuleiro >= 3) {
                    return false;
                }
            } else {
                semTabuleiro = 0;
                if (turnIndicator.has(cssClass("attack"))) {
                    return true;
                }
            }
            sleep(250);
        }
        return false;
    }

    private boolean jogoTerminou() {
        try {
            Boolean fim = executeJavaScript(
                    "const txt = (document.body && document.body.innerText ? document.body.innerText : '').toLowerCase();" +
                            "return txt.includes('you won') || txt.includes('you lost') || txt.includes('game over');"
            );
            return Boolean.TRUE.equals(fim);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean ligacaoPerdida() {
        try {
            Boolean desconectado = executeJavaScript(
                    "const txt = (document.body && document.body.innerText ? document.body.innerText : '').toLowerCase();" +
                            "return txt.includes('connection lost')" +
                            " || txt.includes('lost connection')" +
                            " || txt.includes('disconnected')" +
                            " || txt.includes('trying to reconnect')" +
                            " || txt.includes('ligação perdida')" +
                            " || txt.includes('conexão perdida')" +
                            " || txt.includes('sem ligação')" +
                            " || txt.includes('desconectado');"
            );
            return Boolean.TRUE.equals(desconectado);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Aguarda que as células do tabuleiro adversário fiquem visíveis.
     */
    public void aguardarTabuleiroVisivel() {
        enemyCells.shouldHave(sizeGreaterThan(0), Duration.ofSeconds(15));
    }

    /**
     * Dispara numa célula do tabuleiro inimigo e devolve o HTML antes e depois,
     * garantindo que surge um marcador visual de acerto (.hit) ou falha (.no-hit).
     */
    public boolean dispararEVerificarMudancaVisual(int cellIndex) {
        enemyCells.shouldHave(sizeGreaterThan(cellIndex));
        esperarTurnoDoJogador();

        SelenideElement targetCell = enemyCells.get(cellIndex);
        String htmlAntes = targetCell.shouldBe(visible).innerHtml();

        targetCell.click();

        // Espera até 5s que apareça .hit OU .no-hit dentro da célula clicada
        targetCell.$(".hit, .no-hit").shouldBe(visible, Duration.ofSeconds(5));

        String htmlDepois = targetCell.innerHtml();
        boolean mudouHtml = htmlDepois != null && !htmlDepois.equals(htmlAntes);

        return mudouHtml && celulaTemIndicadorDeAcertoOuFalha(cellIndex);
    }

    /**
     * Verifica se a célula apresenta o indicador de acerto (.hit) ou água (.no-hit).
     */
    public boolean celulaTemIndicadorDeAcertoOuFalha(int cellIndex) {
        if (cellIndex < 0 || cellIndex >= enemyCells.size()) {
            return false;
        }
        SelenideElement targetCell = enemyCells.get(cellIndex);
        return targetCell.$(".hit").exists() || targetCell.$(".no-hit").exists();
    }
}