package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object para a User Story 9:
 * Verifica a indicação visual no tabuleiro após efetuar um disparo (acerto ou falha).
 */
public class UserStory9 {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final String GAME_URL = "https://papergames.io/en/battleship";
    private final By playRobotButton = By.cssSelector(".w-100:nth-child(2) > .btn .flex-grow-1");
    private final By enemyCells = By.cssSelector(".opponent td[class*='cell-']");
    private final By turnIndicator = By.cssSelector(".opponent .header");
    private final By hitMarker = By.cssSelector(".hit");
    private final By missMarker = By.cssSelector(".no-hit");

    /**
     * Construtor do Page Object.
     *
     * @param driver instância ativa do WebDriver.
     */
    public UserStory9(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /**
     * Abre a página do jogo e inicia uma partida contra o computador.
     *
     * @throws InterruptedException caso a pausa de simulação humana seja interrompida.
     */
    public void abrirEIniciarJogoContraRobot() throws InterruptedException {
        GameSetupHelper.iniciarPartidaContraRobot(driver, wait);
    }

    /**
     * Efetua um disparo sobre a célula indicada pelo índice na grelha inimiga e verifica
     * se houve alteração visual (conteúdo HTML e marcadores de acerto/falha) nessa célula.
     *
     * @param cellIndex índice da célula alvo no tabuleiro adversário.
     * @return {@code true} se o estado visual da célula mudou após o disparo.
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public boolean dispararEVerificarMudancaVisual(int cellIndex) throws InterruptedException {
        List<WebElement> cells = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(enemyCells));
        if (cellIndex < 0 || cellIndex >= cells.size()) {
            return false;
        }

        // Garante que é a vez do jogador antes de disparar
        esperarTurnoDoJogador();

        WebElement targetCell = driver.findElements(enemyCells).get(cellIndex);
        String htmlAntes = targetCell.getAttribute("innerHTML");

        targetCell.click();

        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> celulaTemIndicadorDeAcertoOuFalha(cellIndex));
        } catch (TimeoutException e) {
            return false;
        }

        String htmlDepois = driver.findElements(enemyCells).get(cellIndex).getAttribute("innerHTML");
        boolean mudouHtml = htmlDepois != null && !htmlDepois.equals(htmlAntes);
        return mudouHtml && celulaTemIndicadorDeAcertoOuFalha(cellIndex);
    }

    /**
     * Verifica se a célula disparada apresenta explicitamente um estado de acerto ou falha.
     *
     * @param cellIndex índice da célula disparada.
     * @return {@code true} se a célula contiver indicador visual de acerto (.hit) ou água (.no-hit).
     */
    public boolean celulaTemIndicadorDeAcertoOuFalha(int cellIndex) {
        List<WebElement> cells = driver.findElements(enemyCells);
        if (cellIndex < 0 || cellIndex >= cells.size()) {
            return false;
        }
        WebElement targetCell = cells.get(cellIndex);
        boolean acertou = !targetCell.findElements(hitMarker).isEmpty();
        boolean falhou = !targetCell.findElements(missMarker).isEmpty();
        return acertou || falhou;
    }

    private void esperarTurnoDoJogador() {
        wait.until(d -> {
            WebElement indicator = d.findElement(turnIndicator);
            String classes = indicator.getAttribute("class");
            return classes != null && classes.contains("attack");
        });
    }
}