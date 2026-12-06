package drone;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Estado concreto: BATERIA_BAIXA
 *
 * O drone entrou em modo de emergência por bateria crítica. Neste estado:
 * - Todos os comandos do jogador são ignorados.
 * - O BFS calcula a menor rota até a estação de recarga, desviando de árvores.
 * - A rota é percorrida automaticamente a cada tick (atualizar()).
 * - Ao chegar à estação, transita para CARREGANDO.
 * - Se não houver rota disponível, o drone aguarda (caso sem saída).
 *
 * O BFS é calculado uma única vez ao entrar no estado, e os passos
 * são consumidos sequencialmente nos ticks seguintes.
 */
public class EstadoBateriaBaixa implements DroneState {

    // Rota calculada pelo BFS: lista de posições [linha, coluna] até a estação
    private List<int[]> rota;
    // Índice do próximo passo a executar na rota
    private int indicePasso;
    // Flag para saber se a rota já foi calculada
    private boolean rotaCalculada;

    public EstadoBateriaBaixa() {
        this.rota = new LinkedList<>();
        this.indicePasso = 0;
        this.rotaCalculada = false;
    }

    // ── Comandos do jogador são todos ignorados neste estado ──────────────────

    @Override
    public void moverCima(Drone drone) {
        drone.adicionarMensagem("Bateria crítica! Retorno automático em andamento...");
    }

    @Override
    public void moverBaixo(Drone drone) {
        drone.adicionarMensagem("Bateria crítica! Retorno automático em andamento...");
    }

    @Override
    public void moverEsquerda(Drone drone) {
        drone.adicionarMensagem("Bateria crítica! Retorno automático em andamento...");
    }

    @Override
    public void moverDireita(Drone drone) {
        drone.adicionarMensagem("Bateria crítica! Retorno automático em andamento...");
    }

    @Override
    public void pousar(Drone drone) {
        drone.adicionarMensagem("Bateria crítica! Retorno automático em andamento...");
    }

    @Override
    public void coletar(Drone drone) {
        drone.adicionarMensagem("Bateria crítica! Retorno automático em andamento...");
    }

    /**
     * Atualização automática: executa um passo da rota BFS a cada tick.
     *
     * Na primeira chamada, calcula a rota via BFS.
     * Nas chamadas seguintes, move o drone um passo por vez até chegar à estação.
     */
    @Override
    public void atualizar(Drone drone) {
        // Calcula a rota na primeira chamada
        if (!rotaCalculada) {
            calcularRota(drone);
            rotaCalculada = true;
        }

        // Sem rota disponível: drone está preso
        if (rota.isEmpty()) {
            drone.adicionarMensagem("ERRO: Sem rota para a estação! Drone imobilizado.");
            return;
        }

        // Percorreu toda a rota: chegou à estação
        if (indicePasso >= rota.size()) {
            drone.adicionarMensagem("Chegou à estação! Iniciando recarga...");
            drone.setEstado(new EstadoCarregando());
            return;
        }

        // Executa o próximo passo
        int[] proximaPosicao = rota.get(indicePasso);
        drone.setPosicao(proximaPosicao[0], proximaPosicao[1]);
        drone.consumirBateria(1);
        indicePasso++;

        // Verifica chegada à estação após o passo
        if (drone.getAmbiente().ehEstacao(drone.getLinha(), drone.getColuna())) {
            drone.adicionarMensagem("Chegou à estação de recarga! Iniciando recarga...");
            drone.setEstado(new EstadoCarregando());
        }
    }

    /**
     * Algoritmo BFS (Breadth-First Search) para encontrar a menor rota
     * entre a posição atual do drone e a estação de recarga.
     *
     * Complexidade: O(linhas × colunas)
     * Árvores são tratadas como obstáculos intransponíveis.
     *
     * O BFS garante que a primeira rota encontrada seja a mais curta,
     * pois explora posições em ordem crescente de distância.
     */
    private void calcularRota(Drone drone) {
        Ambiente ambiente = drone.getAmbiente();
        int linhas = ambiente.getLinhas();
        int colunas = ambiente.getColunas();

        int origemL = drone.getLinha();
        int origemC = drone.getColuna();
        int destinoL = ambiente.getEstacaoLinha();
        int destinoC = ambiente.getEstacaoColuna();

        // Caso especial: já está na estação
        if (origemL == destinoL && origemC == destinoC) {
            drone.setEstado(new EstadoCarregando());
            return;
        }

        // Matriz de visitados e de predecessores para reconstrução do caminho
        boolean[][] visitado = new boolean[linhas][colunas];
        int[][][] predecessor = new int[linhas][colunas][2];

        // Inicializa predecessores com -1 (sem predecessor)
        for (int i = 0; i < linhas; i++)
            for (int j = 0; j < colunas; j++)
                predecessor[i][j][0] = predecessor[i][j][1] = -1;

        // Direções de movimentação: cima, baixo, esquerda, direita
        int[][] direcoes = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        Queue<int[]> fila = new LinkedList<>();
        fila.add(new int[]{origemL, origemC});
        visitado[origemL][origemC] = true;

        boolean encontrou = false;

        // Loop BFS principal
        while (!fila.isEmpty() && !encontrou) {
            int[] atual = fila.poll();
            int l = atual[0];
            int c = atual[1];

            for (int[] dir : direcoes) {
                int nl = l + dir[0];
                int nc = c + dir[1];

                if (!ambiente.posicaoValida(nl, nc)) continue;
                if (visitado[nl][nc]) continue;
                if (ambiente.temArvore(nl, nc)) continue;  // obstáculo

                visitado[nl][nc] = true;
                predecessor[nl][nc][0] = l;
                predecessor[nl][nc][1] = c;
                fila.add(new int[]{nl, nc});

                if (nl == destinoL && nc == destinoC) {
                    encontrou = true;
                    break;
                }
            }
        }

        if (!encontrou) {
            // Nenhum caminho disponível
            rota = new LinkedList<>();
            drone.adicionarMensagem("Sem rota para a estação! Drone bloqueado por obstáculos.");
            return;
        }

        // Reconstrói o caminho a partir dos predecessores (do destino à origem)
        LinkedList<int[]> caminho = new LinkedList<>();
        int l = destinoL;
        int c = destinoC;

        while (!(l == origemL && c == origemC)) {
            caminho.addFirst(new int[]{l, c});
            int prevL = predecessor[l][c][0];
            int prevC = predecessor[l][c][1];
            l = prevL;
            c = prevC;
        }

        rota = caminho;
        drone.adicionarMensagem("Rota calculada (" + rota.size() + " passos). Retornando...");
    }

    @Override
    public String getNome() {
        return "BATERIA BAIXA";
    }
}

