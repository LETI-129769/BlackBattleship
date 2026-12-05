package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação JUnit para a User Story 11.
 * Utiliza a Page Object Class {@link UserStory11} para encontrar presentes que fornecem novas armas.
 */
public class UserStory11Test {
    private WebDriver driver;
    private UserStory11 userStory11;

    /**
     * Inicializa o WebDriver do Chrome, maximiza a janela e cria a instância do Page Object
     * antes da execução de cada teste.
     */
    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        userStory11 = new UserStory11(driver);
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
     * Verifica que surgem presentes visíveis durante a partida no tabuleiro adversário e que disparar
     * sobre um presente aumenta o total de armas especiais disponíveis para o jogador.
     *
     * @throws InterruptedException caso alguma pausa de sincronização seja interrompida.
     */
    @Test
    public void testRecolherPresenteEObterArmaAdicional() throws InterruptedException {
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