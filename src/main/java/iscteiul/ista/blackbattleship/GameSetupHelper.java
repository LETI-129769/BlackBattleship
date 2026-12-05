package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Classe auxiliar para iniciar uma partida contra o robot, tratando
 * automaticamente o banner de cookies, o clique inicial e o pedido de nickname.
 */
public class GameSetupHelper {

    public static final String GAME_URL = "https://papergames.io/en/battleship";

    private static final By COOKIE_ACCEPT_BUTTON = By.cssSelector("button[aria-label='Consent'], button.fc-cta-consent");
    private static final By PLAY_ROBOT_BUTTON = By.cssSelector(".w-100:nth-child(2) > .btn");
    private static final By PLAY_ROBOT_FALLBACK = By.xpath(
            "//button[contains(translate(., 'ROBOT', 'robot'), 'robot')]"
                    + " | //a[contains(translate(., 'ROBOT', 'robot'), 'robot')]"
    );
    private static final By NICKNAME_INPUT = By.cssSelector("input[minlength='3']");
    private static final By NICKNAME_SUBMIT_IN_CONTAINER = By.xpath(
            "./ancestor::*[contains(@class,'modal') or self::form][1]"
                    + "//button[contains(@class,'btn-secondary') or @type='submit']"
    );
    private static final By NICKNAME_SUBMIT_FALLBACK = By.cssSelector("button.btn-secondary");
    private static final By ENEMY_CELLS = By.cssSelector(".opponent td[class*='cell-']");

    public static void iniciarPartidaContraRobot(WebDriver driver, WebDriverWait wait) throws InterruptedException {
        driver.get(GAME_URL);

        long limite = System.currentTimeMillis() + 25_000;
        long ultimoCliquePlayRobot = 0;

        while (System.currentTimeMillis() < limite) {
            if (tabuleiroAdversarioPronto(driver)) {
                Thread.sleep(500);
                return;
            }

            // 1. Aceita banner de cookies sempre que estiver visível
            if (clicarSeVisivel(driver, COOKIE_ACCEPT_BUTTON)) {
                Thread.sleep(300);
                continue;
            }

            // 2. Preenche e submete o nickname caso o pop-up apareça
            if (inserirNicknameSeVisivel(driver, "PlayerTest")) {
                Thread.sleep(400);
                continue;
            }

            // 3. Clica em "Play vs Robot" (com intervalo de 4s para repetir só se o clique inicial não surtiu efeito)
            if (System.currentTimeMillis() - ultimoCliquePlayRobot >= 4_000
                    && clicarPlayRobotSeVisivel(driver)) {
                ultimoCliquePlayRobot = System.currentTimeMillis();
                Thread.sleep(400);
                continue;
            }

            Thread.sleep(300);
        }

        if (!tabuleiroAdversarioPronto(driver)) {
            throw new TimeoutException(
                    "O tabuleiro adversário (.opponent td[class*='cell-']) não ficou visível após iniciar partida. URL atual: "
                            + driver.getCurrentUrl()
            );
        }
    }

    private static boolean tabuleiroAdversarioPronto(WebDriver driver) {
        try {
            List<WebElement> cells = driver.findElements(ENEMY_CELLS);
            return !cells.isEmpty()
                    && cells.get(0).isDisplayed()
                    && cells.get(cells.size() - 1).isDisplayed();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private static boolean clicarPlayRobotSeVisivel(WebDriver driver) {
        if (clicarSeVisivel(driver, PLAY_ROBOT_BUTTON)) {
            return true;
        }
        return clicarSeVisivel(driver, PLAY_ROBOT_FALLBACK);
    }

    private static boolean inserirNicknameSeVisivel(WebDriver driver, String nickname) {
        try {
            List<WebElement> inputs = driver.findElements(NICKNAME_INPUT);
            for (WebElement input : inputs) {
                if (!input.isDisplayed() || !input.isEnabled()) {
                    continue;
                }

                String valorAtual = input.getAttribute("value");
                if (valorAtual == null || !valorAtual.equals(nickname)) {
                    input.clear();
                    input.sendKeys(nickname);
                }

                if (!clicarPrimeiroVisivel(driver, input.findElements(NICKNAME_SUBMIT_IN_CONTAINER))
                        && !clicarSeVisivel(driver, NICKNAME_SUBMIT_FALLBACK)) {
                    input.sendKeys(Keys.ENTER);
                }
                return true;
            }
        } catch (StaleElementReferenceException | ElementNotInteractableException ignored) {
            // O modal pode ter fechado entretanto
        }
        return false;
    }

    private static boolean clicarSeVisivel(WebDriver driver, By locator) {
        try {
            return clicarPrimeiroVisivel(driver, driver.findElements(locator));
        } catch (StaleElementReferenceException ignored) {
            return false;
        }
    }

    private static boolean clicarPrimeiroVisivel(WebDriver driver, List<WebElement> elements) {
        for (WebElement el : elements) {
            try {
                if (!el.isDisplayed() || !el.isEnabled()) {
                    continue;
                }
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block: 'center'});", el
                );
                try {
                    el.click();
                } catch (ElementClickInterceptedException e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                }
                return true;
            } catch (StaleElementReferenceException | ElementNotInteractableException ignored) {
                // Tenta o próximo elemento correspondente
            }
        }
        return false;
    }
}