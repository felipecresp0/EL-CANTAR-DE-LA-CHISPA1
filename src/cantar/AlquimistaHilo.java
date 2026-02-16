package cantar;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Hilo que representa a un Alquimista del Reino
 * Los alquimistas son los antagonistas que intentan dañar la chispa
 * REQ: RF-05
 */
public class AlquimistaHilo extends Thread {
    private int idAlquimista; // ← RENOMBRADO
    private String nombre;
    private Elisabetha elisabetha;
    private Lance lance;
    private Random random = new Random();

    // Alacena de pociones
    private List<String> pocionesElisabetha = new ArrayList<>();
    private List<String> pocionesLance = new ArrayList<>();

    public AlquimistaHilo(int id, String nombre, Elisabetha elisabetha, Lance lance) {
        this.idAlquimista = id; // ← RENOMBRADO
        this.nombre = nombre;
        this.elisabetha = elisabetha;
        this.lance = lance;
    }

    public int getIdAlquimista() { // ← MÉTODO RENOMBRADO
        return idAlquimista;
    }

    @Override
    public void run() {
        try {
            while (true) {
                elegirAccionAleatoria();
            }
        } catch (InterruptedException e) {
            System.err.println("[Alquimista " + nombre + "] Interrumpido: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Elige acción con probabilidades:
     * 60% Estudiar calderos
     * 20% Visitar Elisabetha (si tiene poción)
     * 20% Visitar Lance (si tiene poción)
     */
    private void elegirAccionAleatoria() throws InterruptedException {
        int accion = random.nextInt(100);

        if (accion < 60) {
            estudiarCalderos();
        } else if (accion < 80) {
            if (!pocionesElisabetha.isEmpty()) {
                visitarElisabetha();
            } else {
                System.out.println("[Alquimista " + nombre + "] Quería visitar a Elisabetha pero no tiene pociones");
                estudiarCalderos();
            }
        } else {
            if (!pocionesLance.isEmpty()) {
                visitarLance();
            } else {
                System.out.println("[Alquimista " + nombre + "] Quería visitar a Lance pero no tiene pociones");
                estudiarCalderos();
            }
        }
    }

    /**
     * Estudia calderos para crear pociones
     * Duración: 30 segundos
     * Resultados: 30% poción Elisabetha, 30% poción Lance, 40% fracaso
     */
    private void estudiarCalderos() throws InterruptedException {
        System.out.println("[Alquimista " + nombre + "] Estudia sus calderos burbujeantes...");
        Thread.sleep(30000);

        int resultado = random.nextInt(100);

        if (resultado < 30) {
            pocionesElisabetha.add("Tónico de belleza (falso)");
            System.out.println("[Alquimista " + nombre + "] ¡Creó poción para engañar a Elisabetha!");
        } else if (resultado < 60) {
            pocionesLance.add("Excusa turbia");
            System.out.println("[Alquimista " + nombre + "] ¡Creó excusa para implicar a Lance!");
        } else {
            System.out.println("[Alquimista " + nombre + "] Fracasó en crear poción, el caldero explotó");
        }
    }

    /**
     * Visita a Elisabetha con poción
     * Duración: 5 segundos
     * Probabilidad éxito: 30% → -20 chispa
     */
    private void visitarElisabetha() throws InterruptedException {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║   [Alquimista " + nombre + "] Visita a Elisabetha         ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");

        // Consumir poción
        pocionesElisabetha.remove(0);

        // Elisabetha debe atenderlo (es importante en el reino)
        Thread.sleep(5000);

        // Intentar engañar (30% éxito)
        if (random.nextInt(100) < 30) {
            elisabetha.modificarChispa(-20);
            System.out.println("[Alquimista " + nombre + "] ¡Logró engañar a Elisabetha! (-20 chispa)");
        } else {
            System.out.println("[Alquimista " + nombre + "] Elisabetha detectó el engaño. Se marcha furioso");
        }
    }

    /**
     * Visita a Lance
     * Duración: 7 segundos
     * Puede: Engañar con poción (80%, 20% éxito → -20) o Amenazar (20%, 20% éxito → -30)
     */
    private void visitarLance() throws InterruptedException {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║   [Alquimista " + nombre + "] Visita a Lance              ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");

        // Decidir estrategia
        boolean intentaEngano = (random.nextInt(100) < 80);

        Thread.sleep(7000);

        if (intentaEngano) {
            // Consumir poción
            if (!pocionesLance.isEmpty()) {
                pocionesLance.remove(0);
            }

            // Intentar engañar (20% éxito)
            if (random.nextInt(100) < 20) {
                lance.modificarChispa(-20);
                System.out.println("[Alquimista " + nombre + "] ¡Logró engañar a Lance! (-20 chispa)");
            } else {
                System.out.println("[Alquimista " + nombre + "] Lance no cayó en la trampa");
            }
        } else {
            // No necesita poción para amenazar
            System.out.println("[Alquimista " + nombre + "] Amenaza a Lance con el Frente Norte");

            // 20% éxito en amenaza
            if (random.nextInt(100) < 20) {
                lance.modificarChispa(-30);
                System.out.println("[Alquimista " + nombre + "] ¡Lance se sintió intimidado! (-30 chispa)");
            } else {
                System.out.println("[Alquimista " + nombre + "] Lance es demasiado fuerte de carácter. Se marcha lamentándose");
            }
        }
    }
}