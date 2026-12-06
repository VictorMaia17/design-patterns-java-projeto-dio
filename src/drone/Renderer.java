package drone;

/**
 * Classe Renderer
 *
 * Responsável exclusivamente pela renderização da interface em modo texto.
 * Separa a lógica de apresentação da lógica de negócio (Drone e estados).
 *
 * Renderiza:
 * - A grade do mapa com todos os elementos.
 * - O painel de status (bateria, estado, posição).
 * - As instruções de controle.
 * - As mensagens recentes de eventos.
 */
public class Renderer {

    // Símbolo do drone na grade
    private static final char DRONE_CHAR = 'D';

    /**
     * Limpa o terminal e renderiza toda a interface.
     * Usa sequências ANSI para limpeza de tela — funciona no Windows Terminal
     * e em terminais modernos.
     */
    public void renderizar(Drone drone, Ambiente ambiente) {
        // Limpa a tela usando sequência ANSI
        System.out.print("\033[H\033[2J");
        System.out.flush();

        imprimirTitulo();
        imprimirGrade(drone, ambiente);
        imprimirStatus(drone);
        imprimirInstrucoes(drone);
        imprimirMensagens(drone);
        imprimirSeparador();
    }

    private void imprimirTitulo() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     SIMULAÇÃO DE DRONE — State       ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println();
    }

    /**
     * Imprime a grade do mapa, sobrepondo o drone na sua posição atual.
     * A grade base vem do Ambiente; o drone é desenhado sobre ela.
     */
    private void imprimirGrade(Drone drone, Ambiente ambiente) {
        int linhas = ambiente.getLinhas();
        int colunas = ambiente.getColunas();

        // Borda superior
        System.out.print("  ");
        for (int j = 0; j < colunas; j++) System.out.print(" " + j);
        System.out.println();
        System.out.print("  +");
        for (int j = 0; j < colunas; j++) System.out.print("--");
        System.out.println("+");

        for (int i = 0; i < linhas; i++) {
            System.out.printf("%d |", i);
            for (int j = 0; j < colunas; j++) {
                char celula;
                if (drone.getLinha() == i && drone.getColuna() == j) {
                    // Drone sobrepõe qualquer outro símbolo
                    celula = DRONE_CHAR;
                } else {
                    celula = ambiente.getCelula(i, j);
                }
                System.out.print(" " + celula);
            }
            System.out.println(" |");
        }

        // Borda inferior
        System.out.print("  +");
        for (int j = 0; j < colunas; j++) System.out.print("--");
        System.out.println("+");
        System.out.println();
    }

    /** Imprime o painel de status do drone. */
    private void imprimirStatus(Drone drone) {
        System.out.println("┌─── STATUS ──────────────────────────┐");
        System.out.printf("│  Estado   : %-24s│%n", drone.getNomeEstado());
        System.out.printf("│  Bateria  : %-3d%% %-20s│%n",
            drone.getBateria(), gerarBarraBateria(drone.getBateria()));
        System.out.printf("│  Posição  : Linha %-2d, Coluna %-8d│%n",
            drone.getLinha(), drone.getColuna());
        System.out.printf("│  Pacote   : %-24s│%n",
            drone.isPacoteColetado() ? "COLETADO ✓" : "Não coletado");
        System.out.println("└─────────────────────────────────────┘");
        System.out.println();
    }

    /** Gera uma barra visual de bateria com caracteres ASCII. */
    private String gerarBarraBateria(int bateria) {
        int blocos = bateria / 10;  // 0 a 10 blocos
        StringBuilder barra = new StringBuilder("[");
        for (int i = 0; i < 10; i++) {
            barra.append(i < blocos ? "█" : "░");
        }
        barra.append("]");
        return barra.toString();
    }

    /** Imprime as instruções de controle conforme o estado atual. */
    private void imprimirInstrucoes(Drone drone) {
        System.out.println("┌─── CONTROLES ───────────────────────┐");
        String estado = drone.getNomeEstado();

        if (estado.equals("REPOUSO")) {
            System.out.println("│  ↑ (W)        : Decolar            │");
            System.out.println("│  ESPAÇO       : Coletar pacote     │");
            System.out.println("│  ESC (Q)      : Encerrar           │");
        } else if (estado.equals("VOANDO")) {
            System.out.println("│  W/A/S/D      : Mover              │");
            System.out.println("│  P            : Pousar             │");
            System.out.println("│  ESC (Q)      : Encerrar           │");
        } else if (estado.equals("CARREGANDO")) {
            System.out.println("│  Aguarde a recarga completar...    │");
            System.out.println("│  ESC (Q)      : Encerrar           │");
        } else if (estado.equals("BATERIA BAIXA")) {
            System.out.println("│  Retorno automático em andamento...│");
            System.out.println("│  Aguarde o drone retornar...       │");
        }

        System.out.println("└─────────────────────────────────────┘");
        System.out.println();
    }

    /** Imprime as mensagens de eventos recentes. */
    private void imprimirMensagens(Drone drone) {
        var msgs = drone.getMensagens();
        if (!msgs.isEmpty()) {
            System.out.println("┌─── EVENTOS ─────────────────────────┐");
            for (String msg : msgs) {
                // Trunca mensagens longas para caber na caixa
                String truncada = msg.length() > 36 ? msg.substring(0, 33) + "..." : msg;
                System.out.printf("│  %-36s│%n", truncada);
            }
            System.out.println("└─────────────────────────────────────┘");
        }
    }

    private void imprimirSeparador() {
        System.out.println();
        System.out.print("Comando: ");
        System.out.flush();
    }

    /** Exibe a tela de vitória quando a simulação é concluída. */
    public void renderizarVitoria(Drone drone, Ambiente ambiente) {
        renderizar(drone, ambiente);
        System.out.println();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║         SIMULAÇÃO CONCLUÍDA!         ║");
        System.out.println("║  Pacote entregue e drone na estação. ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println();
    }
}

