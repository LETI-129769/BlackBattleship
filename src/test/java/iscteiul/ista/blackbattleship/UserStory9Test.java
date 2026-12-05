package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação JUnit para a User Story 9.
 * Utiliza a Page Object Class {@link UserStory9} para validar o feedback visual dos disparos.
 */
public class UserStory9Test {
    private WebDriver driver;
    private UserStory9 userStory9;

    /**
     * Inicializa o WebDriver do Chrome, maximiza a janela e cria a instância do Page Object
     * antes da execução de cada teste.
     */
    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        userStory9 = new UserStory9(driver);
    }

    /**
     * Encerra a sessão do navegador após a conclusão de cada teste.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Valida que, ao disparar sobre uma célula do tabuleiro adversário, essa célula apresenta
     * uma alteração visual correspondente a acerto ou falha.
     *
     * @throws InterruptedException caso alguma pausa de sincronização seja interrompida.
     */
    @Test
    public void testIndicacaoVisualDeAcertoOuFalha() throws InterruptedException {
        userStory9.abrirEIniciarJogoContraRobot();

        boolean mudouVisualmente = userStory9.dispararEVerificarMudancaVisual(0);
        assertTrue(mudouVisualmente, "A célula disparada deve apresentar uma alteração visual.");
        assertTrue(userStory9.celulaTemIndicadorDeAcertoOuFalha(0),
                "A célula deve indicar visualmente se o disparo acertou ou falhou.");
    }
}