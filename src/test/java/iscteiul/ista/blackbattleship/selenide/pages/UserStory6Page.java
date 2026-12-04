
package iscteiul.ista.blackbattleship.selenide.pages;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Selenide.*;

public class UserStory6Page {

    private final SelenideElement friendButton =
            $(".w-100:nth-child(1) > .btn-lg .flex-grow-1");

    private final SelenideElement nicknameInput =
            $("input[formcontrolname='username']");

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
            consentButton.shouldBe(visible).click();
        }

        $(".fc-footer-buttons").should(disappear);
    }

    public void jogarComAmigo() {
        friendButton.shouldBe(visible).click();
    }

    public void introduzirNickname(String nickname) {
        nicknameInput.shouldBe(visible);
        nicknameInput.shouldBe(enabled);
        nicknameInput.setValue(nickname);
    }

    public void avancar() {
        $(".fc-footer-buttons").should(disappear);
        continueButton.shouldBe(visible).click();
    }

    public String obterLinkConvite() {
        return WebDriverRunner.url();
    }
}
