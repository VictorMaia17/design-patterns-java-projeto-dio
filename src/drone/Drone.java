package drone;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe Drone — Contexto do padrão State.
 *
 * Mantém a referência ao estado atual (DroneState) e delega a ele
 * o tratamento de todos os comandos recebidos.
 *
 * Esta classe NÃO contém lógica condicional sobre o estado (sem if/switch
 * verificando o estado atual). Todo o comportamento é delegado ao estado.
 *
 * Também controla:
 * - Posição do drone no mapa.
 * - Nível de bateria.
 * - Flag de coleta do pacote.
 * - Fila de mensagens para exibição na interface.
 */
public class Drone {

    // ── Constantes de bateria ─────────────────────────────────────────────────
    public static final int BATERIA_MAXIMA = 100;
    public static final int NIVEL_CRITICO  = 20;

    // ── Estado atual (padrão State) ───────────────────────────────────────────
    private DroneState estadoAtual;

    // ── Dados de posição e status ─────────────────────────────────────────────
    private int linha;
    private int coluna;
    private int bateria;
    private boolean pacoteColetado;

    // ── Referência ao ambiente ────────────────────────────────────────────────
    private final Ambiente ambiente;

    // ── Fila de mensagens para a interface ───────────────────────────────────
    private final List<String> mensagens;

    public Drone(Ambiente ambiente, int linhaInicial, int colunaInicial) {
        this.ambiente = ambiente;
        this.linha = linhaInicial;
        this.coluna = colunaInicial;
        this.bateria = BATERIA_MAXIMA;
        this.pacoteColetado = false;
        this.mensagens = new ArrayList<>();

        // O drone começa em repouso na estação de recarga
        this.estadoAtual = new EstadoRepouso();
    }

    // ── Delegação de comandos ao estado atual (núcleo do padrão State) ────────

    /** O estado atual decide o que acontece ao pressionar ↑ */
    public void comandoMoverCima()     { estadoAtual.moverCima(this); }

    /** O estado atual decide o que acontece ao pressionar ↓ */
    public void comandoMoverBaixo()    { estadoAtual.moverBaixo(this); }

    /** O estado atual decide o que acontece ao pressionar ← */
    public void comandoMoverEsquerda() { estadoAtual.moverEsquerda(this); }

    /** O estado atual decide o que acontece ao pressionar → */
    public void comandoMoverDireita()  { estadoAtual.moverDireita(this); }

    /** O estado atual decide o que acontece ao pressionar 'P' */
    public void comandoPousar()        { estadoAtual.pousar(this); }

    /** O estado atual decide o que acontece ao pressionar ESPAÇO */
    public void comandoColetar()       { estadoAtual.coletar(this); }

    /** Tick de simulação: o estado atual executa sua lógica automática */
    public void atualizar()            { estadoAtual.atualizar(this); }

    public void setEstado(DroneState novoEstado) {
        this.estadoAtual = novoEstado;
    }

    // ── Operações de bateria ──────────────────────────────────────────────────

    public void consumirBateria(int quantidade) {
        bateria = Math.max(0, bateria - quantidade);
    }

    public void recarregarBateria(int quantidade) {
        bateria = Math.min(BATERIA_MAXIMA, bateria + quantidade);
    }

    // ── Mensagens para a interface ────────────────────────────────────────────

    public void adicionarMensagem(String msg) {
        mensagens.add(msg);
        // Mantém no máximo 5 mensagens recentes para não poluir a tela
        if (mensagens.size() > 5) {
            mensagens.remove(0);
        }
    }

    public List<String> getMensagens() {
        return mensagens;
    }

    // ── Getters e setters ─────────────────────────────────────────────────────

    public int getLinha()    { return linha; }
    public int getColuna()   { return coluna; }
    public int getBateria()  { return bateria; }
    public boolean isPacoteColetado() { return pacoteColetado; }
    public Ambiente getAmbiente()     { return ambiente; }
    public String getNomeEstado()     { return estadoAtual.getNome(); }

    public void setPosicao(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    public void setPackageColetado(boolean coletado) {
        this.pacoteColetado = coletado;
    }

    /**
     * Verifica se a simulação foi concluída.
     * Condição: pacote coletado E drone na estação E em repouso (bateria carregada).
     */
    public boolean simulacaoConcluida() {
        return pacoteColetado
            && ambiente.ehEstacao(linha, coluna)
            && estadoAtual.getNome().equals("REPOUSO");
    }
}

