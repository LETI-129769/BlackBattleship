package iscteiul.ista.blackbattleship.selenide;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação JUnit 5 com Selenide para a User Story 11.
 * Utiliza a Page Object Class {@link UserStory11} para encontrar presentes que fornecem novas armas.
 */
public class UserStory11Test {
    private UserStory11 userStory11;

    @BeforeAll
    public static void globalSetUp() {
        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";
        Configuration.timeout = 15000;
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
    }

    /**
     * Cria a instância do Page Object antes da execução de cada teste.
     */
    @BeforeEach
    public void setUp() {
        userStory11 = new UserStory11();
    }

    /**
     * Encerra a sessão do navegador após a conclusão de cada teste.
     */
    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    /**
     * Verifica que surgem presentes visíveis durante a partida no tabuleiro adversário e que disparar
     * sobre um presente aumenta o total de armas especiais disponíveis para o jogador.
     */
    @Test
    public void testRecolherPresenteEObterArmaAdicional() {
        userStory11.iniciarPartida();

        boolean presenteEncontrado = userStory11.jogarAteAparecerPresente();
        assertTrue(presenteEncontrado && userStory11.existemPresentesNoTabuleiro(),
                "Devem existir presentes visíveis para recolha durante a partida.");

        int armasAntes = userStory11.obterTotalArmasAdicionais();
        userStory11.dispararEmPresente();
        int armasDepois = userStory11.obterTotalArmasAdicionais();

        assertTrue(armasDepois > armasAntes,
                "A recolha do presente através de disparo deve aumentar o número de armas adicionais.");
    }
}