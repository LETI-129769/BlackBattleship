
package iscteiul.ista.blackbattleship;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes referente à User Story 2.
 * Testa a possibilidade de jogar sem criar uma conta.
 */
public class UserStory5Test {

    private WebDriver driver;
    private UserStory5 pagina;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();

        pagina = new UserStory5(driver);
    }

    @Test
    public void testarJogarSemCriarConta() {

        // 1. Abrir a página do Battleship
        pagina.abrirPagina();

        // 2. Aceitar o consentimento, caso apareça
        pagina.aceitarConsentimentoSeExistir();

        // 3. Escolher jogar contra o robot
        pagina.jogarContraRobot();

        // 4. Introduzir um nickname
        pagina.introduzirNickname("JogadorTeste14");

        // 5. Avançar para o jogo
        pagina.avancar();

        // 6. Esperar que o jogo seja iniciado
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(d -> d.getCurrentUrl().contains("/r/"));

        // 7. Confirmar que entrou no jogo
        assertTrue(
                pagina.obterURLAtual().contains("/r/"),
                "O jogador não conseguiu entrar no jogo sem criar conta."
        );
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
