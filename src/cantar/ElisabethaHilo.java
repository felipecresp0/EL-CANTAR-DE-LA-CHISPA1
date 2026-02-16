package cantar;

import java.io.*;
import java.net.Socket;
import java.util.Random;

/**
 * Hilo que controla el comportamiento de la Princesa Elisabetha
 * Patrón: AbejasObreras (Colmena) + CintaTransportadora (Supervisor)
 * REQ: RF-01, RF-09 a RF-13
 */
public class ElisabethaHilo extends Thread {
    private Elisabetha datos;
    private Random random = new Random();

    public ElisabethaHilo(Elisabetha datos) {
        this.datos = datos;
    }

    @Override
    public void run() {
        try {
            // Bucle principal hasta alcanzar chispa 100
            while (datos.getNivelChispa() < 100) {
                elegirAccionAleatoria();
            }

            // FASE VICTORIA: Esperar en la ventana
            datos.entrarFaseVictoria();
            esperarEnVentana();

        } catch (InterruptedException e) {
            System.err.println("[Elisabetha] Hilo interrumpido: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Elige aleatoriamente una de las 4 acciones posibles
     * Probabilidad equiprobable: 25% cada una (REQ RF-01)
     */
    private void elegirAccionAleatoria() throws InterruptedException {
        int accion = random.nextInt(4);

        switch (accion) {
            case 0:
                atenderDamas();
                break;
            case 1:
                asistirBaile();
                break;
            case 2:
                leerPergaminos();
                break;
            case 3:
                escaparseALugar();
                break;
        }
    }

    // ========== ACCIÓN 1: ATENDER A DAMAS ==========

    /**
     * Elisabetha decide atender a alguna de sus damas
     * Duración: 4 segundos
     * Efecto: Puede bajar -5 chispa si la dama cuenta un rumor
     * REQ: RF-09
     */
    private void atenderDamas() throws InterruptedException {
        System.out.println("[Elisabetha] Decide atender a sus damas del lazo");
        datos.atenderDama();
    }

    // ========== ACCIÓN 2: ASISTIR A BAILE ==========

    /**
     * Elisabetha asiste a un baile de la corte (si es forzada)
     * Solo ocurre si alguna dama la invitó y ella no logra esquivarlo (20%)
     * Duración: 5 segundos
     * Efecto: -5 chispa (mín 0)
     * REQ: RF-10
     *
     * NOTA: La invitación viene de las Damas, esta es solo la ejecución
     * Para simplificar, se ejecuta directamente aquí con 20% probabilidad
     */
    private void asistirBaile() throws InterruptedException {
        // Simular invitación de dama (80% esquiva, 20% asiste)
        if (random.nextInt(100) < 20) {
            System.out.println("[Elisabetha] No puede esquivar el baile de la corte...");
            Thread.sleep(5000);
            datos.modificarChispa(-5);
            System.out.println("[Elisabetha] El baile fue aburrido con nobles petulantes");
        } else {
            System.out.println("[Elisabetha] Logra esquivar la invitación al baile (80% éxito)");
            Thread.sleep(1000); // Tiempo de rechazar invitación
        }
    }

    // ========== ACCIÓN 3: LEER PERGAMINOS ==========

    /**
     * Elisabetha lee pergaminos en la biblioteca del castillo
     * Duración: 5 segundos
     * Efecto: 50% soporíferos (-7 chispa) o 50% heroicos (+5 chispa)
     * Límite: +30 si NO conoce a Lance, ilimitado después
     * REQ: RF-11
     */
    private void leerPergaminos() throws InterruptedException {
        System.out.println("[Elisabetha] Va a la biblioteca a leer pergaminos");
        Thread.sleep(5000);

        if (random.nextBoolean()) {
            // Pergaminos soporíferos sobre historia familiar
            datos.modificarChispa(-7);
            System.out.println("[Elisabetha] Leyó sobre la aburrida historia de su familia (-7)");
        } else {
            // Leyendas de valientes caballeros
            datos.modificarChispa(5);
            System.out.println("[Elisabetha] Leyó leyendas de caballeros heroicos (+5)");
        }
    }

    // ========== ACCIÓN 4: ESCAPARSE A LUGAR ==========

    /**
     * Elisabetha se escapa por pasadizos secretos a un lugar
     * Elige aleatoriamente: Mercado (50%) o Taberna (50%)
     * REQ: RF-12, RF-13
     */
    private void escaparseALugar() throws InterruptedException {
        System.out.println("[Elisabetha] Se escapa por los pasadizos secretos del castillo...");

        if (random.nextBoolean()) {
            visitarMercado();
        } else {
            visitarTaberna();
        }
    }

    /**
     * Visitar el Mercado de Roedalia
     * Duración: 5 segundos
     * Efecto: Ninguno en chispa, solo compra algo
     * REQ: RF-12
     */
    private void visitarMercado() {
        try {
            System.out.println("[Elisabetha] Llega al Mercado de Roedalia");

            Socket socket = new Socket("localhost", 5001);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            // Protocolo: Solicitar productos
            out.writeInt(5001);

            // Recibir 5 productos disponibles
            String productos = in.readUTF();
            System.out.println("[Elisabetha] Productos disponibles: " + productos);

            // Elegir uno aleatoriamente (0-4)
            int eleccion = random.nextInt(5);
            out.writeInt(eleccion);

            // Recibir confirmación
            String confirmacion = in.readUTF();
            System.out.println("[Elisabetha] " + confirmacion);

            socket.close();

        } catch (IOException e) {
            System.err.println("[Elisabetha] Error en Mercado: " + e.getMessage());
        }
    }

    /**
     * Visitar la Taberna "El Descanso del Guerrero"
     * Duración: 5 segundos
     * Efecto: Primera vez con Lance → chispa 75 (ambos)
     *         Siguientes veces → +10 chispa
     * REQ: RF-13 (CRÍTICO)
     */
    private void visitarTaberna() {
        try {
            System.out.println("[Elisabetha] Entra a la Taberna 'El Descanso del Guerrero'");

            Socket socket = new Socket("localhost", 5003);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            // Protocolo: Enviar identificación
            out.writeUTF("Elisabetha");

            // Recibir estado del encuentro
            String estado = in.readUTF();
            int chispaGanada = in.readInt();

            if (estado.equals("PRIMER_ENCUENTRO")) {
                datos.conocerLance();
                System.out.println("[Elisabetha] ¡Ha conocido a Lance! El mundo cambió...");
            } else if (estado.equals("REENCUENTRO")) {
                datos.modificarChispa(chispaGanada);
                System.out.println("[Elisabetha] Vuelve a encontrarse con Lance (+10)");
            } else {
                System.out.println("[Elisabetha] Lance no está, se marcha algo decepcionada");
            }

            socket.close();

        } catch (IOException e) {
            System.err.println("[Elisabetha] Error en Taberna: " + e.getMessage());
        }
    }

    /**
     * Fase final: Esperar en la ventana a que Lance llegue
     * REQ: RF-19
     */
    private void esperarEnVentana() throws InterruptedException {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║   Elisabetha mira por la ventana de su torre             ║");
        System.out.println("║   Su corazón late con fuerza, la chispa arde brillante   ║");
        System.out.println("║   Espera a que Lance llegue con su armadura oxidada...   ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");

        // Esperar indefinidamente (el Main detectará la victoria)
        while (true) {
            Thread.sleep(10000);
        }
    }
}