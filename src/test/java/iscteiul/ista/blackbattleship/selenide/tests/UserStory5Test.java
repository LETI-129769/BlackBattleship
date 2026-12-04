package iscteiul.ista.blackbattleship.selenide.tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import iscteiul.ista.blackbattleship.selenide.pages.UserStory5Page;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserStory5Test {

    private UserStory5Page pagina;

    @BeforeEach
    public void setUp() {
        pagina = new UserStory5Page();
    }

    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    @Test
    public void testarJogarSemCriarConta() {
        pagina.abrirPagina();
        pagina.aceitarConsentimentoSeExistir();
        pagina.jogarContraRobot();
        pagina.introduzirNickname("JogadorTeste14");
        pagina.avancar();

        webdriver().shouldHave(urlContaining("/pt-br/r/"));

        assertTrue(
                pagina.obterURLAtual().contains("/pt-br/r/"),
                "O jogador não conseguiu entrar no jogo."
        );
    }
}
