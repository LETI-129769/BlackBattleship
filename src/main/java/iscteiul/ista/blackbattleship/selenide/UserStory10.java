package iscteiul.ista.blackbattleship.selenide;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/**
 * Page Object em Selenide para a User Story 10:
 * Valida que, após atingir um navio adversário, o jogador mantém o turno e consegue
 * efetuar um segundo disparo consecutivo sem o robot jogar entretanto.
 */
public class UserStory10 {

    private final ElementsCollection enemyCells = $$(".opponent td[class*='cell-']");
    private final SelenideElement turnIndicator = $(".opponent .header");

    private List<String> estadoInicialCelulasAdversario = List.of();
    private String estadoMeuTabuleiroNoAcerto = "";

    /**
     * Abre o jogo e inicia uma partida contra o robot.
     */
    public void iniciarPartida() {
        GameSetupHelper.iniciarPartidaContraRobot();
        enemyCells.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15));
        esperarTurnoDoJogador();
        estadoInicialCelulasAdversario = lerEstadoTodasCelulasAdversario();
        estadoMeuTabuleiroNoAcerto = "";
    }

    /**
     * Dispara sequencialmente nas células do tabuleiro adversário até detetar um acerto
     * (disparo registado no adversário em que o turno se mantém com o jogador e o robot não joga).
     *
     * @return índice da célula onde ocorreu o acerto, ou {@code -1} se não encontrar.
     */
    public int dispararAteAcertarNavio() {
        int totalCells = enemyCells.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15)).size();
        if (estadoInicialCelulasAdversario.size() != totalCells) {
            estadoInicialCelulasAdversario = lerEstadoTodasCelulasAdversario();
        }

        for (int index = 0; index < totalCells; index++) {
            if (celulaJaDisparada(index)) {
                continue;
            }

            esperarTurnoDoJogador();

            if (celulaJaDisparada(index)) {
                continue;
            }

            String meuTabuleiroAntes = lerEstadoMeuTabuleiro();
            boolean disparoRegistado = dispararEAguardarAlteracao(index);

            if (!disparoRegistado) {
                esperarTurnoDoJogador();
                if (!celulaJaDisparada(index)) {
                    disparoRegistado = dispararEAguardarAlteracao(index);
                }
                if (!disparoRegistado) {
                    continue;
                }
            }

            if (verificarSeManteveTurnoSemJogadaDoRobot(meuTabuleiroAntes)) {
                estadoMeuTabuleiroNoAcerto = meuTabuleiroAntes;
                return index;
            }
        }

        return -1;
    }

    /**
     * Verifica se o turno continua com o jogador imediatamente após o acerto
     * e se o robot não efetuou nenhuma jogada entretanto.
     *
     * @return {@code true} se o turno continuar a pertencer ao jogador.
     */
    public boolean eTurnoDoJogador() {
        turnIndicator.should(exist, Duration.ofSeconds(15));
        boolean semJogadaDoRobot = estadoMeuTabuleiroNoAcerto.isEmpty()
                || lerEstadoMeuTabuleiro().equals(estadoMeuTabuleiroNoAcerto);
        if (!semJogadaDoRobot) {
            return false;
        }

        try {
            turnIndicator.shouldHave(cssClass("attack"), Duration.ofSeconds(2));
            return true;
        } catch (UIAssertionError e) {
            return false;
        }
    }

    /**
     * Efetua imediatamente um segundo disparo consecutivo numa célula livre do adversário,
     * confirmando que o robot não jogou entre o primeiro e o segundo tiro.
     *
     * @param nextCellIndex índice preferencial da próxima célula a atacar.
     * @return {@code true} se o disparo extra for registado consecutivamente.
     */
    public boolean efetuarDisparoExtra(int nextCellIndex) {
        int totalCells = enemyCells.size();
        if (totalCells == 0) {
            return false;
        }

        // Confirma que o robot ainda não jogou antes do segundo disparo consecutivo
        if (!estadoMeuTabuleiroNoAcerto.isEmpty()
                && !lerEstadoMeuTabuleiro().equals(estadoMeuTabuleiroNoAcerto)) {
            return false;
        }

        int targetIndex = -1;
        for (int offset = 0; offset < totalCells; offset++) {
            int candidate = (Math.max(0, nextCellIndex) + offset) % totalCells;
            if (!celulaJaDisparada(candidate)) {
                targetIndex = candidate;
                break;
            }
        }
        if (targetIndex < 0) {
            return false;
        }

        return dispararEAguardarAlteracao(targetIndex);
    }

    private boolean dispararEAguardarAlteracao(int index) {
        String estadoAntes = lerEstadoCelulaAdversario(index);
        SelenideElement cell = enemyCells.get(index);
        cell.scrollIntoView("{block: 'center'}");
        cell.click();

        long limite = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < limite) {
            if (!lerEstadoCelulaAdversario(index).equals(estadoAntes)) {
                return true;
            }
            Selenide.sleep(100);
        }
        return false;
    }

    private boolean verificarSeManteveTurnoSemJogadaDoRobot(String meuTabuleiroAntes) {
        boolean temMeuTabuleiro = !meuTabuleiroAntes.isEmpty();
        long limite = System.currentTimeMillis() + 1500;

        while (System.currentTimeMillis() < limite) {
            if (temMeuTabuleiro && !lerEstadoMeuTabuleiro().equals(meuTabuleiroAntes)) {
                esperarTurnoDoJogador();
                return false;
            }

            if (!turnIndicatorTemAttack()) {
                esperarTurnoDoJogador();
                if (temMeuTabuleiro) {
                    return lerEstadoMeuTabuleiro().equals(meuTabuleiroAntes);
                }
                return false;
            }

            Selenide.sleep(100);
        }

        if (temMeuTabuleiro && !lerEstadoMeuTabuleiro().equals(meuTabuleiroAntes)) {
            esperarTurnoDoJogador();
            return false;
        }

        return turnIndicatorTemAttack();
    }

    private boolean celulaJaDisparada(int index) {
        if (index < 0 || index >= estadoInicialCelulasAdversario.size()) {
            return false;
        }
        return !lerEstadoCelulaAdversario(index).equals(estadoInicialCelulasAdversario.get(index));
    }

    private List<String> lerEstadoTodasCelulasAdversario() {
        List<String> estados = Selenide.executeJavaScript(
                "return Array.from(document.querySelectorAll(\".opponent td[class*='cell-']\"))"
                        + ".map(td => (td.className || '') + '|' + (td.innerHTML || ''));"
        );
        return estados != null ? estados : List.of();
    }

    private String lerEstadoCelulaAdversario(int index) {
        String estado = Selenide.executeJavaScript(
                "const cells = document.querySelectorAll(\".opponent td[class*='cell-']\");"
                        + "const td = cells[arguments[0]];"
                        + "return td ? ((td.className || '') + '|' + (td.innerHTML || '')) : '';",
                index
        );
        return estado != null ? estado : "";
    }

    private String lerEstadoMeuTabuleiro() {
        String estado = Selenide.executeJavaScript(
                "let cells = Array.from(document.querySelectorAll(\"td[class*='cell-']\"))"
                        + ".filter(el => !el.closest('.opponent'));"
                        + "if (cells.length === 0) {"
                        + "  cells = Array.from(document.querySelectorAll(\"[class*='cell-']\"))"
                        + "    .filter(el => !el.closest('.opponent'));"
                        + "}"
                        + "if (cells.length === 0) {"
                        + "  cells = Array.from(document.querySelectorAll('table td'))"
                        + "    .filter(el => !el.closest('.opponent'));"
                        + "}"
                        + "if (cells.length === 0) return '';"
                        + "return cells.map(el => (el.className || '') + '|' + (el.innerHTML || '')).join('||');"
        );
        return estado != null ? estado : "";
    }

    private boolean turnIndicatorTemAttack() {
        return turnIndicator.exists() && turnIndicator.has(cssClass("attack"));
    }

    private void esperarTurnoDoJogador() {
        turnIndicator.shouldHave(cssClass("attack"), Duration.ofSeconds(15));
    }
}