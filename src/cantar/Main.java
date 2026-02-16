package cantar;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinador principal del Cantar de La Chispa
 * Patrón: Similar a SupervisorMain (Supervisor) + Main (Colmena)
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║                                                           ║");
        System.out.println("║        EL CANTAR DE LA CHISPA - LA LEYENDA DE ROEDALIA   ║");
        System.out.println("║                                                           ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println();

        try {
            // ========== FASE 1: CREAR DATOS COMPARTIDOS ==========
            System.out.println("=== FASE 1: Inicializando personajes principales ===");
            Elisabetha datosElisabetha = new Elisabetha();
            Lance datosLance = new Lance();
            System.out.println();

            Thread.sleep(1000);

            // ========== FASE 2: ARRANCAR SERVIDORES (LUGARES) ==========
            System.out.println("=== FASE 2: Activando lugares del reino ===");

            TabernaServidor taberna = new TabernaServidor();
            taberna.start();
            System.out.println("[Taberna] 'El Descanso del Guerrero' abierta en puerto 5003");

            MercadoServidor mercado = new MercadoServidor();
            mercado.start();
            System.out.println("[Mercado] Mercado de Roedalia abierto en puerto 5001");

            PortonServidor porton = new PortonServidor();
            porton.start();
            System.out.println("[Portón Norte] Puesto de guardia activo en puerto 5002");
            System.out.println();

            Thread.sleep(2000); // Dar tiempo a que servidores arranquen

            // ========== FASE 3: CREAR PERSONAJES SECUNDARIOS ==========
            System.out.println("=== FASE 3: Despertando personajes del reino ===");

            // Damas del Lazo (4)
            String[] nombresDamas = {"Beatriz", "Catalina", "Diana", "Florencia"};
            List<DamaHilo> damas = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                DamaHilo dama = new DamaHilo(i + 1, nombresDamas[i], datosElisabetha);
                damas.add(dama);
                dama.start();
                System.out.println("[Dama] " + nombresDamas[i] + " lista");
            }

            // Caballeros del Portón (4)
            String[] nombresCaballeros = {"Rodrigo", "Fernando", "Gonzalo", "Hernán"};
            List<CaballeroHilo> caballeros = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                CaballeroHilo caballero = new CaballeroHilo(i + 1, nombresCaballeros[i], datosLance);
                caballeros.add(caballero);
                caballero.start();
                System.out.println("[Caballero] " + nombresCaballeros[i] + " listo");
            }

            // Alquimistas (2)
            String[] nombresAlquimistas = {"Merlín", "Gandalf"};
            List<AlquimistaHilo> alquimistas = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                AlquimistaHilo alquimista = new AlquimistaHilo(i + 1, nombresAlquimistas[i],
                        datosElisabetha, datosLance);
                alquimistas.add(alquimista);
                alquimista.start();
                System.out.println("[Alquimista] " + nombresAlquimistas[i] + " listo");
            }
            System.out.println();

            Thread.sleep(2000);

            // ========== FASE 4: ARRANCAR PROTAGONISTAS ==========
            System.out.println("=== FASE 4: Iniciando la leyenda ===");

            ElisabethaHilo hiloElisabetha = new ElisabethaHilo(datosElisabetha);
            hiloElisabetha.start();
            System.out.println("[Elisabetha] La princesa comienza su día");

            Thread.sleep(500);

            LanceHilo hiloLance = new LanceHilo(datosLance);
            hiloLance.start();
            System.out.println("[Lance] El caballero inicia su guardia");
            System.out.println();

            Thread.sleep(2000);

            // ========== FASE 5: MONITOREAR VICTORIA ==========
            System.out.println("=== FASE 5: El destino se teje en los hilos del tiempo ===");
            System.out.println();

            boolean victoria = false;
            while (!victoria) {
                Thread.sleep(5000); // Revisar cada 5 segundos

                int chispaE = datosElisabetha.getNivelChispa();
                int chispaL = datosLance.getNivelChispa();

                System.out.println("--- ESTADO: Elisabetha(" + chispaE + ") | Lance(" + chispaL + ") ---");

                if (chispaE >= 100 && chispaL >= 100) {
                    victoria = true;
                }
            }

            // ========== FASE 6: FINAL FELIZ ==========
            System.out.println();
            System.out.println("╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║                                                           ║");
            System.out.println("║              ¡LA CHISPA ADECUADA HA TRIUNFADO!            ║");
            System.out.println("║                                                           ║");
            System.out.println("║   Elisabetha y Lance se encuentran con chispa perfecta    ║");
            System.out.println("║                                                           ║");
            System.out.println("║         Podrán ser felices y comer perdices...            ║");
            System.out.println("║                                                           ║");
            System.out.println("╚═══════════════════════════════════════════════════════════╝");

            // Detener todos los hilos
            Thread.sleep(3000);
            System.out.println();
            System.out.println("=== FIN DE LA SIMULACIÓN ===");
            System.exit(0);

        } catch (InterruptedException e) {
            System.err.println("Error en el coordinador: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}