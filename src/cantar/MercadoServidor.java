package cantar;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

/**
 * Servidor del Mercado de Roedalia
 * Ofrece 5 productos aleatorios de una lista de 8
 * Patrón: Servidor secuencial (como AbejaReina de Colmena)
 * REQ: RF-06
 */
public class MercadoServidor extends Thread {
    private static final int PUERTO = 5001;
    private static final String[] PRODUCTOS_DISPONIBLES = {
            "queso", "pan recién horneado", "especias del lejano oriente",
            "telas para vestidos", "jugo de grosella", "repelente de gatos",
            "brillantes collares de ratona", "cucharas de boj tamaño ratón"
    };

    @Override
    public void run() {
        ServerSocket skServidor = null;

        try {
            // Crear ServerSocket UNA VEZ (corrigiendo error de Colmena)
            skServidor = new ServerSocket(PUERTO);

            while (true) {
                Socket skCliente = skServidor.accept();

                // Atender cliente (secuencial, no necesita hilos)
                atenderCliente(skCliente);

                skCliente.close();
            }

        } catch (IOException e) {
            System.err.println("[Mercado] Error en servidor: " + e.getMessage());
        } finally {
            if (skServidor != null) {
                try {
                    skServidor.close();
                } catch (IOException e) {
                    System.err.println("[Mercado] Error al cerrar: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Atiende a un cliente del mercado
     */
    private void atenderCliente(Socket socket) {
        try {
            DataInputStream flujo_entrada = new DataInputStream(socket.getInputStream());
            DataOutputStream flujo_salida = new DataOutputStream(socket.getOutputStream());

            // Leer código de solicitud
            int codigo = flujo_entrada.readInt();

            if (codigo == 5001) {
                // Generar 5 productos aleatorios
                List<String> productos = seleccionarProductosAleatorios();
                String productosStr = String.join(",", productos);

                System.out.println("[Mercado] Ofreciendo productos: " + productosStr);
                flujo_salida.writeUTF(productosStr);

                // Leer elección del cliente (0-4)
                int eleccion = flujo_entrada.readInt();

                if (eleccion >= 0 && eleccion < productos.size()) {
                    String productoElegido = productos.get(eleccion);
                    flujo_salida.writeUTF("Compra exitosa: " + productoElegido);
                    System.out.println("[Mercado] Vendido: " + productoElegido);
                } else {
                    flujo_salida.writeUTF("Error: Elección inválida");
                }
            }

        } catch (IOException e) {
            System.err.println("[Mercado] Error atendiendo cliente: " + e.getMessage());
        }
    }

    /**
     * Selecciona 5 productos aleatorios de los 8 disponibles
     */
    private List<String> seleccionarProductosAleatorios() {
        List<String> todos = new ArrayList<>(Arrays.asList(PRODUCTOS_DISPONIBLES));
        Collections.shuffle(todos);
        return todos.subList(0, 5);
    }
}