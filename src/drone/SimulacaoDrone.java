package drone;

/**
 * Classe principal — SimulacaoDrone
 *
 * Monta o ambiente, instancia o drone e executa o loop principal da simulação.
 *
 * Layout do mapa (10×12):
 *
 *    0  1  2  3  4  5  6  7  8  9  10 11
 * 0  .  .  .  .  .  .  .  .  .  .  .  .
 * 1  .  T  T  .  .  .  .  .  .  T  .  .
 * 2  .  T  .  .  .  .  .  .  .  T  .  .
 * 3  .  .  .  .  T  T  .  .  .  .  .  .
 * 4  .  .  .  .  T  .  .  .  .  .  .  .
 * 5  .  .  .  .  .  .  T  T  T  .  .  .
 * 6  R  .  .  .  .  .  T  .  .  .  .  P
 * 7  .  .  .  .  .  .  T  .  .  .  .  .
 * 8  .  .  .  .  .  .  .  .  .  .  .  .
 * 9  .  .  .  .  .  .  .  .  .  .  .  .
 *
 * R (estação): linha 6, coluna 0
 * P (pacote):  linha 6, coluna 11
 * T (árvores): posições variadas que bloqueiam o caminho direto
 */
public class SimulacaoDrone {

    public static void main(String[] args) throws InterruptedException {

        // ── Configuração do ambiente ──────────────────────────────────────────
        int linhas  = 10;
        int colunas = 12;

        int estacaoL = 6, estacaoC = 0;
        int pacoteL  = 6, pacoteC  = 11;

        // Árvores que formam obstáculos no mapa
        int[][] arvores = {
            {1, 1}, {1, 2}, {1, 9},
            {2, 1}, {2, 9},
            {3, 4}, {3, 5},
            {4, 4},
            {5, 6}, {5, 7}, {5, 8},
            {6, 6}, {6, 7},     // bloqueio parcial da linha 6
            {7, 6}
        };

        Ambiente ambiente = new Ambiente(linhas, colunas, estacaoL, estacaoC,
                                         pacoteL, pacoteC, arvores);

        // ── Instancia o drone na estação de recarga ───────────────────────────
        Drone drone = new Drone(ambiente, estacaoL, estacaoC);
        drone.adicionarMensagem("Bem-vindo! Drone em repouso na estação.");
        drone.adicionarMensagem("Pressione W para decolar.");

        Renderer renderer = new Renderer();
        InputHandler input = new InputHandler();

        // ── Loop principal da simulação ───────────────────────────────────────
        boolean executando = true;

        while (executando) {

            // Renderiza a interface
            renderer.renderizar(drone, ambiente);

            String estado = drone.getNomeEstado();

            // ── Estados automáticos: BateriaBaixa e Carregando ────────────────
            // Nesses estados, o drone opera automaticamente.
            // O loop executa ticks periódicos sem esperar entrada do usuário.
            if (estado.equals("BATERIA BAIXA") || estado.equals("CARREGANDO")) {

                // Verifica se o usuário quer encerrar (Q ou ESC)
                if (input.temEntradaDisponivel()) {
                    char tecla = input.lerSemBloquear();
                    if (tecla == 'q' || tecla == 27) {
                        executando = false;
                        continue;
                    }
                }

                // Executa um tick de atualização automática
                drone.atualizar();

                // Delay entre ticks para tornar o movimento visível
                Thread.sleep(400);

            } else {
                // ── Estados interativos: Repouso e Voando ────────────────────
                // Aguarda entrada do usuário
                char tecla = input.lerComando();

                // Descarta caracteres de nova linha residuais
                if (tecla == '\n' || tecla == '\r') continue;

                switch (tecla) {
                    case 'w' -> drone.comandoMoverCima();
                    case 's' -> drone.comandoMoverBaixo();
                    case 'a' -> drone.comandoMoverEsquerda();
                    case 'd' -> drone.comandoMoverDireita();
                    case 'p' -> drone.comandoPousar();
                    case ' ' -> drone.comandoColetar();
                    case 'q', (char)27 -> executando = false;  // Q ou ESC
                    default  -> drone.adicionarMensagem("Tecla inválida. Use W/A/S/D/P/Espaço/Q.");
                }
            }

            // ── Verifica condição de encerramento da simulação ────────────────
            if (drone.simulacaoConcluida()) {
                renderer.renderizarVitoria(drone, ambiente);
                executando = false;
            }
        }

        System.out.println("Simulação encerrada. Obrigado!");
    }
}

