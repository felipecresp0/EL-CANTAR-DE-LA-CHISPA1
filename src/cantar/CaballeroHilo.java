package cantar;

import java.util.Random;

/**
 * Hilo que representa a un Caballero del Portón Norte
 * Compañeros de Lance, pueden ofenderlo o ser retados a duelo
 * REQ: RF-04
 */
public class CaballeroHilo extends Thread {
    private int idCaballero; // ← RENOMBRADO
    private String nombre;
    private Lance lance;
    private Random random = new Random();
    private boolean herido = false;

    public CaballeroHilo(int id, String nombre, Lance lance) {
        this.idCaballero = id; // ← RENOMBRADO
        this.nombre = nombre;
        this.lance = lance;
    }

    public String getNombre() {
        return nombre;
    }

    public int getIdCaballero() { // ← MÉTODO RENOMBRADO
        return idCaballero;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // Si está herido, recuperarse primero
                if (herido) {
                    recuperarseDeHerida();
                    continue;
                }

                elegirAccionAleatoria();
            }
        } catch (InterruptedException e) {
            System.err.println("[Caballero " + nombre + "] Interrumpido: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Elige aleatoriamente: Vigilancia (50%) o Hablar con Lance (50%)
     */
    private void elegirAccionAleatoria() throws InterruptedException {
        if (random.nextBoolean()) {
            realizarVigilancia();
        } else {
            intentarHablarConLance();
        }
    }

    /**
     * Realiza labores de vigilancia
     * Duración: 6 segundos
     * Lugares: Portón Norte, muralla, torres
     */
    private void realizarVigilancia() throws InterruptedException {
        int lugar = random.nextInt(3);
        String lugarNombre;

        switch (lugar) {
            case 0:
                lugarNombre = "Portón Norte";
                break;
            case 1:
                lugarNombre = "muralla este";
                break;
            case 2:
                lugarNombre = "torres de vigilancia";
                break;
            default:
                lugarNombre = "perímetro";
        }

        System.out.println("[Caballero " + nombre + "] Vigila: " + lugarNombre);
        Thread.sleep(6000);
    }

    /**
     * Intenta hablar con Lance
     * Timeout: 25 segundos (REQ RF-04)
     * Probabilidad 25% de decir ofensa (lleva a duelo)
     */
    private void intentarHablarConLance() throws InterruptedException {
        System.out.println("[Caballero " + nombre + "] Quiere hablar con Lance");

        boolean atendido = lance.solicitarConversacion(this, 25000);

        if (atendido) {
            // 25% probabilidad de ofensa, 75% confidencia
            boolean esOfensa = (random.nextInt(100) < 25);

            if (esOfensa) {
                System.out.println("[Caballero " + nombre + "] Comete el error de ofender a Elisabetha...");
            } else {
                System.out.println("[Caballero " + nombre + "] Comparte confidencia con Lance");
            }

            lance.recibirMensaje(this, esOfensa);

        } else {
            System.out.println("[Caballero " + nombre + "] Timeout - Lance estaba ocupado");
        }
    }

    /**
     * Lance reta a este caballero a duelo
     * Se ejecuta cuando el caballero ofende a Elisabetha
     */
    public void serRetadoADuelo() {
        System.out.println("[Caballero " + nombre + "] Acepta el duelo con Lance");

        try {
            // Lance ejecuta el duelo desde su hilo
            LanceHilo hiloLance = obtenerHiloLance();
            if (hiloLance != null) {
                hiloLance.realizarDuelo(this);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Recibe herida en duelo
     * Debe recuperarse 30 segundos (REQ RF-15)
     */
    public void recibirHerida() {
        herido = true;
    }

    /**
     * Se recupera de la herida
     */
    private void recuperarseDeHerida() throws InterruptedException {
        System.out.println("[Caballero " + nombre + "] Recuperándose de herida (30s)...");
        Thread.sleep(30000);
        herido = false;
        System.out.println("[Caballero " + nombre + "] Se ha recuperado completamente");
    }

    /**
     * Método auxiliar para obtener referencia al hilo de Lance
     * (simplificación - en producción usar mejor patrón)
     */
    private LanceHilo obtenerHiloLance() {
        // Buscar en todos los hilos activos
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            if (t instanceof LanceHilo) {
                return (LanceHilo) t;
            }
        }
        return null;
    }
}