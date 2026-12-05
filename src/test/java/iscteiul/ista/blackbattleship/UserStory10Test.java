package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação JUnit para a User Story 10.
 * Utiliza a Page Object Class {@link UserStory10} para validar a jogada extra após acerto.
 */
public class UserStory10Test {
    private WebDriver driver;
    private UserStory10 userStory10;

    /**
     * Inicializa o WebDriver do Chrome e instancia o Page Object antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        userStory10 = new UserStory10(driver);
    }

    /**
     * Encerra a sessão do navegador após a execução de cada teste.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Verifica se o jogador mantém o turno e consegue efetuar um novo disparo
     * imediatamente após atingir um navio adversário.
     *
     * @throws InterruptedException caso alguma pausa de sincronização seja interrompida.
     */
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