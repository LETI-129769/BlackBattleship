
package iscteiul.ista.blackbattleship;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object referente à User Story 7.
 * Permite jogar Battleship contra um robot.
 */
public class UserStory7 {

    private WebDriver driver;
    private WebDriverWait wait;

    @FindBy(css = ".w-100:nth-child(2) > .btn .flex-grow-1")
    private WebElement robotModeButton;

    @FindBy(css = ".input-xl")
    private WebElement nicknameInput;

    @FindBy(css = ".p-3 > .btn")
    private WebElement continueButton;

    // Tabuleiro do adversário (robot)
    @FindBy(css = "[id^='board_ai']")
    private WebElement opponentBoard;

    public UserStory7(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        PageFactory.initElements(driver, this);
    }

    public void abrirPagina() {
        driver.get("https://papergames.io/en/battleship");

        driver.manage().window().setSize(
                new Dimension(1288, 697)
        );
    }

    public void aceitarConsentimentoSeExistir() {
        By consentSelector = By.cssSelector(
                "button.fc-button.fc-cta-consent"
        );

        try {
            WebElement button = new WebDriverWait(
                    driver, Duration.ofSeconds(5)
            ).until(
                    ExpectedConditions.presenceOfElementLocated(
                            consentSelector
                    )
            );

            if (button.isDisplayed()) {
                wait.until(
                        ExpectedConditions.elementToBeClickable(button)
                ).click();
            }

        } catch (org.openqa.selenium.TimeoutException e) {
            // O diálogo de consentimento não apareceu.
        }

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector(".fc-footer-buttons")
                )
        );
    }

    public void jogarContraRobot() {
        wait.until(
                ExpectedConditions.elementToBeClickable(robotModeButton)
        ).click();
    }

    public void inserirNickname(String nickname) {
        wait.until(
                ExpectedConditions.visibilityOf(nicknameInput)
        );

        nicknameInput.clear();
        nicknameInput.sendKeys(nickname);
    }

    public void avancarParaJogo() {
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector(".fc-footer-buttons")
                )
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(continueButton)
        ).click();
    }

    public boolean verificarTabuleiro() {
        return wait.until(
                ExpectedConditions.visibilityOf(opponentBoard)
        ).isDisplayed();
    }
}
