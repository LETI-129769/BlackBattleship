package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Classe auxiliar para iniciar uma partida contra o robot, tratando
 * automaticamente o banner de cookies e o pedido inicial de nickname.
 */
public class GameSetupHelper {

    public static final String GAME_URL = "https://papergames.io/en/battleship";

    private static final By COOKIE_ACCEPT_BUTTON = By.cssSelector("button[aria-label='Consent']");
    private static final By PLAY_ROBOT_BUTTON = By.cssSelector(".w-100:nth-child(2) > .btn .flex-grow-1");
    private static final By NICKNAME_INPUT = By.cssSelector("input[minlength='3']");
    private static final By NICKNAME_SUBMIT_BUTTON = By.cssSelector("button[class$='btn-secondary']");
    private static final By ENEMY_CELLS = By.cssSelector(".opponent td[class*='cell-']");

    public static void iniciarPartidaContraRobot(WebDriver driver, WebDriverWait wait) throws InterruptedException {
        driver.get(GAME_URL);

        // 1. Aceita o banner de cookies se aparecer
        aceitarCookiesSeExistir(driver);

        // 2. Clica em "Play vs Robot"
        wait.until(ExpectedConditions.elementToBeClickable(PLAY_ROBOT_BUTTON)).click();

        // 3. Preenche e submete o nickname se o pop-up aparecer
        inserirNicknameSePedido(driver, "PlayerTest");

        // 4. Aguarda que o tabuleiro adversário esteja visível
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(ENEMY_CELLS));
        Thread.sleep(500);
    }

    private static void aceitarCookiesSeExistir(WebDriver driver) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));
            WebElement acceptBtn = shortWait.until(ExpectedConditions.elementToBeClickable(COOKIE_ACCEPT_BUTTON));
            acceptBtn.click();
            shortWait.until(ExpectedConditions.invisibilityOf(acceptBtn));
        } catch (TimeoutException ignored) {
            // Não apareceu banner de cookies
        }
    }

    private static void inserirNicknameSePedido(WebDriver driver, String nickname) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement input = shortWait.until(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT));
            input.clear();
            input.sendKeys(nickname);

            try {
                WebElement submitBtn = shortWait.until(ExpectedConditions.elementToBeClickable(NICKNAME_SUBMIT_BUTTON));
                submitBtn.click();
            } catch (TimeoutException e) {
                input.sendKeys(Keys.ENTER);
            }

            shortWait.until(ExpectedConditions.invisibilityOf(input));
        } catch (TimeoutException ignored) {
            // Não foi pedido nickname
        }
    }
}