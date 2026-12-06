package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação JUnit para a User Story 10.
 * Utiliza a Page Object Class {@link UserStory10} para validar a jogada extra após acerto.
 */
public class UserStory10Test {
    private WebDriver driver;
    private UserStory10 userStory10;

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments(
                "--start-maximized",
                "--disable-notifications",
                "--disable-popup-blocking",
                "--disable-extensions",
                "--mute-audio"
        );
        driver = new ChromeDriver(options);
        userStory10 = new UserStory10(driver);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void testVoltarADispararAposAcerto() throws InterruptedException {
        userStory10.iniciarPartida();

        int indiceAcerto = userStory10.dispararAteAcertarNavio();
        assertTrue(indiceAcerto >= 0, "Deveria ter sido encontrado pelo menos um navio adversário.");
        assertTrue(userStory10.eTurnoDoJogador(), "Após acertar num navio, o turno deve continuar a ser do jogador.");
        assertTrue(userStory10.efetuarDisparoExtra(indiceAcerto + 1),
                "O jogador deve conseguir realizar um disparo consecutivo imediatamente após o acerto.");
    }
}