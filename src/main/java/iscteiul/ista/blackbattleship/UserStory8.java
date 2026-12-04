
package iscteiul.ista.blackbattleship;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class UserStory8 {

    private WebDriver driver;
    private WebDriverWait wait;

    @FindBy(css = ".w-100:nth-child(2) > .btn .flex-grow-1")
    private WebElement robotModeButton;

    @FindBy(css = ".input-xl")
    private WebElement nicknameInput;

    @FindBy(css = ".p-3 > .btn")
    private WebElement continueButton;

    public UserStory8(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));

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

    public void iniciarJogo() {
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

        // Aguarda a navegação para a sala do jogo.
        wait.until(
                ExpectedConditions.urlContains("/en/r/")
        );
    }

    public boolean verificarDoisTabuleiros() {

        // Aguarda o carregamento da interface da partida.
        wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.tagName("body")
                )
        );

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Procura elementos visuais que possam representar os tabuleiros.
        List<?> tabuleiros = (List<?>) js.executeScript(
                "return Array.from(document.querySelectorAll(" +
                        "'canvas, table, svg, [role=\"grid\"]'))" +
                        ".filter(e => {" +
                        "  const r = e.getBoundingClientRect();" +
                        "  const s = window.getComputedStyle(e);" +
                        "  return r.width > 50 && r.height > 50 && " +
                        "         s.display !== 'none' && " +
                        "         s.visibility !== 'hidden';" +
                        "});"
        );

        System.out.println(
                "Elementos visuais encontrados: " + tabuleiros.size()
        );

        // Mostra informação sobre os elementos encontrados.
        List<?> detalhes = (List<?>) js.executeScript(
                "return Array.from(document.querySelectorAll(" +
                        "'canvas, table, svg, [role=\"grid\"]'))" +
                        ".map(e => e.tagName + ' | id=' + e.id + " +
                        "' | class=' + e.getAttribute('class'));"
        );

        detalhes.forEach(System.out::println);

        return tabuleiros.size() >= 2;
    }


    public void diagnosticarPagina() {

        JavascriptExecutor js = (JavascriptExecutor) driver;

        System.out.println("URL atual: " + driver.getCurrentUrl());

        System.out.println("Conteúdo da página:");
        System.out.println(driver.findElement(By.tagName("body")).getText());

        List<?> elementos = (List<?>) js.executeScript(
                "return Array.from(document.querySelectorAll('div, section, article'))" +
                        ".filter(e => {" +
                        " const r = e.getBoundingClientRect();" +
                        " return r.width > 100 && r.height > 100;" +
                        "})" +
                        ".map(e => e.tagName + ' | id=' + e.id +" +
                        " ' | class=' + e.className +" +
                        " ' | width=' + Math.round(e.getBoundingClientRect().width) +" +
                        " ' | height=' + Math.round(e.getBoundingClientRect().height))" +
                        ".slice(-60);"
        );

        System.out.println("Elementos da página:");
        elementos.forEach(System.out::println);
    }

}
