package drone;

/**
 * Estado concreto: CARREGANDO
 *
 * O drone está pousado na estação de recarga. Neste estado:
 * - A bateria é recuperada progressivamente a cada tick (atualizar()).
 * - Nenhum comando de movimentação é aceito durante a recarga.
 * - Quando a bateria atinge 100%, transita automaticamente para REPOUSO.
 *
 * A recarga progressiva (simulada por ticks no loop principal) permite
 * que o usuário visualize o processo de recarga na interface.
 */
public class EstadoCarregando implements DroneState {

    // Quantidade de bateria recuperada por tick de simulação
    private static final int RECARGA_POR_TICK = 5;

    @Override
    public void moverCima(Drone drone) {
        drone.adicionarMensagem("Carregando bateria... Aguarde.");
    }

    @Override
    public void moverBaixo(Drone drone) {
        drone.adicionarMensagem("Carregando bateria... Aguarde.");
    }

    @Override
    public void moverEsquerda(Drone drone) {
        drone.adicionarMensagem("Carregando bateria... Aguarde.");
    }

    @Override
    public void moverDireita(Drone drone) {
        drone.adicionarMensagem("Carregando bateria... Aguarde.");
    }

    @Override
    public void pousar(Drone drone) {
        drone.adicionarMensagem("Carregando bateria... Aguarde.");
    }

    @Override
    public void coletar(Drone drone) {
        drone.adicionarMensagem("Carregando bateria... Aguarde.");
    }

    /**
     * Tick de recarga: recupera bateria progressivamente.
     * Quando bateria atinge 100% → transição automática para REPOUSO.
     */
    @Override
    public void atualizar(Drone drone) {
        drone.recarregarBateria(RECARGA_POR_TICK);

        if (drone.getBateria() >= 100) {
            drone.adicionarMensagem("Bateria totalmente carregada! Drone em repouso.");
            drone.setEstado(new EstadoRepouso());
        }
    }

    @Override
    public String getNome() {
        return "CARREGANDO";
    }
}

