package iscteiul.ista.blackbattleship.selenide;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import org.openqa.selenium.TimeoutException;

import java.time.Duration;

import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$; import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.Wait;

/**
 * Page Object em Selenide para a User Story 11:
 * Identifica presentes no tabuleiro adversário, dispara sobre eles e valida a obtenção de armas adicionais.
 */
public class UserStory11 {

    private final ElementsCollection enemyCells = $$(".opponent td[class*='cell-']");
    private final SelenideElement turnIndicator = $(".opponent .header");
    private final ElementsCollection giftCells = $$(".opponent td[class*='cell-']:has(svg[data-icon='question'])"); private final ElementsCollection weaponButtons = $$("#player_weapons button");

    private static final String HIT_MARKER = ".hit";
    private static final String HIT_OR_MISS_MARKER = ".hit, .no-hit";

    /**
     * Abre a aplicação e inicia uma partida contra o computador.
     */
    public void iniciarPartida() {
        GameSetupHelper.iniciarPartidaContraRobot();
    }

    /**
     * Avança a partida efetuando disparos normais até surgir pelo menos um presente ({@code ?})
     * no tabuleiro adversário.
     *
     * @return {@code true} se surgir um presente visível no tabuleiro; {@code false} caso contrário.
     */
    public boolean jogarAteAparecerPresente() {
        int totalCells = enemyCells.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15)).size();

        for (int i = 0; i < totalCells; i++) {
            if (existemPresentesNoTabuleiro()) {
                return true;
            }

            esperarTurnoDoJogador();

            if (existemPresentesNoTabuleiro()) {
                return true;
            }

            SelenideElement cell = enemyCells.get(i);
            if (celulaJaDisparada(cell)) {
                continue;
            }

            cell.scrollIntoView("{block: 'center'}").click();

            boolean registado = aguardarResultadoDisparo(cell);
            if (!registado) {
                esperarTurnoDoJogador();
                if (existemPresentesNoTabuleiro()) {
                    return true;
                }
                cell.scrollIntoView("{block: 'center'}").click();
                aguardarResultadoDisparo(cell);
            }

            if (existemPresentesNoTabuleiro()) {
                return true;
            }

            if (!celulaAcertada(cell)) {
                aguardarPassagemDeTurnoParaRobot();
            }
        }

        return existemPresentesNoTabuleiro();
    }

    /**
     * Verifica se existem presentes visíveis no tabuleiro inimigo.
     *
     * @return {@code true} se houver pelo menos um presente disponível.
     */
    public boolean existemPresentesNoTabuleiro() {
        return !giftCells.filter(visible).isEmpty();
    }

    /**
     * Conta a quantidade atual de armas especiais visíveis no inventário do jogador.
     *
     * @return total de armas especiais disponíveis.
     */
    public int obterTotalArmasAdicionais() {
        int total = 0;
        // Começa no índice 1 para ignorar o botão 0 (tiro default)
        for (int i = 1; i < weaponButtons.size(); i++) {
            SelenideElement btn = weaponButtons.get(i);
            boolean desativado = !btn.isEnabled() || btn.has(cssClass("disabled"));
            if (!btn.isDisplayed() || desativado) {
                continue;
            }
            String digits = btn.getText().replaceAll("\\D+", "");
            total += digits.isEmpty() ? 1 : Integer.parseInt(digits);
        }
        return total;
    }

    /**
     * Dispara sobre o primeiro presente encontrado no tabuleiro para o recolher
     * e aguarda pela atualização do inventário de armas.
     */
    public void dispararEmPresente() {
        esperarTurnoDoJogador();
        int armasAntes = obterTotalArmasAdicionais();

        SelenideElement gift = giftCells.filter(visible).first().shouldBe(visible);
        gift.scrollIntoView("{block: 'center'}").click();

        try {
            Wait().withTimeout(Duration.ofSeconds(5))
                    .until(d -> obterTotalArmasAdicionais() > armasAntes);
        } catch (TimeoutException ignored) {
            System.out.println("[DEBUG US11] Armas não aumentaram após disparar no presente. Total botões em #player_weapons: "
                    + weaponButtons.size());
            for (SelenideElement btn : weaponButtons) {
                System.out.println("[DEBUG US11] Botão arma -> enabled=" + btn.isEnabled()
                        + " | class=" + btn.getAttribute("class")
                        + " | text=" + btn.getText());
            }
        }
    }

    private boolean aguardarResultadoDisparo(SelenideElement cell) {
        try {
            cell.$(HIT_OR_MISS_MARKER).should(exist, Duration.ofSeconds(5));
            return true;
        } catch (UIAssertionError e) {
            return false;
        }
    }

    private void aguardarPassagemDeTurnoParaRobot() {
        try {
            turnIndicator.shouldNotHave(cssClass("attack"), Duration.ofSeconds(2));
        } catch (UIAssertionError ignored) {
            // Se o robot jogou demasiado rápido, continua
        }
    }

    private boolean celulaAcertada(SelenideElement cell) {
        return cell.$(HIT_MARKER).exists();
    }

    private boolean celulaJaDisparada(SelenideElement cell) {
        return cell.$(HIT_OR_MISS_MARKER).exists();
    }

    private void esperarTurnoDoJogador() {
        turnIndicator.shouldHave(cssClass("attack"), Duration.ofSeconds(15));
    }
}