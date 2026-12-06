package testSuite129797_UserStories9to12.tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Description;
import io.qameta.allure.selenide.AllureSelenide;
import iscteiul.ista.blackbattleship.GameSetupHelper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;
import testSuite129797_UserStories9to12.pages.BattleBoardPage;
import testSuite129797_UserStories9to12.pages.HomePage;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// page_url = https://papergames.io/en/battleship
public class CombatSuiteTest {

    private static final String GAME_URL = "https://papergames.io/en/battleship";
    private BattleBoardPage battleBoardPage;

    @BeforeAll
    static void setUpAll() {
        Configuration.browser = "chrome";
        Configuration.timeout = 15000;
        Configuration.browserSize = "1920x1080";
        Configuration.pageLoadStrategy = "eager";
        Configuration.pageLoadTimeout = 60_000;
        // Regista automaticamente os passos e screenshots no Allure Report
        SelenideLogger.addListener("allure", new AllureSelenide());
    }

    @BeforeEach
    void setUp() {
        HomePage homePage = open(HomePage.GAME_URL, HomePage.class);
        try {
            open(HomePage.GAME_URL);
        } catch (org.openqa.selenium.TimeoutException e) {
            closeWebDriver();
            open(HomePage.GAME_URL);
        }
        battleBoardPage = homePage.iniciarPartidaContraRobot("PlayerTest");
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }

    @Test
    @DisplayName("US 9 - Indicação visual de acerto ou falha após disparo")
    @Description("Verifica se ao disparar numa célula do tabuleiro adversário aparece o marcador de acerto ou falha.")
    void userStory9_indicacaoVisualDisparo() {
        boolean mudouVisualmente = battleBoardPage.dispararEVerificarMudancaVisual(0);
        assertTrue(mudouVisualmente, "A célula disparada devia apresentar indicação visual de acerto ou falha.");
    }

    @Test
    @DisplayName("US 10 - Voltar a disparar após atingir um navio")
    @Description("Verifica que, após acertar num navio adversário, o jogador mantém o turno e consegue efetuar um disparo extra.")
    void userStory10_voltarADispararAposAcerto() {
        int hitIndex = battleBoardPage.dispararAteAcertarNavio();

        assertTrue(hitIndex >= 0, "Devia ter encontrado e atingido pelo menos um navio adversário.");

        assertTrue(battleBoardPage.eTurnoDoJogador(),
                "Após atingir um navio, o turno deve continuar a pertencer ao jogador.");

        boolean disparoExtraRegistado = battleBoardPage.efetuarDisparoExtra(hitIndex + 1);
        assertTrue(disparoExtraRegistado,
                "Devia ser possível efetuar um disparo extra imediatamente após o acerto.");
    }

    @Test
    @DisplayName("US 11 - Encontrar e recolher presentes para obter armas adicionais")
    @Description("Joga até surgir um presente no tabuleiro adversário, dispara sobre ele e verifica o aumento no número de armas especiais.")
    void userStory11_recolherPresenteParaObterArmas() {
        boolean apareceuPresente = battleBoardPage.jogarAteAparecerPresente();

        // Se a ligação cair ou a partida terminar antes de surgir um presente, reinicia o browser e tenta de novo (até 3 tentativas)
        for (int tentativa = 1; tentativa < 3 && !apareceuPresente; tentativa++) {
            Selenide.closeWebDriver();
            setUp();
            apareceuPresente = battleBoardPage.jogarAteAparecerPresente();
        }

        assertTrue(apareceuPresente, "Devia ter surgido pelo menos um presente (?) no tabuleiro adversário após 3 tentativas.");

        int armasAntes = battleBoardPage.obterTotalArmasAdicionais();
        battleBoardPage.dispararEmPresente();
        int armasDepois = battleBoardPage.obterTotalArmasAdicionais();

        assertTrue(armasDepois > armasAntes,
                "O número de armas adicionais devia ter aumentado após disparar no presente (antes="
                        + armasAntes + ", depois=" + armasDepois + ").");
    }

    @Test
    @DisplayName("US 12 - Utilização de diferentes tipos de mísseis e respetivas áreas de impacto")
    @Description("Valida a visibilidade dos 4 mísseis, o disparo de 1 célula do míssil simples e o consumo/área de impacto de mísseis especiais.")
    void userStory12_utilizarDiferentesTiposDeMisseis() {
        battleBoardPage.aguardarPainelArmasVisivel();
        assertTrue(battleBoardPage.todosOsTiposDeMisseisEstaoVisiveis(),
                "Os 4 tipos de mísseis (simple, large, rain, nuclear) deviam estar visíveis no painel de armas.");

        // 1. Testar míssil simples (deve impactar exatamente 1 célula)
        int impactoSimples = battleBoardPage.usarMissilEContarCelulasImpactadas("simple", 0);
        assertEquals(1, impactoSimples, "O míssil simples devia impactar exatamente 1 célula.");

        // 2. Testar o primeiro míssil especial disponível (por defeito costuma ser o 'large')
        String primeiroEspecial = battleBoardPage.obterMissilEspecialDisponivel(null);
        if (primeiroEspecial == null) {
            primeiroEspecial = battleBoardPage.desbloquearMissilEntre(List.of("large", "rain", "nuclear"));
        }
        assertNotNull(primeiroEspecial, "Devia existir ou ser desbloqueado pelo menos um míssil especial.");

        int qtdAntes = battleBoardPage.obterQuantidadeMissil(primeiroEspecial);
        int celulaAlvo = battleBoardPage.encontrarCelulaAlvoParaArea();
        int impactoEspecial = battleBoardPage.usarMissilEContarCelulasImpactadas(primeiroEspecial, celulaAlvo);
        int qtdDepois = battleBoardPage.obterQuantidadeMissil(primeiroEspecial);

        assertTrue(impactoEspecial > 1,
                "O míssil especial '" + primeiroEspecial + "' devia impactar mais do que 1 célula (impactadas=" + impactoEspecial + ").");
        assertTrue(qtdDepois < qtdAntes,
                "A quantidade do míssil '" + primeiroEspecial + "' devia diminuir após o disparo (antes=" + qtdAntes + ", depois=" + qtdDepois + ").");

        // 3. Tentar desbloquear e testar um segundo tipo de míssil especial (ex.: rain ou nuclear)
        String missilJaTestado = primeiroEspecial;
        List<String> pendentes = List.of("rain", "nuclear", "large").stream()
                .filter(tipo -> !tipo.equalsIgnoreCase(missilJaTestado))
                .toList();
        String segundoEspecial = battleBoardPage.desbloquearMissilEntre(pendentes);

        if (segundoEspecial != null) {
            int alvoSegundo = battleBoardPage.encontrarCelulaAlvoParaArea();
            int impactoSegundo = battleBoardPage.usarMissilEContarCelulasImpactadas(segundoEspecial, alvoSegundo);
            assertTrue(impactoSegundo > 1,
                    "O segundo míssil especial '" + segundoEspecial + "' devia impactar mais do que 1 célula (impactadas=" + impactoSegundo + ").");
        }
    }

}