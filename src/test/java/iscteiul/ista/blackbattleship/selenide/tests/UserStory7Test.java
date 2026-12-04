package iscteiul.ista.blackbattleship.selenide.tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import iscteiul.ista.blackbattleship.selenide.pages.UserStory7Page;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserStory7Test {

    private UserStory7Page pagina;

    @BeforeEach
    public void setUp() {
        pagina = new UserStory7Page();
    }

    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    @Test
    public void testarJogarContraRobot() {

        // 1. Abrir a página do Battleship
        pagina.abrirPagina();

        // 2. Aceitar o consentimento, caso apareça
        pagina.aceitarConsentimentoSeExistir();

        // 3. Selecionar jogar contra o robot
        pagina.jogarContraRobot();

        // 4. Introduzir nickname
        pagina.inserirNickname("JogadorTeste14");

        // 5. Avançar para o jogo
        pagina.avancarParaJogo();

        // 6. Confirmar que o URL corresponde à sala de jogo
        webdriver().shouldHave(urlContaining("/pt-br/r/"));

        // 7. Confirmar que o tabuleiro do adversário aparece
        assertTrue(
                pagina.verificarTabuleiro(),
                "O tabuleiro do adversário não foi apresentado."
        );
    }
}