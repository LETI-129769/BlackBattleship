
package iscteiul.ista.blackbattleship;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Classe de testes referente à User Story 4.
 * Testa a criação de uma partida com um amigo e a obtenção
 * de um link de convite.
 */
public class UserStory6Test {

    private WebDriver driver;
    private UserStory6 pagina;

    /**
     * Inicializa o navegador e a Page Object.
     */
    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();

        pagina = new UserStory6(driver);
    }

    /**
     * Testa a criação de um jogo com um amigo.
     */
    @Test
    public void testarCriarJogoComAmigo() {

        // 1. Abrir a página do Battleship
        pagina.abrirPagina();

        // 2. Aceitar o consentimento, caso apareça
        pagina.aceitarConsentimentoSeExistir();

        // 3. Escolher jogar com um amigo
        pagina.jogarComAmigo();

        // 4. Introduzir um nickname
        pagina.introduzirNickname("JogadorTeste14");

        // 5. Avançar para criar a partida
        pagina.avancar();

        // 6. Esperar que a partida seja criada
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(d -> d.getCurrentUrl().contains("/en/r/"));

        // 7. Obter o link de convite
        String link = pagina.obterLinkConvite();

        // 8. Verificar se o link foi gerado
        assertNotNull(
                link,
                "O link de convite não foi encontrado."
        );

        assertFalse(
                link.trim().isEmpty(),
                "O link de convite está vazio."
        );
    }

    /**
     * Fecha o navegador depois do teste.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
