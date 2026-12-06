package drone;

import java.io.IOException;

/**
 * Classe InputHandler
 *
 * Responsável pela leitura de entrada do teclado em modo raw (não-bloqueante
 * para o estado BateriaBaixa e Carregando).
 *
 * Estratégia adotada:
 * - Em estados que requerem atualização automática (BateriaBaixa, Carregando),
 *   usamos System.in.available() para verificar se há tecla disponível sem bloquear.
 * - Em estados interativos (Repouso, Voando), bloqueamos aguardando entrada.
 *
 * Como o Java padrão não suporta leitura de teclas raw cross-platform facilmente,
 * usamos WASD + P + ESPAÇO + Q (quit) como mapeamento de teclas.
 *
 * Mapeamento:
 *   W → mover para cima / decolar
 *   S → mover para baixo
 *   A → mover para esquerda
 *   D → mover para direita
 *   P → pousar
 *   ESPAÇO → coletar
 *   Q ou ESC → encerrar
 */
public class InputHandler {

    /**
     * Lê um comando do teclado de forma bloqueante.
     * Retorna o caractere digitado (em minúsculo), ou '\0' em caso de erro.
     */
    public char lerComando() {
        try {
            int b = System.in.read();
            if (b == -1) return '\0';
            return Character.toLowerCase((char) b);
        } catch (IOException e) {
            return '\0';
        }
    }

    /**
     * Verifica se há entrada disponível sem bloquear.
     * Usado nos estados automáticos (BateriaBaixa, Carregando) para
     * checar se o usuário pressionou ESC para encerrar.
     */
    public boolean temEntradaDisponivel() {
        try {
            return System.in.available() > 0;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Lê um byte sem bloquear (apenas se disponível).
     * Retorna '\0' se não houver entrada.
     */
    public char lerSemBloquear() {
        try {
            if (System.in.available() > 0) {
                int b = System.in.read();
                return Character.toLowerCase((char) b);
            }
        } catch (IOException e) {
            // ignora
        }
        return '\0';
    }
}

