package cantar;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * Hilo que atiende a un visitante de la Taberna
 * Detecta encuentros entre Elisabetha y Lance
 * Patrón: ServidorHilo (Matemático) + sincronización (Supervisor)
 */
public class TabernaHilo extends Thread {
    private Socket socket;

    // Estado compartido entre todos los hilos de Taberna
    private static boolean elisabethaPresente = false;
    private static boolean lancePresente = false;
    private static long timestampElisabetha = 0;
    private static long timestampLance = 0;
    private static boolean primeraVezConocidos = false;
    private static final Object lock = new Object();

    public TabernaHilo(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            DataInputStream flujo_entrada = new DataInputStream(socket.getInputStream());
            DataOutputStream flujo_salida = new DataOutputStream(socket.getOutputStream());

            // Leer identificación del visitante
            String nombre = flujo_entrada.readUTF();
            long ahora = System.currentTimeMillis();

            synchronized(lock) {
                if (nombre.equals("Elisabetha")) {
                    atenderElisabetha(flujo_entrada, flujo_salida, ahora);
                } else if (nombre.equals("Lance")) {
                    atenderLance(flujo_entrada, flujo_salida, ahora);
                } else {
                    flujo_salida.writeUTF("ERROR: Visitante desconocido");
                    flujo_salida.writeInt(0);
                }
            }

        } catch (IOException | InterruptedException e) {
            System.err.println("[Taberna] Error atendiendo visitante: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("[Taberna] Error cerrando socket: " + e.getMessage());
            }
        }
    }

    private void atenderElisabetha(DataInputStream in, DataOutputStream out, long ahora)
            throws IOException, InterruptedException {

        elisabethaPresente = true;
        timestampElisabetha = ahora;

        System.out.println("[Taberna] Elisabetha entra a la taberna");

        // Verificar si Lance está presente Y dentro de su ventana de 8 segundos
        boolean encuentro = lancePresente && ((ahora - timestampLance) < 8000);

        if (encuentro) {
            if (!primeraVezConocidos) {
                // PRIMER ENCUENTRO - LA CHISPA SE ACTIVA
                primeraVezConocidos = true;
                out.writeUTF("PRIMER_ENCUENTRO");
                out.writeInt(75);
                System.out.println("╔═══════════════════════════════════════════════════════════╗");
                System.out.println("║        ¡ENCUENTRO EN LA TABERNA!                         ║");
                System.out.println("║   Elisabetha y Lance se ven por primera vez...           ║");
                System.out.println("║   Sus miradas se cruzan bajo el farol tembloroso          ║");
                System.out.println("║   LA CHISPA ADECUADA nace en este instante               ║");
                System.out.println("╚═══════════════════════════════════════════════════════════╝");
            } else {
                // ENCUENTROS POSTERIORES
                out.writeUTF("REENCUENTRO");
                out.writeInt(10);
                System.out.println("[Taberna] Elisabetha y Lance comparten fuego, pan y miradas (+10 chispa c/u)");
            }
        } else {
            out.writeUTF("SOLA");
            out.writeInt(0);
            System.out.println("[Taberna] Elisabetha está sola, Lance no está presente");
        }

        // Elisabetha permanece 5 segundos en la taberna (REQ RF-13)
        Thread.sleep(5000);

        elisabethaPresente = false;
        System.out.println("[Taberna] Elisabetha se marcha de la taberna");
    }

    private void atenderLance(DataInputStream in, DataOutputStream out, long ahora)
            throws IOException, InterruptedException {

        lancePresente = true;
        timestampLance = ahora;

        System.out.println("[Taberna] Lance inicia su guardia en la taberna");

        // Verificar si Elisabetha está presente Y dentro de su ventana de 5 segundos
        boolean encuentro = elisabethaPresente && ((ahora - timestampElisabetha) < 5000);

        if (encuentro) {
            if (!primeraVezConocidos) {
                primeraVezConocidos = true;
                out.writeUTF("PRIMER_ENCUENTRO");
                out.writeInt(75);
                System.out.println("╔═══════════════════════════════════════════════════════════╗");
                System.out.println("║        ¡ENCUENTRO EN LA TABERNA!                         ║");
                System.out.println("║   Lance alza su lanza al escuchar pasos...                ║");
                System.out.println("║   Elisabetha levanta su vista bajo la capa gris           ║");
                System.out.println("║   LA CHISPA ADECUADA nace en este instante               ║");
                System.out.println("╚═══════════════════════════════════════════════════════════╝");
            } else {
                out.writeUTF("REENCUENTRO");
                out.writeInt(10);
                System.out.println("[Taberna] Lance y Elisabetha comparten fuego, pan y conversación (+10 chispa c/u)");
            }
        } else {
            out.writeUTF("SOLO");
            out.writeInt(0);
            System.out.println("[Taberna] Lance monta guardia solo, Elisabetha no está");
        }

        // Lance permanece 8 segundos en la taberna (REQ RF-17)
        Thread.sleep(8000);

        lancePresente = false;
        System.out.println("[Taberna] Lance termina su guardia en la taberna");
    }
}