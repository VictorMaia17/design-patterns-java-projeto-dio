package drone;


public interface DroneState {

    void moverCima(Drone drone);

    void moverBaixo(Drone drone);

    void moverEsquerda(Drone drone);

    void moverDireita(Drone drone);

    void pousar(Drone drone);

    void coletar(Drone drone);


    void atualizar(Drone drone);

    String getNome();
}

