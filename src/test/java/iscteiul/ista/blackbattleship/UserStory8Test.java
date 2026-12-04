
package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserStory8Test {

    private WebDriver driver;
    private UserStory8 jogo;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();

        jogo = new UserStory8(driver);
    }

    @Test
    public void testarVisualizacaoDosDoisTabuleiros() {

        // 1. Abrir a página do Battleship.
        jogo.abrirPagina();

        // 2. Aceitar o consentimento, caso apareça.
        jogo.aceitarConsentimentoSeExistir();

        // 3. Iniciar jogo contra o robot.
        jogo.iniciarJogo();

        // 4. Introduzir nickname.
        jogo.inserirNickname("JogadorTeste14");

        // 5. Avançar para a partida.
        jogo.avancarParaJogo();

        jogo.diagnosticarPagina();

        // 6. Verificar se os dois tabuleiros estão visíveis.
        assertTrue(
                jogo.verificarDoisTabuleiros(),
                "Não foram encontrados os dois tabuleiros da partida."
        );
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            //driver.quit();
        }
    }
}
