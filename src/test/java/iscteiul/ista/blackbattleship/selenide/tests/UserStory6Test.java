
package iscteiul.ista.blackbattleship.selenide.tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import iscteiul.ista.blackbattleship.selenide.pages.UserStory6Page;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class UserStory6Test {

    private UserStory6Page pagina;

    @BeforeEach
    public void setUp() {
        pagina = new UserStory6Page();
    }

    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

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
        webdriver().shouldHave(urlContaining("/pt-br/r/"));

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
}
