package drone;

/**
 * Estado concreto: REPOUSO
 *
 * O drone está pousado no solo. Neste estado:
 * - Não pode se mover nas direções horizontais ou para baixo.
 * - A seta para cima (moverCima) inicia a decolagem → transição para VOANDO.
 * - O comando coletar() coleta o pacote se o drone estiver na mesma posição.
 * - atualizar() não faz nada, pois o drone está parado.
 */
public class EstadoRepouso implements DroneState {

    @Override
    public void moverCima(Drone drone) {
        // Seta para cima em Repouso = decolagem
        drone.adicionarMensagem("Decolando...");
        drone.setEstado(new EstadoVoando());
    }

    @Override
    public void moverBaixo(Drone drone) {
        drone.adicionarMensagem("O drone está em repouso. Pressione ↑ para decolar.");
    }

    @Override
    public void moverEsquerda(Drone drone) {
        drone.adicionarMensagem("O drone está em repouso. Pressione ↑ para decolar.");
    }

    @Override
    public void moverDireita(Drone drone) {
        drone.adicionarMensagem("O drone está em repouso. Pressione ↑ para decolar.");
    }

    @Override
    public void pousar(Drone drone) {
        drone.adicionarMensagem("O drone já está pousado.");
    }

    @Override
    public void coletar(Drone drone) {
        // Tenta coletar o pacote na posição atual
        if (drone.getAmbiente().temPacote(drone.getLinha(), drone.getColuna())) {
            drone.getAmbiente().coletarPacote();
            drone.setPackageColetado(true);
            drone.adicionarMensagem("Pacote coletado com sucesso!");
        } else {
            drone.adicionarMensagem("Não há pacote nesta posição.");
        }
    }

    @Override
    public void atualizar(Drone drone) {
        // Em repouso, nenhuma atualização automática é necessária.
    }

    @Override
    public String getNome() {
        return "REPOUSO";
    }
}

