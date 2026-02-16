package cantar;

/**
 * Clase de datos para el Caballero Lance du Lac
 * Patrón: Separación datos/comportamiento
 */
public class Lance {
    private int nivelChispa = 0;
    private final String nombre = "Lance";
    private boolean conoceElisabetha = false;
    private boolean esperandoEnPorton = false;

    // Sincronización con Caballeros
    private boolean disponibleParaHablar = false;
    private CaballeroHilo caballeroHablando = null;

    public Lance() {
        System.out.println("[Lance] Caballero inicializado - Chispa: 0");
    }

    // ========== GETTERS SINCRONIZADOS ==========

    public synchronized int getNivelChispa() {
        return nivelChispa;
    }

    public synchronized String getNombre() {
        return nombre;
    }

    public synchronized boolean conoceElisabetha() {
        return conoceElisabetha;
    }

    public synchronized boolean estaEsperandoEnPorton() {
        return esperandoEnPorton;
    }

    // ========== MODIFICADORES DE CHISPA ==========

    public synchronized void modificarChispa(int delta) {
        int nuevaChispa = nivelChispa + delta;

        if (nuevaChispa < 0) {
            nuevaChispa = 0;
        }

        // Límite 50 si NO conoce a Elisabetha (REQ RF-18)
        if (!conoceElisabetha && nuevaChispa > 50) {
            nuevaChispa = 50;
        }

        if (nuevaChispa > 100) {
            nuevaChispa = 100;
        }

        int anterior = nivelChispa;
        nivelChispa = nuevaChispa;

        System.out.println("[Lance] Chispa: " + anterior + " → " + nivelChispa +
                " (" + (delta >= 0 ? "+" : "") + delta + ")");
    }

    public synchronized void conocerElisabetha() {
        if (!conoceElisabetha) {
            conoceElisabetha = true;
            nivelChispa = 75;
            System.out.println("╔═══════════════════════════════════════════╗");
            System.out.println("║   ¡LA CHISPA ADECUADA HA SIDO ACTIVADA!   ║");
            System.out.println("║   Lance conoce a Elisabetha               ║");
            System.out.println("║   Chispa → 75                             ║");
            System.out.println("╚═══════════════════════════════════════════╝");
        }
    }

    public synchronized void entrarFaseVictoria() {
        esperandoEnPorton = true;
        System.out.println("[Lance] Chispa = 100. Esperando en el Portón Norte a Elisabetha...");
    }

    // ========== SINCRONIZACIÓN CON CABALLEROS ==========

    public synchronized boolean solicitarConversacion(CaballeroHilo caballero, long timeoutMs)
            throws InterruptedException {
        long inicio = System.currentTimeMillis();
        long restante = timeoutMs;

        while (!disponibleParaHablar && restante > 0) {
            wait(restante);
            restante = timeoutMs - (System.currentTimeMillis() - inicio);
        }

        if (disponibleParaHablar) {
            caballeroHablando = caballero;
            disponibleParaHablar = false;
            notifyAll();
            return true;
        }

        return false;
    }

    public synchronized void hablarConCompanero() throws InterruptedException {
        disponibleParaHablar = true;
        notifyAll();

        System.out.println("[Lance] Disponible para hablar con compañeros...");

        long tiempoEspera = System.currentTimeMillis();
        while (caballeroHablando == null &&
                (System.currentTimeMillis() - tiempoEspera) < 2000) {
            wait(2000);
        }

        if (caballeroHablando != null) {
            System.out.println("[Lance] Hablando con: " + caballeroHablando.getNombre());

            while (caballeroHablando != null) {
                wait();
            }

            Thread.sleep(4000); // 4 segundos conversando (REQ RF-14)
        } else {
            System.out.println("[Lance] Ningún compañero disponible");
        }

        disponibleParaHablar = false;
    }

    public synchronized void recibirMensaje(CaballeroHilo caballero, boolean esOfensa) {
        if (caballeroHablando == caballero) {
            if (esOfensa) {
                System.out.println("[Lance] " + caballero.getNombre() +
                        " dijo una ofensa sobre Elisabetha. ¡A DUELO!");
                caballero.serRetadoADuelo();
            } else {
                System.out.println("[Lance] " + caballero.getNombre() +
                        " compartió una confidencia");
            }

            caballeroHablando = null;
            notifyAll();
        }
    }
}