package iscteiul.ista.blackbattleship.selenide;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;

import java.time.Duration;

import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.sleep;

/**
 * Classe auxiliar em Selenide para iniciar uma partida contra o robot,
 * tratando automaticamente o banner de cookies e o pedido inicial de nickname.
 */
public class GameSetupHelper {

    public static final String GAME_URL = "https://papergames.io/en/battleship";

    private static final String COOKIE_ACCEPT_BUTTON = "button.fc-cta-consent, button[aria-label='Consent']";
    private static final String COOKIE_OVERLAY = ".fc-dialog-scrollable-content";
    private static final String PLAY_ROBOT_BUTTON = ".w-100:nth-child(2) > .btn .flex-grow-1";
    private static final String NICKNAME_INPUT = "input[minlength='3']";
    private static final String NICKNAME_SUBMIT_BUTTON = "button[class$='btn-secondary']";
    private static final String ENEMY_CELLS = ".opponent td[class*='cell-']";

    public static void iniciarPartidaContraRobot() {
        open(GAME_URL);

        // 1. Aceita o banner de cookies se aparecer e aguarda que o overlay feche
        aceitarCookiesSeExistir();

        // 2. Clica em "Play vs Robot"
        $(PLAY_ROBOT_BUTTON).shouldBe(visible, Duration.ofSeconds(15))
                .shouldBe(enabled, Duration.ofSeconds(15))
                .click();

        // 3. Preenche e submete o nickname se o pop-up aparecer
        inserirNicknameSePedido("PlayerTest");

        // 4. Aguarda que o tabuleiro adversário esteja visível e estável
        $$(ENEMY_CELLS).shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15));
        $$(ENEMY_CELLS).first().shouldBe(visible, Duration.ofSeconds(15));
        sleep(500);
    }

    private static void aceitarCookiesSeExistir() {
        SelenideElement acceptBtn = $(COOKIE_ACCEPT_BUTTON);
        try {
            acceptBtn.shouldBe(visible, Duration.ofSeconds(8))
                    .shouldBe(enabled, Duration.ofSeconds(5))
                    .click();
            acceptBtn.should(disappear, Duration.ofSeconds(8));
            if ($(COOKIE_OVERLAY).exists()) {
                $(COOKIE_OVERLAY).should(disappear, Duration.ofSeconds(8));
            }
        } catch (UIAssertionError ignored) {
            // Não apareceu banner de cookies
        }
    }

    private static void inserirNicknameSePedido(String nickname) {
        SelenideElement input = $(NICKNAME_INPUT);
        try {
            input.shouldBe(visible, Duration.ofSeconds(5)).setValue(nickname);

            try {
                $(NICKNAME_SUBMIT_BUTTON).shouldBe(visible, Duration.ofSeconds(5)).click();
            } catch (UIAssertionError e) {
                input.pressEnter();
            }

            input.should(disappear, Duration.ofSeconds(10));
        } catch (UIAssertionError ignored) {
            // Não foi pedido nickname
        }
    }
}