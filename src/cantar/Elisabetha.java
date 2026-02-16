package cantar;

/**
 * Clase de datos para la Princesa Elisabetha
 * Patrón: Separación datos/comportamiento (como Abejas.java de Colmena)
 */
public class Elisabetha {
    private int nivelChispa = 0;
    private final String nombre = "Elisabetha";
    private boolean conoceLance = false;
    private boolean esperandoEnVentana = false;

    // Sincronización para atención a Damas (patrón Supervisor)
    private boolean disponibleParaAtender = false;
    private DamaHilo damaAtendiendo = null;

    // Constructor
    public Elisabetha() {
        System.out.println("[Elisabetha] Princesa inicializada - Chispa: 0");
    }

    // ========== GETTERS SINCRONIZADOS ==========

    public synchronized int getNivelChispa() {
        return nivelChispa;
    }

    public synchronized String getNombre() {
        return nombre;
    }

    public synchronized boolean conoceLance() {
        return conoceLance;
    }

    public synchronized boolean estaEsperandoEnVentana() {
        return esperandoEnVentana;
    }

    // ========== MODIFICADORES DE CHISPA ==========

    /**
     * Modifica la chispa con validaciones
     * @param delta Cambio en chispa (positivo o negativo)
     */
    public synchronized void modificarChispa(int delta) {
        int nuevaChispa = nivelChispa + delta;

        // Validación: no bajar de 0
        if (nuevaChispa < 0) {
            nuevaChispa = 0;
        }

        // Validación: límite 30 si NO conoce a Lance (REQ RF-18)
        if (!conoceLance && nuevaChispa > 30) {
            nuevaChispa = 30;
        }

        // Validación: límite 100 (victoria)
        if (nuevaChispa > 100) {
            nuevaChispa = 100;
        }

        int anterior = nivelChispa;
        nivelChispa = nuevaChispa;

        System.out.println("[Elisabetha] Chispa: " + anterior + " → " + nivelChispa +
                " (" + (delta >= 0 ? "+" : "") + delta + ")");
    }

    /**
     * Activa la chispa cuando conoce a Lance por primera vez
     */
    public synchronized void conocerLance() {
        if (!conoceLance) {
            conoceLance = true;
            nivelChispa = 75;
            System.out.println("╔═══════════════════════════════════════════╗");
            System.out.println("║   ¡LA CHISPA ADECUADA HA SIDO ACTIVADA!   ║");
            System.out.println("║   Elisabetha conoce a Lance               ║");
            System.out.println("║   Chispa → 75                             ║");
            System.out.println("╚═══════════════════════════════════════════╝");
        }
    }

    public synchronized void entrarFaseVictoria() {
        esperandoEnVentana = true;
        System.out.println("[Elisabetha] Chispa = 100. Esperando en la ventana a Lance...");
    }

    // ========== SINCRONIZACIÓN CON DAMAS (patrón CentroLogistico) ==========

    /**
     * Una Dama solicita atención con timeout
     * @param dama Dama que solicita
     * @param timeoutMs Tiempo máximo de espera (20000ms)
     * @return true si fue atendida, false si timeout
     */
    public synchronized boolean solicitarAtencion(DamaHilo dama, long timeoutMs)
            throws InterruptedException {
        long inicio = System.currentTimeMillis();
        long restante = timeoutMs;

        while (!disponibleParaAtender && restante > 0) {
            wait(restante);
            restante = timeoutMs - (System.currentTimeMillis() - inicio);
        }

        if (disponibleParaAtender) {
            damaAtendiendo = dama;
            disponibleParaAtender = false;
            notifyAll(); // Avisar a Elisabetha que hay dama esperando
            return true;
        }

        return false; // Timeout
    }

    /**
     * Elisabetha decide atender a alguna dama
     * Dura 4 segundos (REQ RF-09)
     */
    public synchronized void atenderDama() throws InterruptedException {
        disponibleParaAtender = true;
        notifyAll(); // Despertar a damas esperando

        System.out.println("[Elisabetha] Disponible para atender damas...");

        // Esperar a que alguna dama tome el turno
        long tiempoEspera = System.currentTimeMillis();
        while (damaAtendiendo == null &&
                (System.currentTimeMillis() - tiempoEspera) < 2000) {
            wait(2000);
        }

        if (damaAtendiendo != null) {
            System.out.println("[Elisabetha] Atendiendo a: " + damaAtendiendo.getNombre());

            // Esperar a recibir confesión
            while (damaAtendiendo != null) {
                wait();
            }

            Thread.sleep(4000); // 4 segundos atendiendo (REQ RF-09)
        } else {
            System.out.println("[Elisabetha] Ninguna dama disponible, continúa con sus tareas");
        }

        disponibleParaAtender = false;
    }

    /**
     * Dama entrega su confesión/rumor
     * @param dama Dama que confiesa
     * @param esRumor true si es rumor (baja chispa), false si confidencia
     */
    public synchronized void recibirConfesion(DamaHilo dama, boolean esRumor) {
        if (damaAtendiendo == dama) {
            if (esRumor) {
                modificarChispa(-5);
                System.out.println("[Elisabetha] " + dama.getNombre() +
                        " contó un rumor infundado sobre Lance (-5 chispa)");
            } else {
                System.out.println("[Elisabetha] " + dama.getNombre() +
                        " compartió una confidencia personal");
            }

            damaAtendiendo = null;
            notifyAll(); // Liberar el bloqueo de atenderDama()
        }
    }
}
