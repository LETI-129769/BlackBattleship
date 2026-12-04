package iscteiul.ista.blackbattleship.selenide.pages;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
import static com.codeborne.selenide.Selenide.*;

public class UserStory8Page {

    private final SelenideElement robotModeButton =
            $(".w-100:nth-child(2) > .btn .flex-grow-1");

    private final SelenideElement nicknameInput =
            $("input[formcontrolname='username']");

    private final SelenideElement continueButton =
            $(".p-3 > .btn");

    // Tabuleiro do adversário (robot)
    private final SelenideElement opponentBoard =
            $("[id^='board_ai']");

    // Elementos que representam os tabuleiros
    private final ElementsCollection boards =
            $$("[id^='board']");

    public void abrirPagina() {
        Configuration.browserSize = "1288x697";
        Configuration.timeout = 20000;
        open("https://papergames.io/pt-br/batalha-naval");
    }

    public void aceitarConsentimentoSeExistir() {
        SelenideElement consentButton =
                $("button.fc-button.fc-cta-consent");

        if (consentButton.exists()) {
            consentButton.shouldBe(visible).click();
        }

        $(".fc-footer-buttons").should(disappear);
    }

    public void iniciarJogo() {
        robotModeButton.shouldBe(visible).click();
    }

    public void inserirNickname(String nickname) {
        nicknameInput.shouldBe(visible);
        nicknameInput.shouldBe(enabled);
        nicknameInput.setValue(nickname);
    }

    public void avancarParaJogo() {
        $(".fc-footer-buttons").should(disappear);
        continueButton.shouldBe(visible).click();
    }

    public boolean verificarDoisTabuleiros() {

        // Confirma que o tabuleiro do robot está visível
        opponentBoard.shouldBe(visible);

        // Aguarda que pelo menos dois tabuleiros estejam visíveis
        boards.filter(visible)
                .shouldHave(sizeGreaterThanOrEqual(2));

        return boards.filter(visible).size() >= 2;
    }
}