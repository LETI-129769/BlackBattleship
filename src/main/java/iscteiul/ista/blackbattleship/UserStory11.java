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
 * Page Object para a User Story 11:
 * Identifica presentes no tabuleiro adversário, dispara sobre eles e valida a obtenção de armas adicionais.
 */
public class UserStory11 {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By enemyCells = By.cssSelector(".opponent td[class*='cell-']");
    private final By turnIndicator = By.cssSelector(".opponent .header");
    private final By giftCells = By.cssSelector(".opponent td[class*='cell-']:has(svg[data-icon='question'])");
    private final By hitMarker = By.cssSelector(".hit");
    private final By missMarker = By.cssSelector(".no-hit");
    private final By weaponButtons = By.cssSelector("#player_weapons button");

    /**
     * Construtor do Page Object.
     *
     * @param driver instância ativa do WebDriver.
     */
    public UserStory11(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /**
     * Abre a aplicação e inicia uma partida contra o computador.
     *
     * @throws InterruptedException caso a pausa seja interrompida.
     */
    public void iniciarPartida() throws InterruptedException {
        GameSetupHelper.iniciarPartidaContraRobot(driver, wait);
    }

    /**
     * Avança a partida efetuando disparos normais até surgir pelo menos um presente ({@code ?})
     * no tabuleiro adversário.
     *
     * @return {@code true} se surgir um presente visível no tabuleiro; {@code false} caso contrário.
     */
    public boolean jogarAteAparecerPresente() {
        int totalCells = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(enemyCells)).size();

        for (int i = 0; i < totalCells; i++) {
            if (existemPresentesNoTabuleiro()) {
                return true;
            }

            esperarTurnoDoJogador();

            // Volta a verificar logo após recuperar o turno, pois o '?' costuma aparecer entre jogadas
            if (existemPresentesNoTabuleiro()) {
                return true;
            }

            WebElement cell = driver.findElements(enemyCells).get(i);
            if (celulaJaDisparada(cell)) {
                continue;
            }

            String htmlAntes = cell.getAttribute("innerHTML");
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", cell);
            cell.click();

            int indexAtual = i;
            boolean mudou = aguardarAlteracaoCelula(indexAtual, htmlAntes);
            if (!mudou) {
                esperarTurnoDoJogador();
                if (existemPresentesNoTabuleiro()) {
                    return true;
                }
                WebElement retryCell = driver.findElements(enemyCells).get(indexAtual);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", retryCell);
                retryCell.click();
                aguardarAlteracaoCelula(indexAtual, htmlAntes);
            }

            if (existemPresentesNoTabuleiro()) {
                return true;
            }

            WebElement cellDepois = driver.findElements(enemyCells).get(indexAtual);
            if (!celulaAcertada(cellDepois)) {
                aguardarPassagemDeTurnoParaRobot();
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
            List<WebElement> gifts = driver.findElements(giftCells);
            return gifts.stream().anyMatch(WebElement::isDisplayed);
        } catch (StaleElementReferenceException e) {
            List<WebElement> gifts = driver.findElements(giftCells);
            return gifts.stream().anyMatch(WebElement::isDisplayed);
        }
    }

    /**
     * Conta a quantidade atual de armas especiais visíveis no inventário do jogador.
     *
     * @return total de armas especiais disponíveis.
     */
    public int obterTotalArmasAdicionais() {
        List<WebElement> buttons = driver.findElements(weaponButtons);
        int total = 0;
        // Começa no índice 1 para ignorar o botão 0 (tiro default)
        for (int i = 1; i < buttons.size(); i++) {
            WebElement btn = buttons.get(i);
            String classes = btn.getAttribute("class");
            boolean desativado = !btn.isEnabled() || (classes != null && classes.contains("disabled"));
            if (!btn.isDisplayed() || desativado) {
                continue;
            }
            String digits = btn.getText().replaceAll("\\D+", "");
            total += digits.isEmpty() ? 1 : Integer.parseInt(digits);
        }
        return total;
    }

    /**
     * Dispara sobre o primeiro presente encontrado no tabuleiro para o recolher
     * e aguarda pela atualização do inventário de armas.
     */
    public void dispararEmPresente() {
        esperarTurnoDoJogador();
        int armasAntes = obterTotalArmasAdicionais();

        WebElement gift = wait.until(ExpectedConditions.elementToBeClickable(giftCells));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", gift);
        gift.click();

        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> obterTotalArmasAdicionais() > armasAntes);
        } catch (TimeoutException ignored) {
            System.out.println("[DEBUG US11] Armas não aumentaram após disparar no presente. Total botões em #player_weapons: "
                    + driver.findElements(weaponButtons).size());
            for (WebElement btn : driver.findElements(weaponButtons)) {
                System.out.println("[DEBUG US11] Botão arma -> enabled=" + btn.isEnabled()
                        + " | class=" + btn.getAttribute("class")
                        + " | text=" + btn.getText());
            }
        }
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
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> !eTurnoDoJogador());
        } catch (TimeoutException ignored) {
            // Se o robot jogou demasiado rápido, continua
        }
    }

    private boolean eTurnoDoJogador() {
        WebElement indicator = driver.findElement(turnIndicator);
        String classes = indicator.getAttribute("class");
        return classes != null && classes.contains("attack");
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