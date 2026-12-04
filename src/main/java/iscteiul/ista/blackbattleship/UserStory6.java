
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
 * Page Object referente à User Story 4.
 * Permite criar um jogo com um amigo e obter um link de convite.
 */
public class UserStory6 {

    private WebDriver driver;
    private WebDriverWait wait;

    // Opção para jogar com um amigo
    @FindBy(xpath =
            "//*[self::button or self::a]" +
                    "[contains(translate(normalize-space(.)," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')," +
                    "'friend')]")
    private WebElement friendButton;

    // Campo para introduzir o nickname
    @FindBy(css = ".input-xl")
    private WebElement nicknameInput;

    // Botão para confirmar o nickname
    @FindBy(css = ".p-3 > .btn")
    private WebElement continueButton;

    /**
     * Inicializa os elementos da página e as esperas explícitas.
     *
     * @param driver WebDriver utilizado para controlar o navegador
     */
    public UserStory6(WebDriver driver) {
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
     * Seleciona a opção de jogar com um amigo.
     */
    public void jogarComAmigo() {
        wait.until(
                ExpectedConditions.elementToBeClickable(friendButton)
        ).click();
    }

    /**
     * Introduz o nickname do jogador.
     *
     * @param nickname nickname a utilizar na partida
     */
    public void introduzirNickname(String nickname) {
        wait.until(
                ExpectedConditions.visibilityOf(nicknameInput)
        );

        nicknameInput.clear();
        nicknameInput.sendKeys(nickname);
    }

    /**
     * Confirma o nickname e avança para a criação do jogo.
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
     * Aguarda pela criação da partida e devolve o link de convite.
     *
     * @return URL da partida criada
     */
    public String obterLinkConvite() {
        return wait.until(
                ExpectedConditions.urlContains("/en/r/")
        ) ? driver.getCurrentUrl() : "";
    }
}
