package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object para a User Story 10:
 * Valida que, após atingir um navio adversário, o jogador mantém o turno para voltar a disparar.
 */
public class UserStory10 {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By enemyCells = By.cssSelector(".opponent td[class*='cell-']");
    private final By turnIndicator = By.cssSelector(".opponent .header");
    private final By hitMarker = By.cssSelector(".hit");
    private final By missMarker = By.cssSelector(".no-hit");

    /**
     * Construtor do Page Object.
     *
     * @param driver instância ativa do WebDriver.
     */
    public UserStory10(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /**
     * Abre o jogo e inicia uma partida contra o robot.
     *
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public void iniciarPartida() throws InterruptedException {
        GameSetupHelper.iniciarPartidaContraRobot(driver, wait);
    }

    /**
     * Dispara sobre células do tabuleiro adversário até obter um acerto num navio.
     *
     * @return índice da célula onde ocorreu o acerto, ou {@code -1} se não encontrar.
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public int dispararAteAcertarNavio() throws InterruptedException {
        int totalCells = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(enemyCells)).size();

        for (int i = 0; i < totalCells; i++) {
            WebElement cell = driver.findElements(enemyCells).get(i);
            if (celulaJaDisparada(cell)) {
                continue;
            }

            esperarTurnoDoJogador();

            WebElement alvo = driver.findElements(enemyCells).get(i);
            String htmlAntes = alvo.getAttribute("innerHTML");
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", alvo);
            alvo.click();

            int indexAtual = i;
            boolean mudou = aguardarAlteracaoCelula(indexAtual, htmlAntes);
            if (!mudou) {
                // Caso o clique tenha coincidido com transição de turno, volta a tentar esta célula
                esperarTurnoDoJogador();
                WebElement retryCell = driver.findElements(enemyCells).get(indexAtual);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", retryCell);
                retryCell.click();
                aguardarAlteracaoCelula(indexAtual, htmlAntes);
            }

            WebElement cellDepois = driver.findElements(enemyCells).get(indexAtual);
            if (celulaAcertada(cellDepois)) {
                return indexAtual;
            }

            if (!celulaJaDisparada(cellDepois)) {
                System.out.println("[DEBUG US10] Célula " + indexAtual
                        + " alterou sem .hit/.no-hit. HTML atual: " + cellDepois.getAttribute("innerHTML"));
            }

            // Se foi água, aguarda que o jogo passe o turno ao robot antes da próxima iteração
            aguardarPassagemDeTurnoParaRobot();
        }
        return -1;
    }

    /**
     * Verifica se o indicador de turno mantém a vez do jogador imediatamente após um acerto.
     *
     * @return {@code true} se o turno continuar a pertencer ao jogador.
     */
    public boolean eTurnoDoJogador() {
        WebElement indicator = wait.until(ExpectedConditions.presenceOfElementLocated(turnIndicator));
        String classes = indicator.getAttribute("class");
        return classes != null && classes.contains("attack");
    }

    /**
     * Efetua um novo disparo imediato numa célula livre para comprovar a jogada extra.
     *
     * @param nextCellIndex índice da próxima célula a atacar.
     * @return {@code true} se o disparo extra for registado no tabuleiro.
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public boolean efetuarDisparoExtra(int nextCellIndex) throws InterruptedException {
        List<WebElement> cells = driver.findElements(enemyCells);
        if (nextCellIndex < 0 || nextCellIndex >= cells.size()) {
            return false;
        }

        int targetIndex = nextCellIndex;
        while (targetIndex < cells.size() && celulaJaDisparada(cells.get(targetIndex))) {
            targetIndex++;
        }
        if (targetIndex >= cells.size()) {
            return false;
        }

        WebElement nextCell = driver.findElements(enemyCells).get(targetIndex);
        String htmlAntes = nextCell.getAttribute("innerHTML");
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", nextCell);
        nextCell.click();

        return aguardarAlteracaoCelula(targetIndex, htmlAntes);
    }

    private boolean aguardarAlteracaoCelula(int cellIndex, String htmlAntes) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4)).until(d -> {
                WebElement c = d.findElements(enemyCells).get(cellIndex);
                String htmlAtual = c.getAttribute("innerHTML");
                return celulaJaDisparada(c) || (htmlAtual != null && !htmlAtual.equals(htmlAntes));
            });
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void aguardarPassagemDeTurnoParaRobot() {
        try {
            // Dá até 2 segundos para a classe "attack" sair quando o turno passa ao robot
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> !eTurnoDoJogador());
        } catch (TimeoutException ignored) {
            // Se o robot jogou demasiado rápido ou continuou o turno, segue normalmente
        }
    }

    private boolean celulaAcertada(WebElement cell) {
        return !cell.findElements(hitMarker).isEmpty();
    }

    private boolean celulaJaDisparada(WebElement cell) {
        return !cell.findElements(hitMarker).isEmpty() || !cell.findElements(missMarker).isEmpty();
    }

    private void esperarTurnoDoJogador() {
        wait.until(d -> eTurnoDoJogador());
    }
}