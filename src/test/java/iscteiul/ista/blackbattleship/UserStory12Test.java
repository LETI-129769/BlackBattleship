package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
* Classe de testes de aceitação JUnit para a User Story 12.
* Utiliza a Page Object Class {@link UserStory12} para validar a disponibilidade,
* consumo e diferentes áreas de impacto dos mísseis.
*/
public class UserStory12Test {
private WebDriver driver;
private UserStory12 userStory12;

/**
 * Inicializa o WebDriver do Chrome, maximiza a janela e cria a instância do Page Object
 * antes da execução de cada teste.
 */
@BeforeEach
public void setUp() {
    driver = new ChromeDriver();
    driver.manage().window().maximize();
    userStory12 = new UserStory12(driver);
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
 * Valida a visibilidade dos quatro tipos de mísseis (simples, grande, chuva e nuclear),
 * testa o disparo do míssil simples (1 célula), testa o míssil grande inicial (> 1 célula e consumo),
 * e recolhe presentes para desbloquear e testar um míssil especial adicional (preferencialmente chuva ou nuclear).
 *
 * @throws InterruptedException caso alguma pausa de sincronização seja interrompida.
 */
@Test
public void testUtilizacaoDeDiferentesTiposDeMisseis() throws InterruptedException {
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