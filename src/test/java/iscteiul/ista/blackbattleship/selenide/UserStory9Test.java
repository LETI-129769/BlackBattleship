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
 * Classe de testes de aceitação JUnit 5 com Selenide para a User Story 9.
 * Utiliza a Page Object Class {@link UserStory9} para validar o feedback visual dos disparos.
 */
public class UserStory9Test {
    private UserStory9 userStory9;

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
        userStory9 = new UserStory9();
    }

    /**
     * Encerra a sessão do navegador gerida pelo Selenide após a conclusão de cada teste.
     */
    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    /**
     * Valida que, ao disparar sobre uma célula do tabuleiro adversário, essa célula apresenta
     * uma alteração visual correspondente a acerto ou falha.
     */
    @Test
    public void testIndicacaoVisualDeAcertoOuFalha() {
        userStory9.abrirEIniciarJogoContraRobot();

        boolean mudouVisualmente = userStory9.dispararEVerificarMudancaVisual(0);
        assertTrue(mudouVisualmente, "A célula disparada deve apresentar uma alteração visual.");
        assertTrue(userStory9.celulaTemIndicadorDeAcertoOuFalha(0),
                "A célula deve indicar visualmente se o disparo acertou ou falhou.");
    }
}