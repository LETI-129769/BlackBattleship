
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
 * Page Object referente à User Story 2.
 * Permite jogar Battleship sem criar uma conta.
 */
public class UserStory5 {

    private WebDriver driver;
    private WebDriverWait wait;

    @FindBy(css = ".w-100:nth-child(2) > .btn .flex-grow-1")
    private WebElement robotModeButton;

    @FindBy(css = ".input-xl")
    private WebElement nicknameInput;

    @FindBy(css = ".p-3 > .btn")
    private WebElement continueButton;

    public UserStory5(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        PageFactory.initElements(driver, this);
    }

    /**
     * Abre a página inicial do Battleship.
     */
    public void abrirPagina() {
        driver.get("https://papergames.io/en/battleship");

        driver.manage().window().setSize(
                new Dimension(1288, 697)
        );
    }

    /**
     * Aceita o diálogo de consentimento, caso apareça.
     */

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

        // Esperar que o diálogo deixe de bloquear a página
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector(".fc-footer-buttons")
                )
        );
    }


    /**
     * Seleciona a opção de jogar contra o robot.
     */
    public void jogarContraRobot() {
        wait.until(
                ExpectedConditions.elementToBeClickable(robotModeButton)
        ).click();
    }

    /**
     * Introduz o nickname do jogador.
     */
    public void introduzirNickname(String nickname) {
        wait.until(
                ExpectedConditions.visibilityOf(nicknameInput)
        );

        nicknameInput.clear();
        nicknameInput.sendKeys(nickname);
    }

    /**
     * Confirma o nickname e avança para o jogo.
     */

    public void avancar() {

        // Garantir que o diálogo de consentimento já não bloqueia o clique
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector(".fc-footer-buttons")
                )
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(continueButton)
        ).click();
    }


    /**
     * Devolve o URL atual do navegador.
     */
    public String obterURLAtual() {
        return driver.getCurrentUrl();
    }
}
