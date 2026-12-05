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
 * Classe de testes de aceitação JUnit 5 com Selenide para a User Story 10.
 * Utiliza a Page Object Class {@link UserStory10} para validar a jogada extra após acerto.
 */
public class UserStory10Test {
    private UserStory10 userStory10;

    @BeforeAll
    public static void globalSetUp() {
        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";
        Configuration.timeout = 15000;
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
    }

    /**
     * Instancia o Page Object antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        userStory10 = new UserStory10();
    }

    /**
     * Encerra a sessão do navegador após a execução de cada teste.
     */
    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    /**
     * Verifica se o jogador mantém o turno e consegue efetuar um novo disparo
     * imediatamente após atingir um navio adversário.
     */
    @Test
    public void testVoltarADispararAposAcerto() {
        userStory10.iniciarPartida();

        int indiceAcerto = userStory10.dispararAteAcertarNavio();
        assertTrue(indiceAcerto >= 0, "Deveria ter sido encontrado pelo menos um navio adversário.");
        assertTrue(userStory10.eTurnoDoJogador(), "Após acertar num navio, o turno deve continuar a ser do jogador.");
        assertTrue(userStory10.efetuarDisparoExtra(indiceAcerto + 1),
                "O jogador deve conseguir realizar um disparo consecutivo imediatamente após o acerto.");
    }
}