package iscteiul.ista.blackbattleship.selenide;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação JUnit 5 com Selenide para a User Story 12.
 * Utiliza a Page Object Class {@link UserStory12} para validar a disponibilidade,
 * consumo e diferentes áreas de impacto dos mísseis.
 */
public class UserStory12Test {
    private UserStory12 userStory12;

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
        userStory12 = new UserStory12();
    }

    /**
     * Encerra a sessão do navegador após a conclusão de cada teste.
     */
    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    /**
     * Valida a visibilidade dos quatro tipos de mísseis (simples, grande, chuva e nuclear),
     * testa o disparo do míssil simples (1 célula), testa o míssil grande inicial (> 1 célula e consumo),
     * e recolhe presentes para desbloquear e testar um míssil especial adicional (preferencialmente chuva ou nuclear).
     */
    @Test
    public void testUtilizacaoDeDiferentesTiposDeMisseis() {
        userStory12.iniciarPartida();

        assertTrue(userStory12.todosOsTiposDeMisseisEstaoVisiveis(),
                "Os quatro tipos de mísseis (simples, grande, chuva e nuclear) devem estar visíveis.");
        assertTrue(userStory12.missilEstaDisponivel("simple"),
                "O míssil simples deve estar disponível no início da partida.");
        assertTrue(userStory12.missilEstaDisponivel("large"),
                "O míssil grande deve estar disponível no início da partida.");

        // 1. Disparo com míssil simples (impacta 1 célula)
        userStory12.selecionarMissil("simple");
        int impactoSimples = userStory12.dispararEContarCelulasImpactadas(0);
        assertEquals(1, impactoSimples, "O míssil simples deve impactar exatamente 1 célula.");

        // 2. Disparo com míssil grande inicial (impacta > 1 célula e consome munição)
        int qtdLargeAntes = userStory12.obterQuantidadeMissil("large");
        userStory12.selecionarMissil("large");
        int alvoLarge = userStory12.encontrarCelulaAlvoParaArea();
        int impactoLarge = userStory12.dispararEContarCelulasImpactadas(alvoLarge);
        assertTrue(impactoLarge > 1, "O míssil grande deve atingir uma área superior a 1 célula.");

        int qtdLargeDepois = userStory12.obterQuantidadeMissil("large");
        assertTrue(qtdLargeDepois < qtdLargeAntes,
                "A utilização do míssil grande deve reduzir a sua quantidade disponível.");

        // 3. Tenta desbloquear e testar os mísseis especiais adicionais (rain e nuclear) enquanto o jogo decorre
        List<String> misseisPendentes = new ArrayList<>(Arrays.asList("rain", "nuclear"));
        int especiaisAdicionaisTestados = 0;

        while (!misseisPendentes.isEmpty()) {
            String missilDesbloqueado = userStory12.desbloquearMissilEntre(misseisPendentes);
            if (missilDesbloqueado == null) {
                System.out.println("[INFO US12] A partida terminou antes de desbloquear: " + misseisPendentes);
                break;
            }

            int alvoExtra = userStory12.encontrarCelulaAlvoParaArea();
            int impactoExtra = userStory12.usarMissilEContarCelulasImpactadas(missilDesbloqueado, alvoExtra);
            assertTrue(impactoExtra > 1,
                    "O míssil especial (" + missilDesbloqueado + ") deve atingir mais de 1 célula.");

            especiaisAdicionaisTestados++;
            misseisPendentes.remove(missilDesbloqueado);
        }

        assertTrue(especiaisAdicionaisTestados >= 1,
                "Deve ser possível desbloquear e utilizar pelo menos um míssil especial adicional durante a partida.");
    }
}