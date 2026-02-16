package cantar;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

/**
 * Servidor del Portón Norte
 * Simula carretas que intentan entrar a Roedalia
 * Rechaza productos prohibidos: "queso sin fermentar" y "leche cruda"
 * Patrón: Servidor secuencial
 * REQ: RF-07
 */
public class PortonServidor extends Thread {
    private static final int PUERTO = 5002;
    private static final String[] NOMBRES_RATONES = {
            "Rodolfo", "Matilde", "Gregorio", "Sofía", "Bernardo", "Constanza"
    };
    private static final String[] PRODUCTOS = {
            "queso curado", "pan", "verduras frescas", "frutas", "miel",
            "queso sin fermentar", "leche cruda", "especias", "telas"
    };
    private static final String[] PRODUCTOS_PROHIBIDOS = {
            "queso sin fermentar", "leche cruda"
    };

    private Random random = new Random();

    @Override
    public void run() {
        ServerSocket skServidor = null;

        try {
            skServidor = new ServerSocket(PUERTO);

            while (true) {
                Socket skCliente = skServidor.accept();
                atenderInspeccion(skCliente);
                skCliente.close();
            }

        } catch (IOException e) {
            System.err.println("[Portón] Error en servidor: " + e.getMessage());
        } finally {
            if (skServidor != null) {
                try {
                    skServidor.close();
                } catch (IOException e) {
                    System.err.println("[Portón] Error al cerrar: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Atiende una inspección de carreta
     */
    private void atenderInspeccion(Socket socket) {
        try {
            DataInputStream flujo_entrada = new DataInputStream(socket.getInputStream());
            DataOutputStream flujo_salida = new DataOutputStream(socket.getOutputStream());

            // Leer código de solicitud
            int codigo = flujo_entrada.readInt();

            if (codigo == 5002) {
                // Generar carreta aleatoria
                String nombreRaton = NOMBRES_RATONES[random.nextInt(NOMBRES_RATONES.length)];
                String producto = PRODUCTOS[random.nextInt(PRODUCTOS.length)];

                // Verificar si es prohibido
                int esProhibido = 0;
                for (String prohibido : PRODUCTOS_PROHIBIDOS) {
                    if (producto.equals(prohibido)) {
                        esProhibido = 1;
                        break;
                    }
                }

                String infoCarreta = "Ratón: " + nombreRaton + " | Producto: " + producto;
                System.out.println("[Portón] Carreta entrante - " + infoCarreta);

                // Enviar información
                flujo_salida.writeUTF(infoCarreta);
                flujo_salida.writeInt(esProhibido);

                // Leer decisión del guardia (1=permitir, 0=rechazar)
                int decision = flujo_entrada.readInt();

                // Validar decisión
                boolean decisionCorrecta = (esProhibido == 1 && decision == 0) ||
                        (esProhibido == 0 && decision == 1);

                if (decisionCorrecta) {
                    flujo_salida.writeUTF("CORRECTO");
                    if (decision == 1) {
                        System.out.println("[Portón] Carreta autorizada a entrar");
                    } else {
                        System.out.println("[Portón] Carreta rechazada correctamente");
                    }
                } else {
                    flujo_salida.writeUTF("ERROR");
                    System.out.println("[Portón] ERROR: Decisión incorrecta del guardia");
                }
            }

        } catch (IOException e) {
            System.err.println("[Portón] Error atendiendo inspección: " + e.getMessage());
        }
    }
}