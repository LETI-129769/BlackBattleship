package testSuite129797_UserStories9to12.pages;

import com.codeborne.selenide.ClickOptions;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Condition.interactable;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;

public class HomePage {

    public static final String GAME_URL = "https://papergames.io/en/battleship";

    @FindBy(css = "button.fc-cta-consent, button[aria-label='Consent'], button[aria-label='Consentir']")
    private SelenideElement cookieAcceptButton;

    @FindBy(css = ".w-100:nth-child(2) > .btn")
    private SelenideElement playRobotButton;

    @FindBy(css = "input[minlength='3']")
    private SelenideElement nicknameInput;

    @FindBy(css = "button[class$='btn-secondary']")
    private SelenideElement nicknameSubmitButton;

    /**
     * Inicia uma partida contra o computador e devolve o Page Object do tabuleiro pronto a jogar.
     *
     * @param nickname nome de jogador a utilizar caso o pop-up seja apresentado.
     * @return instância inicializada de {@link BattleBoardPage}.
     */
    public BattleBoardPage iniciarPartidaContraRobot(String nickname) {
        clicarEmJogarContraRobot();
        inserirNicknameSePedido(nickname);

        BattleBoardPage battleBoardPage = page(BattleBoardPage.class);
        try {
            battleBoardPage.aguardarTabuleiroVisivel();
        } catch (UIAssertionError e) {
            // Caso o banner tenha surgido tardiamente ou o primeiro clique não tenha arrancado a partida
            aceitarCookiesSeExistir(3);
            if (playRobotButton.exists() && playRobotButton.isDisplayed()) {
                clicarEmJogarContraRobot();
                inserirNicknameSePedido(nickname);
            }
            battleBoardPage.aguardarTabuleiroVisivel();
        }
        return battleBoardPage;
    }

    /**
     * Aceita o banner de cookies caso apareça nos primeiros 10 segundos.
     */
    public void aceitarCookiesSeExistir() {
        aceitarCookiesSeExistir(10);
    }

    private void aceitarCookiesSeExistir(int timeoutSegundos) {
        try {
            cookieAcceptButton.shouldBe(visible, Duration.ofSeconds(timeoutSegundos));
        } catch (UIAssertionError ignored) {
            // O banner de cookies não apareceu dentro do tempo limite
            return;
        }

        // O banner apareceu: garante que o clique o fecha realmente (até 3 tentativas)
        for (int tentativa = 0; tentativa < 3; tentativa++) {
            if (!cookieAcceptButton.exists() || !cookieAcceptButton.isDisplayed()) {
                return;
            }
            try {
                sleep(300); // Deixa terminar a animação de abertura do modal
                if (tentativa < 2) {
                    cookieAcceptButton.shouldBe(interactable, Duration.ofSeconds(4)).click();
                } else {
                    cookieAcceptButton.click(ClickOptions.usingJavaScript());
                }
                cookieAcceptButton.should(disappear, Duration.ofSeconds(5));
                sleep(300); // Deixa o overlay/backdrop desaparecer por completo
                return;
            } catch (UIAssertionError ignored) {
                // Tenta novamente fechar o banner
            }
        }
    }

    private void clicarEmJogarContraRobot() {
        for (int tentativa = 0; tentativa < 3; tentativa++) {
            aceitarCookiesSeExistir(tentativa == 0 ? 10 : 2);

            try {
                playRobotButton
                        .shouldBe(interactable, Duration.ofSeconds(15))
                        .scrollIntoView("{block: \"center\"}")
                        .click();
                return;
            } catch (UIAssertionError e) {
                // Se as cookies apareceram exatamente na hora do clique, fecha-as antes de repetir
                if (cookieAcceptButton.exists() && cookieAcceptButton.isDisplayed()) {
                    aceitarCookiesSeExistir(3);
                    continue;
                }
                if (tentativa == 2) {
                    playRobotButton.click(ClickOptions.usingJavaScript());
                    return;
                }
                sleep(500);
            }
        }
    }

    /**
     * Preenche e submete o nickname caso o modal de identificação apareça.
     *
     * @param nickname nome de jogador a introduzir.
     */
    public void inserirNicknameSePedido(String nickname) {
        if (cookieAcceptButton.exists() && cookieAcceptButton.isDisplayed()) {
            aceitarCookiesSeExistir(3);
        }

        try {
            nicknameInput.shouldBe(visible, Duration.ofSeconds(5)).setValue(nickname);

            try {
                nicknameSubmitButton.shouldBe(interactable, Duration.ofSeconds(3)).click();
            } catch (UIAssertionError e) {
                nicknameInput.pressEnter();
            }

            nicknameInput.shouldBe(disappear, Duration.ofSeconds(5));
        } catch (UIAssertionError ignored) {
            // Não foi pedido nickname
        }
    }
}