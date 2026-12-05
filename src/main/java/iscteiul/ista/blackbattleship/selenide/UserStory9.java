package iscteiul.ista.blackbattleship.selenide;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.TimeoutException;

import java.time.Duration;

import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.Wait;

/**
 * Page Object em Selenide para a User Story 9:
 * Verifica a indicação visual no tabuleiro após efetuar um disparo (acerto ou falha).
 */
public class UserStory9 {

    private final ElementsCollection enemyCells = $$(".opponent td[class*='cell-']");
    private final SelenideElement turnIndicator = $(".opponent .header");
    private static final String HIT_MARKER = ".hit";
    private static final String MISS_MARKER = ".no-hit";

    /**
     * Abre a página do jogo e inicia uma partida contra o computador.
     */
    public void abrirEIniciarJogoContraRobot() {
        GameSetupHelper.iniciarPartidaContraRobot();
    }

    /**
     * Efetua um disparo sobre a célula indicada pelo índice na grelha inimiga e verifica
     * se houve alteração visual (conteúdo HTML e marcadores de acerto/falha) nessa célula.
     *
     * @param cellIndex índice da célula alvo no tabuleiro adversário.
     * @return {@code true} se o estado visual da célula mudou após o disparo.
     */
    public boolean dispararEVerificarMudancaVisual(int cellIndex) {
        int total = enemyCells.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15)).size();
        if (cellIndex < 0 || cellIndex >= total) {
            return false;
        }

        esperarTurnoDoJogador();

        SelenideElement targetCell = enemyCells.get(cellIndex);
        String htmlAntes = targetCell.innerHtml();

        targetCell.scrollIntoView("{block: 'center'}").click();

        if (!aguardarIndicadorNaCelula(cellIndex)) {
            // Caso o primeiro clique tenha coincidido com transição inicial, volta a tentar
            esperarTurnoDoJogador();
            enemyCells.get(cellIndex).scrollIntoView("{block: 'center'}").click();
            if (!aguardarIndicadorNaCelula(cellIndex)) {
                return false;
            }
        }

        String htmlDepois = enemyCells.get(cellIndex).innerHtml();
        boolean mudouHtml = htmlDepois != null && !htmlDepois.equals(htmlAntes);
        return mudouHtml && celulaTemIndicadorDeAcertoOuFalha(cellIndex);
    }

    /**
     * Verifica se a célula disparada apresenta explicitamente um estado de acerto ou falha.
     *
     * @param cellIndex índice da célula disparada.
     * @return {@code true} se a célula contiver indicador visual de acerto (.hit) ou água (.no-hit).
     */
    public boolean celulaTemIndicadorDeAcertoOuFalha(int cellIndex) {
        if (cellIndex < 0 || cellIndex >= enemyCells.size()) {
            return false;
        }
        SelenideElement targetCell = enemyCells.get(cellIndex);
        return targetCell.$(HIT_MARKER).exists() || targetCell.$(MISS_MARKER).exists();
    }

    private boolean aguardarIndicadorNaCelula(int cellIndex) {
        try {
            Wait().withTimeout(Duration.ofSeconds(5))
                    .until(d -> celulaTemIndicadorDeAcertoOuFalha(cellIndex));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void esperarTurnoDoJogador() {
        turnIndicator.shouldHave(cssClass("attack"), Duration.ofSeconds(15));
    }
}