package drone;


public class Ambiente {

    public static final char LIVRE   = '.';
    public static final char ARVORE  = 'T';
    public static final char ESTACAO = 'R';
    public static final char PACOTE  = 'P';

    private final char[][] grade;
    private final int linhas;
    private final int colunas;

    private final int estacaoLinha;
    private final int estacaoColuna;

    private int pacoteLinha;
    private int pacoteColuna;
    private boolean pacoteDisponivel;

    public Ambiente(int linhas, int colunas, int estacaoLinha, int estacaoColuna,
                    int pacoteLinha, int pacoteColuna, int[][] posicoeArvores) {

        this.linhas = linhas;
        this.colunas = colunas;
        this.estacaoLinha = estacaoLinha;
        this.estacaoColuna = estacaoColuna;
        this.pacoteLinha = pacoteLinha;
        this.pacoteColuna = pacoteColuna;
        this.pacoteDisponivel = true;

        // Inicializa a grade com espaços livres
        grade = new char[linhas][colunas];
        for (int i = 0; i < linhas; i++)
            for (int j = 0; j < colunas; j++)
                grade[i][j] = LIVRE;

        // Posiciona a estação e o pacote
        grade[estacaoLinha][estacaoColuna] = ESTACAO;
        grade[pacoteLinha][pacoteColuna] = PACOTE;

        // Posiciona as árvores
        for (int[] pos : posicoeArvores) {
            grade[pos[0]][pos[1]] = ARVORE;
        }
    }

    // ── Consultas sobre o mapa ────────────────────────────────────────────────

    public boolean posicaoValida(int linha, int coluna) {
        return linha >= 0 && linha < linhas && coluna >= 0 && coluna < colunas;
    }

    public boolean temArvore(int linha, int coluna) {
        return grade[linha][coluna] == ARVORE;
    }

    public boolean ehEstacao(int linha, int coluna) {
        return linha == estacaoLinha && coluna == estacaoColuna;
    }

    public boolean temPacote(int linha, int coluna) {
        return pacoteDisponivel && linha == pacoteLinha && coluna == pacoteColuna;
    }

    /** Remove o pacote do mapa após a coleta. */
    public void coletarPacote() {
        pacoteDisponivel = false;
        grade[pacoteLinha][pacoteColuna] = LIVRE;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public int getLinhas()         { return linhas; }
    public int getColunas()        { return colunas; }
    public int getEstacaoLinha()   { return estacaoLinha; }
    public int getEstacaoColuna()  { return estacaoColuna; }
    public boolean isPacoteDisponivel() { return pacoteDisponivel; }

    public char getCelula(int linha, int coluna) {
        return grade[linha][coluna];
    }
}

