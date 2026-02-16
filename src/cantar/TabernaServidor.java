package cantar;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Servidor de la Taberna "El Descanso del Guerrero"
 * Lugar crítico donde Elisabetha y Lance pueden encontrarse
 * Patrón: Servidor concurrente (como Main.java de Matemático)
 */
public class TabernaServidor extends Thread {
    private static final int PUERTO = 5003;

    @Override
    public void run() {
        ServerSocket skServidor = null;

        try {
            skServidor = new ServerSocket(PUERTO);

            while (true) {
                Socket skCliente = skServidor.accept();

                // Crear hilo dedicado para cada visitante (Elisabetha o Lance)
                TabernaHilo hilo = new TabernaHilo(skCliente);
                hilo.start();
            }

        } catch (IOException e) {
            System.err.println("[Taberna] Error en servidor: " + e.getMessage());
        } finally {
            if (skServidor != null) {
                try {
                    skServidor.close();
                } catch (IOException e) {
                    System.err.println("[Taberna] Error al cerrar: " + e.getMessage());
                }
            }
        }
    }
}