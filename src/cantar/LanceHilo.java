package cantar;

import java.io.*;
import java.net.Socket;
import java.util.Random;

/**
 * Hilo que controla el comportamiento del Caballero Lance du Lac
 * Patrón: Similar a ElisabethaHilo
 * REQ: RF-02, RF-14 a RF-17
 */
public class LanceHilo extends Thread {
    private Lance datos;
    private Random random = new Random();

    public LanceHilo(Lance datos) {
        this.datos = datos;
    }

    @Override
    public void run() {
        try {
            while (datos.getNivelChispa() < 100) {
                elegirAccionAleatoria();
            }

            datos.entrarFaseVictoria();
            esperarEnPorton();

        } catch (InterruptedException e) {
            System.err.println("[Lance] Hilo interrumpido: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Elige aleatoriamente una de las 3 acciones posibles
     * Probabilidad equiprobable: 33.33% cada una (REQ RF-02)
     */
    private void elegirAccionAleatoria() throws InterruptedException {
        int accion = random.nextInt(3);

        switch (accion) {
            case 0:
                hablarConCompaneros();
                break;
            case 1:
                realizarGuardia();
                break;
            case 2:
                // Tercera acción: puede ser desafiar (si hay ofensa pendiente)
                // o simplemente realizar otra guardia
                realizarGuardia();
                break;
        }
    }

    // ========== ACCIÓN 1: HABLAR CON COMPAÑEROS ==========

    /**
     * Lance habla con alguno de sus compañeros del Portón Norte
     * Duración: 4 segundos
     * Efecto: Puede llevar a duelo si hay ofensa (25%)
     * REQ: RF-14
     */
    private void hablarConCompaneros() throws InterruptedException {
        System.out.println("[Lance] Decide hablar con sus compañeros");
        datos.hablarConCompanero();
    }

    // ========== ACCIÓN 2: REALIZAR GUARDIA ==========

    /**
     * Lance realiza guardia en algún lugar
     * Elige: Portón Norte (50%) o Taberna (50%)
     * REQ: RF-16, RF-17
     */
    private void realizarGuardia() throws InterruptedException {
        if (random.nextBoolean()) {
            guardiaPortonNorte();
        } else {
            guardiaTaberna();
        }
    }

    /**
     * Guardia en el Portón Norte
     * Duración: 5 segundos
     * Efecto: Inspecciona carreta, sin efecto en chispa
     * REQ: RF-16
     */
    private void guardiaPortonNorte() {
        try {
            System.out.println("[Lance] Inicia turno de guardia en el Portón Norte");

            Socket socket = new Socket("localhost", 5002);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            // Protocolo: Solicitar inspección
            out.writeInt(5002);

            // Recibir información de carreta
            String carreta = in.readUTF();
            int esProhibido = in.readInt();

            System.out.println("[Lance] Carreta entrante: " + carreta);

            // Decidir si permitir o rechazar
            int decision;
            if (esProhibido == 1) {
                decision = 0; // Rechazar
                System.out.println("[Lance] Producto prohibido detectado, rechaza entrada");
            } else {
                decision = 1; // Permitir
                System.out.println("[Lance] Producto permitido, autoriza entrada");
            }

            out.writeInt(decision);

            // Recibir resultado
            String resultado = in.readUTF();
            if (resultado.equals("CORRECTO")) {
                System.out.println("[Lance] Inspección realizada correctamente");
            } else {
                System.out.println("[Lance] Error en la inspección");
            }

            socket.close();

        } catch (IOException e) {
            System.err.println("[Lance] Error en Portón: " + e.getMessage());
        }
    }

    /**
     * Guardia en la Taberna "El Descanso del Guerrero"
     * Duración: 8 segundos
     * Efecto: Primera vez con Elisabetha → chispa 75
     *         Siguientes veces → +10 chispa
     * REQ: RF-17 (CRÍTICO)
     */
    private void guardiaTaberna() {
        try {
            System.out.println("[Lance] Monta guardia en la Taberna 'El Descanso del Guerrero'");

            Socket socket = new Socket("localhost", 5003);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            // Protocolo: Enviar identificación
            out.writeUTF("Lance");

            // Recibir estado del encuentro
            String estado = in.readUTF();
            int chispaGanada = in.readInt();

            if (estado.equals("PRIMER_ENCUENTRO")) {
                datos.conocerElisabetha();
                System.out.println("[Lance] ¡Ha visto a Elisabetha! Su corazón de hierro se ablanda...");
            } else if (estado.equals("REENCUENTRO")) {
                datos.modificarChispa(chispaGanada);
                System.out.println("[Lance] Comparte fuego y pan con Elisabetha (+10)");
            } else {
                System.out.println("[Lance] Guardia tranquila, Elisabetha no apareció");
            }

            socket.close();

        } catch (IOException e) {
            System.err.println("[Lance] Error en Taberna: " + e.getMessage());
        }
    }

    /**
     * Realizar duelo con un compañero que ofendió a Elisabetha
     * Duración: 5 segundos
     * Resultado: 100% victoria, 80% sin daño (+7), 20% con daño (-5)
     * Si hay daño, el oponente se recupera 30 segundos
     * REQ: RF-15
     */
    public void realizarDuelo(CaballeroHilo oponente) throws InterruptedException {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║             ¡DUELO EN EL PORTÓN NORTE!                    ║");
        System.out.println("║   Lance desafía a " + oponente.getNombre() + " por honor  ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");

        Thread.sleep(5000); // 5 segundos de duelo

        // 80% victoria sin daño, 20% victoria con daño al oponente
        if (random.nextInt(100) < 80) {
            // Victoria limpia
            datos.modificarChispa(7);
            System.out.println("[Lance] Victoria honorable sin dañar al oponente (+7 chispa)");
            System.out.println("[Lance] " + oponente.getNombre() + " reconoce su error");
        } else {
            // Victoria pero dañó al oponente
            datos.modificarChispa(-5);
            oponente.recibirHerida();
            System.out.println("[Lance] Victoria pero hirió a " + oponente.getNombre() + " (-5 chispa)");
            System.out.println("[" + oponente.getNombre() + "] Herido, se recuperará 30 segundos");
        }
    }

    /**
     * Fase final: Esperar en el Portón Norte a que Elisabetha llegue
     * REQ: RF-19
     */
    private void esperarEnPorton() throws InterruptedException {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║   Lance espera firme en el Portón Norte                   ║");
        System.out.println("║   Su armadura oxidada brilla bajo la luna                 ║");
        System.out.println("║   La chispa arde como nunca antes en su pecho...          ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");

        while (true) {
            Thread.sleep(10000);
        }
    }
}