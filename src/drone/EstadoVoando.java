package drone;

/**
 * Estado concreto: VOANDO
 *
 * O drone está em voo. Neste estado:
 * - Pode se mover nas quatro direções (desde que não haja árvore ou limite).
 * - Cada movimento consome 1% de bateria.
 * - Se a bateria atingir o nível crítico (≤20%), transita para BATERIA_BAIXA.
 * - O comando pousar() verifica se está na estação → CARREGANDO; caso contrário → REPOUSO.
 * - Coletar não é permitido em voo (precisa pousar antes).
 */
public class EstadoVoando implements DroneState {

    @Override
    public void moverCima(Drone drone) {
        tentarMover(drone, -1, 0);
    }

    @Override
    public void moverBaixo(Drone drone) {
        tentarMover(drone, 1, 0);
    }

    @Override
    public void moverEsquerda(Drone drone) {
        tentarMover(drone, 0, -1);
    }

    @Override
    public void moverDireita(Drone drone) {
        tentarMover(drone, 0, 1);
    }

    /**
     * Tenta mover o drone para a nova posição (linha+dl, coluna+dc).
     * Bloqueia se houver árvore ou limite do mapa.
     * Consome bateria e verifica nível crítico após cada movimento bem-sucedido.
     */
    private void tentarMover(Drone drone, int dl, int dc) {
        int novaLinha = drone.getLinha() + dl;
        int novaColuna = drone.getColuna() + dc;

        Ambiente ambiente = drone.getAmbiente();

        if (!ambiente.posicaoValida(novaLinha, novaColuna)) {
            drone.adicionarMensagem("Limite do mapa atingido.");
            return;
        }

        if (ambiente.temArvore(novaLinha, novaColuna)) {
            drone.adicionarMensagem("Obstáculo! Há uma árvore nessa direção.");
            return;
        }

        // Move o drone
        drone.setPosicao(novaLinha, novaColuna);
        drone.consumirBateria(1);

        // Verifica nível crítico de bateria → transição para BateriaBaixa
        if (drone.getBateria() <= Drone.NIVEL_CRITICO) {
            drone.adicionarMensagem("ALERTA: Bateria crítica! Iniciando retorno automático...");
            drone.setEstado(new EstadoBateriaBaixa());
        }
    }

    @Override
    public void pousar(Drone drone) {
        Ambiente ambiente = drone.getAmbiente();

        if (ambiente.ehEstacao(drone.getLinha(), drone.getColuna())) {
            // Pousa na estação → inicia recarga
            drone.adicionarMensagem("Pousando na estação de recarga. Iniciando recarga...");
            drone.setEstado(new EstadoCarregando());
        } else {
            // Pousa fora da estação → repouso simples
            drone.adicionarMensagem("Drone pousou.");
            drone.setEstado(new EstadoRepouso());
        }
    }

    @Override
    public void coletar(Drone drone) {
        drone.adicionarMensagem("Precisa pousar para coletar o pacote. Pressione 'P' para pousar.");
    }

    @Override
    public void atualizar(Drone drone) {
        // O estado Voando não possui comportamento automático de atualização.
        // A bateria só é consumida ao se mover.
    }

    @Override
    public String getNome() {
        return "VOANDO";
    }
}

