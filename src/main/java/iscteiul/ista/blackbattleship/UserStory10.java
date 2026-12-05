package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Page Object para a User Story 10:
 * Valida que, após atingir um navio adversário, o jogador mantém o turno e consegue
 * efetuar um segundo disparo consecutivo sem o robot jogar entretanto.
 */
public class UserStory10 {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By enemyBoard = By.cssSelector(".opponent");

    private List<String> estadoInicialCelulasAdversario = List.of();
    private String estadoMeuTabuleiroNoAcerto = "";

    public UserStory10(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(35), Duration.ofMillis(300));
    }

    /**
     * Abre o jogo e inicia uma partida contra o robot.
     */
    public void iniciarPartida() throws InterruptedException {
        GameSetupHelper.iniciarPartidaContraRobot(driver, wait);
        wait.until(d -> contarCelulasAdversario() > 0);
        centrarTabuleiroAdversario();
        esperarTurnoDoJogador();
        estadoInicialCelulasAdversario = lerEstadoTodasCelulasAdversario();
        estadoMeuTabuleiroNoAcerto = "";
    }

    /**
     * Dispara nas células do tabuleiro adversário (priorizando centro em xadrez)
     * e pára imediatamente ao obter o primeiro acerto num navio.
     *
     * @return índice da célula onde ocorreu o acerto, ou {@code -1} se não encontrar.
     */
    public int dispararAteAcertarNavio() throws InterruptedException {
        int totalCells = contarCelulasAdversario();
        if (totalCells == 0) {
            return -1;
        }
        if (estadoInicialCelulasAdversario.size() != totalCells) {
            estadoInicialCelulasAdversario = lerEstadoTodasCelulasAdversario();
        }

        List<Integer> ordemDisparos = gerarOrdemDisparos(totalCells);

        for (int index : ordemDisparos) {
            if (celulaJaDisparada(index)) {
                continue;
            }

            esperarTurnoDoJogador();

            if (celulaJaDisparada(index)) {
                continue;
            }

            String meuTabuleiroAntes = lerAssinaturaMeuTabuleiro();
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

            if (confirmarSeFoiAcerto(index, meuTabuleiroAntes)) {
                estadoMeuTabuleiroNoAcerto = meuTabuleiroAntes;
                return index;
            }
        }

        return -1;
    }

    /**
     * Verifica se o indicador de turno mantém a vez do jogador imediatamente após um acerto
     * e se o robot não efetuou nenhuma jogada entretanto.
     */
    public boolean eTurnoDoJogador() {
        if (!robotNaoJogouDesdeAcerto()) {
            return false;
        }

        try {
            new WebDriverWait(driver, Duration.ofSeconds(3), Duration.ofMillis(200))
                    .until(d -> turnIndicatorTemAttack());
            return robotNaoJogouDesdeAcerto();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Efetua imediatamente um segundo disparo consecutivo numa célula livre do adversário,
     * confirmando que o robot não jogou entre o primeiro e o segundo tiro.
     */
    public boolean efetuarDisparoExtra(int nextCellIndex) throws InterruptedException {
        int totalCells = contarCelulasAdversario();
        if (totalCells == 0) {
            return false;
        }

        Thread.sleep(250);

        if (!robotNaoJogouDesdeAcerto() || !eTurnoDoJogador()) {
            return false;
        }

        int tentativas = 0;
        for (int offset = 0; offset < totalCells && tentativas < 10; offset++) {
            int candidate = (Math.max(0, nextCellIndex) + offset) % totalCells;
            if (celulaJaDisparada(candidate)) {
                continue;
            }

            if (!robotNaoJogouDesdeAcerto() || !turnIndicatorTemAttack()) {
                return false;
            }

            tentativas++;
            if (dispararEAguardarAlteracao(candidate)) {
                return true;
            }
        }

        return false;
    }

    private boolean dispararEAguardarAlteracao(int index) throws InterruptedException {
        String estadoAntes = lerEstadoCelulaAdversario(index);
        WebElement cell = obterCelulaAdversario(index);
        if (cell == null) {
            return false;
        }

        try {
            cell.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            ((JavascriptExecutor) driver).executeScript(
                    "const td = document.querySelectorAll(\".opponent td[class*='cell-']\")[arguments[0]];"
                            + "if (td) td.click();",
                    index
            );
        }

        long limite = System.currentTimeMillis() + 4000;
        while (System.currentTimeMillis() < limite) {
            if (!lerEstadoCelulaAdversario(index).equals(estadoAntes)) {
                return true;
            }
            Thread.sleep(150);
        }
        return false;
    }

    private boolean confirmarSeFoiAcerto(int index, String meuTabuleiroAntes) throws InterruptedException {
        boolean temMeuTabuleiro = !meuTabuleiroAntes.isEmpty();
        long inicio = System.currentTimeMillis();
        long limite = inicio + 2500;

        while (System.currentTimeMillis() < limite) {
            SnapshotEstado snap = lerSnapshotEstado(index);

            if ("HIT".equals(snap.tipoCelula)
                    || ("TARGET_HOVER".equals(snap.tipoCelula)
                    && System.currentTimeMillis() - inicio >= 350
                    && snap.turnoJogador)) {
                aguardarAttackAposAcerto();
                return !temMeuTabuleiro || lerAssinaturaMeuTabuleiro().equals(meuTabuleiroAntes);
            }

            if ("MISS".equals(snap.tipoCelula)) {
                aguardarTurnoDoRobotTerminar(meuTabuleiroAntes);
                return false;
            }

            if (temMeuTabuleiro && !snap.assinaturaMeuTabuleiro.equals(meuTabuleiroAntes)) {
                esperarTurnoDoJogador();
                return false;
            }

            // Se o indicador 'attack' piscou durante o processamento do tiro, espera estabilizar
            // e decide pelo comportamento real: se voltou para o jogador sem o robot disparar
            // no nosso tabuleiro e sem marca de água, foi acerto.
            if (!snap.turnoJogador) {
                esperarTurnoDoJogador();
                Thread.sleep(300);
                SnapshotEstado depois = lerSnapshotEstado(index);
                if ("MISS".equals(depois.tipoCelula)) {
                    return false;
                }
                if (temMeuTabuleiro && !depois.assinaturaMeuTabuleiro.equals(meuTabuleiroAntes)) {
                    return false;
                }
                return depois.turnoJogador;
            }

            Thread.sleep(150);
        }

        SnapshotEstado finalSnap = lerSnapshotEstado(index);
        if ("MISS".equals(finalSnap.tipoCelula)) {
            aguardarTurnoDoRobotTerminar(meuTabuleiroAntes);
            return false;
        }
        if (temMeuTabuleiro && !finalSnap.assinaturaMeuTabuleiro.equals(meuTabuleiroAntes)) {
            esperarTurnoDoJogador();
            return false;
        }

        return finalSnap.turnoJogador;
    }

    private void aguardarAttackAposAcerto() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3), Duration.ofMillis(200))
                    .until(d -> turnIndicatorTemAttack());
        } catch (TimeoutException ignored) {
            // Validado em eTurnoDoJogador()
        }
    }

    private void aguardarTurnoDoRobotTerminar(String meuTabuleiroAntes) {
        if (!meuTabuleiroAntes.isEmpty()
                && !lerAssinaturaMeuTabuleiro().equals(meuTabuleiroAntes)
                && turnIndicatorTemAttack()) {
            return;
        }

        try {
            new WebDriverWait(driver, Duration.ofSeconds(3), Duration.ofMillis(200))
                    .until(d -> !turnIndicatorTemAttack()
                            || (!meuTabuleiroAntes.isEmpty()
                            && !lerAssinaturaMeuTabuleiro().equals(meuTabuleiroAntes)));
        } catch (TimeoutException ignored) {
            // O robot pode ter respondido antes da verificação
        }

        esperarTurnoDoJogador();
    }

    private boolean robotNaoJogouDesdeAcerto() {
        return estadoMeuTabuleiroNoAcerto.isEmpty()
                || lerAssinaturaMeuTabuleiro().equals(estadoMeuTabuleiroNoAcerto);
    }

    private boolean celulaJaDisparada(int index) {
        if (index < 0 || index >= estadoInicialCelulasAdversario.size()) {
            return false;
        }
        String estadoAtual = lerEstadoCelulaAdversario(index);
        if (!estadoAtual.equals(estadoInicialCelulasAdversario.get(index))) {
            return true;
        }
        return !"NONE".equals(lerSnapshotEstado(index).tipoCelula);
    }

    private void centrarTabuleiroAdversario() {
        try {
            List<WebElement> boards = driver.findElements(enemyBoard);
            if (!boards.isEmpty()) {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block: 'center'});", boards.get(0)
                );
            }
        } catch (Exception ignored) {
        }
    }

    private int contarCelulasAdversario() {
        Object count = ((JavascriptExecutor) driver).executeScript(
                "return document.querySelectorAll(\".opponent td[class*='cell-']\").length;"
        );
        return count instanceof Number n ? n.intValue() : 0;
    }

    private WebElement obterCelulaAdversario(int index) {
        Object el = ((JavascriptExecutor) driver).executeScript(
                "return document.querySelectorAll(\".opponent td[class*='cell-']\")[arguments[0]] || null;",
                index
        );
        return el instanceof WebElement webElement ? webElement : null;
    }

    private List<Integer> gerarOrdemDisparos(int totalCells) {
        List<Integer> ordem = new ArrayList<>(totalCells);
        for (int i = 0; i < totalCells; i++) {
            ordem.add(i);
        }
        if (totalCells != 100) {
            return ordem;
        }

        ordem.sort(Comparator
                .comparingInt((Integer idx) -> ((idx / 10) + (idx % 10)) % 2)
                .thenComparingDouble(idx -> {
                    double dr = (idx / 10) - 4.5;
                    double dc = (idx % 10) - 4.5;
                    return dr * dr + dc * dc;
                }));
        return ordem;
    }

    private SnapshotEstado lerSnapshotEstado(int index) {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "const cells = document.querySelectorAll(\".opponent td[class*='cell-']\");"
                        + "const td = cells[arguments[0]];"
                        + "let tipo = 'NONE';"
                        + "if (td) {"
                        + "  const elements = [td, ...td.querySelectorAll('*')];"
                        + "  let hasHit = false, hasMiss = false, hasTarget = false, hasHover = false;"
                        + "  for (const el of elements) {"
                        + "    const raw = typeof el.className === 'string' ? el.className : (el.getAttribute('class') || '');"
                        + "    const tokens = raw.trim().split(/\\s+/).filter(Boolean);"
                        + "    for (const token of tokens) {"
                        + "      const lower = token.toLowerCase();"
                        + "      if (lower === 'no-hit' || lower.includes('no-hit') || lower.includes('nohit') || lower.includes('miss')) {"
                        + "        hasMiss = true;"
                        + "      } else if (lower === 'target') {"
                        + "        hasTarget = true;"
                        + "      } else if (lower === 'hover') {"
                        + "        hasHover = true;"
                        + "      } else if ("
                        + "        /^hit([A-Z]|[-_\\d]|$)/.test(token)"
                        + "        || /(^|[-_])hit($|[-_\\d])/i.test(token)"
                        + "        || /[a-z]Hit($|[A-Z-_\\d])/.test(token)"
                        + "        || /(^|[-_])(sunk|sink|destroyed|damaged|fire|flame|explosion|boom|cross|times|xmark|ship)($|[-_\\d])/i.test(token)"
                        + "      ) {"
                        + "        hasHit = true;"
                        + "      }"
                        + "    }"
                        + "  }"
                        + "  if (hasHit) tipo = 'HIT';"
                        + "  else if (hasMiss) tipo = 'MISS';"
                        + "  else if (hasTarget) tipo = hasHover ? 'TARGET_HOVER' : 'HIT';"
                        + "}"
                        + "let myCells = Array.from(document.querySelectorAll(\"table td[class*='cell-']\")).filter(el => !el.closest('.opponent'));"
                        + "if (myCells.length === 0) {"
                        + "  myCells = Array.from(document.querySelectorAll(\"td[class*='cell-']\")).filter(el => !el.closest('.opponent'));"
                        + "}"
                        + "let sig = '';"
                        + "if (myCells.length > 0) {"
                        + "  let hash = 2166136261;"
                        + "  for (let i = 0; i < myCells.length; i++) {"
                        + "    const c = myCells[i];"
                        + "    let s = (c.className || '') + '|' + c.childElementCount + '|';"
                        + "    const kids = c.querySelectorAll('*');"
                        + "    for (let j = 0; j < kids.length; j++) {"
                        + "      const k = kids[j];"
                        + "      s += k.tagName + ':' + (typeof k.className === 'string' ? k.className : (k.getAttribute('class') || '')) + ';';"
                        + "    }"
                        + "    for (let p = 0; p < s.length; p++) {"
                        + "      hash ^= s.charCodeAt(p);"
                        + "      hash = Math.imul(hash, 16777619);"
                        + "    }"
                        + "  }"
                        + "  sig = myCells.length + ':' + (hash >>> 0);"
                        + "}"
                        + "const header = document.querySelector('.opponent .header');"
                        + "const isAttack = !!(header && header.classList && header.classList.contains('attack'));"
                        + "return [tipo, sig, isAttack];",
                index
        );

        if (res instanceof List<?> lista && lista.size() == 3) {
            String tipo = lista.get(0) != null ? lista.get(0).toString() : "NONE";
            String sig = lista.get(1) != null ? lista.get(1).toString() : "";
            boolean attack = Boolean.TRUE.equals(lista.get(2));
            return new SnapshotEstado(tipo, sig, attack);
        }
        return new SnapshotEstado("NONE", "", false);
    }

    private List<String> lerEstadoTodasCelulasAdversario() {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return Array.from(document.querySelectorAll(\".opponent td[class*='cell-']\")).map(td => {"
                        + "  const kids = Array.from(td.querySelectorAll('*')).map(k => "
                        + "    k.tagName + ':' + (typeof k.className === 'string' ? k.className : (k.getAttribute('class') || ''))"
                        + "  ).join(';');"
                        + "  return (td.className || '') + '|' + kids;"
                        + "});"
        );
        List<String> estados = new ArrayList<>();
        if (result instanceof List<?> lista) {
            for (Object item : lista) {
                estados.add(item != null ? item.toString() : "");
            }
        }
        return estados;
    }

    private String lerEstadoCelulaAdversario(int index) {
        Object estado = ((JavascriptExecutor) driver).executeScript(
                "const td = document.querySelectorAll(\".opponent td[class*='cell-']\")[arguments[0]];"
                        + "if (!td) return '';"
                        + "const kids = Array.from(td.querySelectorAll('*')).map(k => "
                        + "  k.tagName + ':' + (typeof k.className === 'string' ? k.className : (k.getAttribute('class') || ''))"
                        + ").join(';');"
                        + "return (td.className || '') + '|' + kids;",
                index
        );
        return estado != null ? estado.toString() : "";
    }

    private String lerAssinaturaMeuTabuleiro() {
        Object estado = ((JavascriptExecutor) driver).executeScript(
                "let myCells = Array.from(document.querySelectorAll(\"table td[class*='cell-']\")).filter(el => !el.closest('.opponent'));"
                        + "if (myCells.length === 0) {"
                        + "  myCells = Array.from(document.querySelectorAll(\"td[class*='cell-']\")).filter(el => !el.closest('.opponent'));"
                        + "}"
                        + "if (myCells.length === 0) return '';"
                        + "let hash = 2166136261;"
                        + "for (let i = 0; i < myCells.length; i++) {"
                        + "  const c = myCells[i];"
                        + "  let s = (c.className || '') + '|' + c.childElementCount + '|';"
                        + "  const kids = c.querySelectorAll('*');"
                        + "  for (let j = 0; j < kids.length; j++) {"
                        + "    const k = kids[j];"
                        + "    s += k.tagName + ':' + (typeof k.className === 'string' ? k.className : (k.getAttribute('class') || '')) + ';';"
                        + "  }"
                        + "  for (let p = 0; p < s.length; p++) {"
                        + "    hash ^= s.charCodeAt(p);"
                        + "    hash = Math.imul(hash, 16777619);"
                        + "  }"
                        + "}"
                        + "return myCells.length + ':' + (hash >>> 0);"
        );
        return estado != null ? estado.toString() : "";
    }

    private boolean turnIndicatorTemAttack() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "const h = document.querySelector('.opponent .header');"
                        + "return !!(h && h.classList && h.classList.contains('attack'));"
        );
        return Boolean.TRUE.equals(res);
    }

    private void esperarTurnoDoJogador() {
        wait.until(d -> turnIndicatorTemAttack());
    }

    private record SnapshotEstado(String tipoCelula, String assinaturaMeuTabuleiro, boolean turnoJogador) {
    }
}
