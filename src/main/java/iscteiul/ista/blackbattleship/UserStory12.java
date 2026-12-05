package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object para a User Story 12:
 * Valida a disponibilidade, seleção, consumo e disparo de diferentes tipos de mísseis
 * e respetivas áreas de impacto.
 */
public class UserStory12 {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By enemyCells = By.cssSelector(".opponent td[class*='cell-']");
    private final By turnIndicator = By.cssSelector(".opponent .header");
    private final By impactedCells = By.cssSelector(".opponent td[class*='cell-']:has(.hit, .no-hit)");
    private final By hitCells = By.cssSelector(".opponent td[class*='cell-']:has(.hit)");
    private final By hitMarker = By.cssSelector(".hit");
    private final By missMarker = By.cssSelector(".no-hit");
    private final By giftCells = By.cssSelector(".opponent td[class*='cell-']:has(svg[data-icon='question'])");

    private final By weaponsPanel = By.id("player_weapons");
    private final By weaponButtons = By.cssSelector("#player_weapons button");
    private final By simpleMissileBtn = By.cssSelector("#player_weapons button:nth-of-type(1)");
    private final By largeMissileBtn = By.cssSelector("#player_weapons button:nth-of-type(2)");
    private final By rainMissileBtn = By.cssSelector("#player_weapons button:nth-of-type(3)");
    private final By nuclearMissileBtn = By.cssSelector("#player_weapons button:nth-of-type(4)");

    private String ultimoMissilSelecionado = "simple";

    /**
     * Construtor do Page Object.
     *
     * @param driver instância ativa do WebDriver.
     */
    public UserStory12(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private boolean botaoEstaSelecionado(By locator) {
        try {
            List<WebElement> btns = driver.findElements(locator);
            if (btns.isEmpty()) {
                return false;
            }
            String classes = btns.get(0).getAttribute("class");
            return classes != null && classes.contains("is-selected");
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }
    /**
     * Seleciona um míssil, confirma que ficou selecionado no painel de armas,
     * dispara sobre a célula alvo e devolve o total de novas células impactadas
     * (incluindo impactos aleatórios subsequentes no caso do míssil {@code rain}).
     *
     * @param tipo      nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @param cellIndex índice da célula alvo no tabuleiro inimigo.
     * @return número de novas células impactadas por este ataque.
     * @throws InterruptedException caso alguma pausa seja interrompida.
     */
    public int usarMissilEContarCelulasImpactadas(String tipo, int cellIndex) throws InterruptedException {
        esperarTurnoDoJogador();

        boolean missilDeArea = !"simple".equalsIgnoreCase(tipo);
        By locator = obterLocatorMissil(tipo);

        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", btn);
        btn.click();
        ultimoMissilSelecionado = tipo.toLowerCase();
        Thread.sleep(400);

        if (!botaoEstaSelecionado(locator)) {
            WebElement btnRetry = wait.until(ExpectedConditions.elementToBeClickable(locator));
            btnRetry.click();
            Thread.sleep(400);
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
     *
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public void iniciarPartida() throws InterruptedException {
        GameSetupHelper.iniciarPartidaContraRobot(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(weaponsPanel));
        esperarTurnoDoJogador();
    }

    /**
     * Verifica se todos os 4 tipos de mísseis estão visíveis no painel de armas.
     *
     * @return {@code true} se míssil simples, grande, chuva de mísseis e nuclear estiverem visíveis.
     */
    public boolean todosOsTiposDeMisseisEstaoVisiveis() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(weaponsPanel));
        } catch (TimeoutException e) {
            return false;
        }
        return elementoVisivel(simpleMissileBtn)
                && elementoVisivel(largeMissileBtn)
                && elementoVisivel(rainMissileBtn)
                && elementoVisivel(nuclearMissileBtn);
    }

    /**
     * Verifica se um determinado tipo de míssil está ativo/disponível para seleção.
     *
     * @param tipo nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @return {@code true} se o botão estiver visível, habilitado e com munição disponível.
     */
    public boolean missilEstaDisponivel(String tipo) {
        try {
            List<WebElement> btns = driver.findElements(obterLocatorMissil(tipo));
            if (btns.isEmpty()) {
                return false;
            }
            WebElement btn = btns.get(0);
            String classes = btn.getAttribute("class");
            String ariaDisabled = btn.getAttribute("aria-disabled");
            boolean desativado = !btn.isEnabled()
                    || (classes != null && classes.contains("disabled"))
                    || "true".equalsIgnoreCase(ariaDisabled);
            if (!btn.isDisplayed() || desativado) {
                return false;
            }

            if (!"simple".equalsIgnoreCase(tipo)) {
                String digits = btn.getText().replaceAll("\\D+", "");
                if (!digits.isEmpty() && Integer.parseInt(digits) <= 0) {
                    return false;
                }
            }
            return true;
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Devolve a quantidade disponível de um determinado tipo de míssil durante o turno do jogador.
     *
     * @param tipo nome do tipo: {@code "simple"}, {@code "large"}, {@code "rain"} ou {@code "nuclear"}.
     * @return quantidade de munições disponíveis (ou {@code 0} se estiver indisponível).
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public int obterQuantidadeMissil(String tipo) throws InterruptedException {
        esperarTurnoDoJogador();
        if (!missilEstaDisponivel(tipo)) {
            return 0;
        }
        List<WebElement> btns = driver.findElements(obterLocatorMissil(tipo));
        if (btns.isEmpty()) {
            return 0;
        }
        String digits = btns.get(0).getText().replaceAll("\\D+", "");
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
     * @throws InterruptedException caso alguma pausa seja interrompida.
     */
    public String desbloquearMissilEntre(List<String> tiposPendentes) throws InterruptedException {
        esperarTurnoDoJogador();
        String disponivel = obterPrimeiroDisponivel(tiposPendentes);
        if (disponivel != null) {
            return disponivel;
        }

        int totalCells = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(enemyCells)).size();

        for (int i = 0; i < totalCells; i++) {
            try {
                esperarTurnoDoJogador();
            } catch (TimeoutException e) {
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

            List<WebElement> cells = driver.findElements(enemyCells);
            if (i >= cells.size() || celulaJaDisparada(cells.get(i))) {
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
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public void selecionarMissil(String tipo) throws InterruptedException {
        esperarTurnoDoJogador();
        By locator = obterLocatorMissil(tipo);
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", btn);
        btn.click();
        ultimoMissilSelecionado = tipo.toLowerCase();
        Thread.sleep(700);
    }

    /**
     * Procura uma célula livre no interior do tabuleiro (preferencialmente com toda a vizinhança 3x3 livre)
     * para maximizar a área útil de um míssil especial.
     *
     * @return índice da célula escolhida, ou {@code 55} como fallback.
     */
    public int encontrarCelulaAlvoParaArea() {
        List<WebElement> cells = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(enemyCells));
        int total = cells.size();
        int lado = (int) Math.round(Math.sqrt(total));

        if (lado * lado == total && lado >= 5) {
            for (int r = 2; r < lado - 2; r++) {
                for (int c = 2; c < lado - 2; c++) {
                    if (vizinhancaLivre(cells, lado, r, c)) {
                        return r * lado + c;
                    }
                }
            }
            for (int r = 1; r < lado - 1; r++) {
                for (int c = 1; c < lado - 1; c++) {
                    int idx = r * lado + c;
                    if (!celulaJaDisparada(cells.get(idx))) {
                        return idx;
                    }
                }
            }
        }

        for (int i = 0; i < total; i++) {
            if (!celulaJaDisparada(cells.get(i))) {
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
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public int dispararEContarCelulasImpactadas(int cellIndex) throws InterruptedException {
        List<WebElement> cells = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(enemyCells));
        if (cellIndex < 0 || cellIndex >= cells.size()) {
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

    private String obterMissilDiferenteDeLarge() {
        if (missilEstaDisponivel("rain")) {
            return "rain";
        }
        if (missilEstaDisponivel("nuclear")) {
            return "nuclear";
        }
        return null;
    }

    private String obterPrimeiroDisponivel(List<String> tipos) {
        for (String tipo : tipos) {
            if (missilEstaDisponivel(tipo)) {
                return tipo;
            }
        }
        return null;
    }

    private void recolherPresente(List<String> tiposPendentes) throws InterruptedException {
        esperarTurnoDoJogador();
        int impactadasAntes = contarCelulasImpactadas();
        int hitsAntes = contarCelulasAcertadas();

        WebElement gift = wait.until(ExpectedConditions.elementToBeClickable(giftCells));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", gift);
        gift.click();

        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> obterPrimeiroDisponivel(tiposPendentes) != null
                            || contarCelulasImpactadas() > impactadasAntes);
        } catch (TimeoutException ignored) {
            // Segue o fluxo normal
        }

        Thread.sleep(600);
        if (contarCelulasAcertadas() == hitsAntes) {
            aguardarPassagemDeTurnoParaRobot();
        }
    }

    private void clicarCelulaComScroll(int cellIndex) {
        WebElement alvo = driver.findElements(enemyCells).get(cellIndex);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", alvo);
        alvo.click();
    }

    private int aguardarEstabilizacaoImpactos(int impactadasAntes, boolean missilDeArea) throws InterruptedException {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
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
            Thread.sleep(400);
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
                        if (verificacoesEstaveis >= 15) { // até ~6s à espera dos tiros aleatórios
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

    private boolean vizinhancaLivre(List<WebElement> cells, int lado, int row, int col) {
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

    private boolean existemPresentesNoTabuleiro() {
        try {
            return driver.findElements(giftCells).stream().anyMatch(WebElement::isDisplayed);
        } catch (StaleElementReferenceException e) {
            return driver.findElements(giftCells).stream().anyMatch(WebElement::isDisplayed);
        }
    }

    private int contarCelulasImpactadas() {
        try {
            return driver.findElements(impactedCells).size();
        } catch (StaleElementReferenceException e) {
            return driver.findElements(impactedCells).size();
        }
    }

    private int contarCelulasAcertadas() {
        try {
            return driver.findElements(hitCells).size();
        } catch (StaleElementReferenceException e) {
            return driver.findElements(hitCells).size();
        }
    }

    private boolean celulaJaDisparada(WebElement cell) {
        try {
            return !cell.findElements(hitMarker).isEmpty() || !cell.findElements(missMarker).isEmpty();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private By obterLocatorMissil(String tipo) {
        return switch (tipo.toLowerCase()) {
            case "large" -> largeMissileBtn;
            case "rain" -> rainMissileBtn;
            case "nuclear" -> nuclearMissileBtn;
            default -> simpleMissileBtn;
        };
    }

    private boolean elementoVisivel(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return elements.stream().anyMatch(WebElement::isDisplayed);
    }

    private boolean eTurnoDoJogador() {
        try {
            WebElement indicator = driver.findElement(turnIndicator);
            String classes = indicator.getAttribute("class");
            return classes != null && classes.contains("attack");
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private void esperarTurnoDoJogador() throws InterruptedException {
        wait.until(d -> eTurnoDoJogador());
        Thread.sleep(500);
    }

    private void aguardarPassagemDeTurnoParaRobot() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> !eTurnoDoJogador());
        } catch (TimeoutException ignored) {
            // Se o robot jogou demasiado rápido, continua
        }
    }

    private void imprimirDebugArmas(int cellIndex, int impactadasAntes, int novasImpactadas) {
        System.out.println("[DEBUG US12] Míssil=" + ultimoMissilSelecionado
                + " | Alvo=" + cellIndex
                + " | ImpactadasAntes=" + impactadasAntes
                + " | NovasImpactadas=" + novasImpactadas
                + " | TurnoJogador=" + eTurnoDoJogador());
        for (WebElement btn : driver.findElements(weaponButtons)) {
            System.out.println("[DEBUG US12] Botão -> enabled=" + btn.isEnabled()
                    + " | class=" + btn.getAttribute("class")
                    + " | text=" + btn.getText());
        }
    }
}