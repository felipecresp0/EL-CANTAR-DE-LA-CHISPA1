package cantar;

import java.util.Random;

/**
 * Hilo que representa a una Dama del Lazo Perfumado
 * Patrón: CintaTransportadora (Supervisor) con timeout
 * REQ: RF-03
 */
public class DamaHilo extends Thread {
    private int idDama; // ← RENOMBRADO
    private String nombre;
    private Elisabetha elisabetha;
    private Random random = new Random();

    public DamaHilo(int id, String nombre, Elisabetha elisabetha) {
        this.idDama = id; // ← RENOMBRADO
        this.nombre = nombre;
        this.elisabetha = elisabetha;
    }

    public String getNombre() {
        return nombre;
    }

    public int getIdDama() { // ← MÉTODO RENOMBRADO
        return idDama;
    }

    @Override
    public void run() {
        try {
            while (true) {
                elegirAccionAleatoria();
            }
        } catch (InterruptedException e) {
            System.err.println("[Dama " + nombre + "] Interrumpida: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Elige aleatoriamente: Realizar labores (50%) o Confesar a Elisabetha (50%)
     */
    private void elegirAccionAleatoria() throws InterruptedException {
        if (random.nextBoolean()) {
            realizarLabores();
        } else {
            intentarConfesion();
        }
    }

    /**
     * Realiza labores propias de las damas
     * Duración: 5 segundos
     * Opciones: montar a caballo, practicar esgrima, enterarse de rumores
     */
    private void realizarLabores() throws InterruptedException {
        int labor = random.nextInt(3);
        String actividad;

        switch (labor) {
            case 0:
                actividad = "montar a caballo";
                break;
            case 1:
                actividad = "practicar esgrima";
                break;
            case 2:
                actividad = "enterarse de rumores en la corte";
                break;
            default:
                actividad = "realizar labores";
        }

        System.out.println("[Dama " + nombre + "] Realiza: " + actividad);
        Thread.sleep(5000);
    }

    /**
     * Intenta confesar algo a Elisabetha
     * Timeout: 20 segundos (REQ RF-03)
     * Contenido: 50% rumor infundado (-5 chispa), 50% confidencia personal
     */
    private void intentarConfesion() throws InterruptedException {
        System.out.println("[Dama " + nombre + "] Quiere hablar con Elisabetha");

        // Intentar contactar con timeout de 20 segundos
        boolean atendida = elisabetha.solicitarAtencion(this, 20000);

        if (atendida) {
            // Decidir qué contar (50% rumor, 50% confidencia)
            boolean esRumor = random.nextBoolean();

            if (esRumor) {
                System.out.println("[Dama " + nombre + "] Va a contar un rumor sobre Lance...");
            } else {
                System.out.println("[Dama " + nombre + "] Va a compartir una confidencia personal");
            }

            // Entregar confesión
            elisabetha.recibirConfesion(this, esRumor);

        } else {
            System.out.println("[Dama " + nombre + "] Timeout - Elisabetha estaba ocupada");
        }
    }
}