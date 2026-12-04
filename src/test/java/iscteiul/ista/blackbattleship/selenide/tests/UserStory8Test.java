package iscteiul.ista.blackbattleship.selenide.tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import iscteiul.ista.blackbattleship.selenide.pages.UserStory8Page;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserStory8Test {

    private UserStory8Page pagina;

    @BeforeEach
    public void setUp() {
        pagina = new UserStory8Page();
    }

    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    @Test
    public void testarVisualizacaoDosDoisTabuleiros() {

        // 1. Abrir a página do Battleship
        pagina.abrirPagina();

        // 2. Aceitar o consentimento, caso apareça
        pagina.aceitarConsentimentoSeExistir();

        // 3. Iniciar jogo contra o robot
        pagina.iniciarJogo();

        // 4. Introduzir nickname
        pagina.inserirNickname("JogadorTeste14");

        // 5. Avançar para a partida
        pagina.avancarParaJogo();

        // 6. Confirmar que entrou na sala de jogo
        webdriver().shouldHave(urlContaining("/pt-br/r/"));

        // 7. Confirmar que os dois tabuleiros estão visíveis
        assertTrue(
                pagina.verificarDoisTabuleiros(),
                "Não foram encontrados os dois tabuleiros da partida."
        );
    }
}