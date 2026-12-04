
package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes referente à User Story 7.
 * Testa a possibilidade de jogar contra um robot.
 */
public class UserStory7Test {

    private WebDriver driver;
    private UserStory7 jogo;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();

        jogo = new UserStory7(driver);
    }

    @Test
    public void testarJogarContraRobot() {

        // 1. Abrir a página do Battleship
        jogo.abrirPagina();

        // 2. Aceitar o consentimento, caso apareça
        jogo.aceitarConsentimentoSeExistir();

        // 3. Selecionar jogar contra o robot
        jogo.jogarContraRobot();

        // 4. Introduzir nickname
        jogo.inserirNickname("JogadorTeste14");

        // 5. Avançar para o jogo
        jogo.avancarParaJogo();

        // 6. Confirmar que o tabuleiro do adversário aparece
        assertTrue(
                jogo.verificarTabuleiro(),
                "O tabuleiro do adversário não foi apresentado."
        );
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
