
package iscteiul.ista.blackbattleship.selenide.pages;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.disappear;


public class UserStory5Page {

    private final SelenideElement robotModeButton =
            $(".w-100:nth-child(2) > .btn .flex-grow-1");

    private final SelenideElement nicknameInput =
            $(".input-xl");

    private final SelenideElement continueButton =
            $(".p-3 > .btn");

    public void abrirPagina() {
        Configuration.browserSize = "1288x697";
        open("https://papergames.io/pt-br/batalha-naval");
    }

    public void aceitarConsentimentoSeExistir() {

        SelenideElement consentButton =
                $("button.fc-button.fc-cta-consent");

        if (consentButton.exists()) {
            consentButton.shouldBe(visible);
            consentButton.click();
        }

        $(".fc-footer-buttons").should(disappear);
    }

    public void jogarContraRobot() {
        robotModeButton.shouldBe(visible).click();
    }

    public void introduzirNickname(String nickname) {

        SelenideElement campoNickname =
                $("input[formcontrolname='username']");

        campoNickname.shouldBe(visible);
        campoNickname.shouldBe(enabled);
        campoNickname.setValue(nickname);
    }

    public void avancar() {
        continueButton.shouldBe(visible).click();
    }

    public String obterURLAtual() {
        return WebDriverRunner.url();
    }
}
