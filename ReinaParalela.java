import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * Version paralela del problema de las n-reinas usando Runnable.
 * 
 * La paralelizacion se realiza repartiendo las posibles columnas
 * del primer renglon entre los hilos disponibles.
 */
public class ReinaParalela {

    /**
     * Clase trabajadora que resuelve un subconjunto del problema.
     * Cada hilo recibe ciertas columnas del primer renglon y explora
     * todas las soluciones derivadas de esas columnas.
     */
    static class TrabajadorReinas implements Runnable {

        private final int idHilo;
        private final int totalHilos;
        private int soluciones;

        /**
         * Constructor del trabajador.
         * 
         * @param idHilo identificador del hilo
         * @param totalHilos numero total de hilos
         */
        public TrabajadorReinas(int idHilo, int totalHilos) {
            this.idHilo = idHilo;
            this.totalHilos = totalHilos;
            this.soluciones = 0;
        }

        /**
         * Devuelve el numero de soluciones encontradas por este hilo.
         * 
         * @return numero de soluciones parciales
         */
        public int getSoluciones() {
            return soluciones;
        }

        /**
         * Verifica si una reina colocada en la columna indicada seria atacada
         * por alguna reina previamente colocada.
         * 
         * @param col columna candidata
         * @param tablero estado actual del tablero
         * @return true si la reina seria comida, false en caso contrario
         */
        private boolean esComida(int col, Tablero tablero) {
            int reng = tablero.getRenglon();
            int[] tab = tablero.getTablero();

            for (int i = 0; i < reng; i++) {
                // Misma columna
                if (tab[i] == col) {
                    return true;
                }

                // Misma diagonal
                if (Math.abs(i - reng) == Math.abs(tab[i] - col)) {
                    return true;
                }
            }

            return false;
        }

        /**
         * Resuelve secuencialmente todas las configuraciones derivadas
         * de una asignacion inicial del primer renglon.
         * 
         * @param tableroInicial tablero con la primera reina ya colocada
         * @return numero de soluciones encontradas a partir de ese tablero
         */
        private int calcularDesde(Tablero tableroInicial) {
            int numSol = 0;
            LinkedList<Tablero> pila = new LinkedList<>();
            pila.add(tableroInicial);

            try {
                while (true) {
                    Tablero elem = pila.removeLast();
                    int r = elem.getRenglon();
                    int[] tab = elem.getTablero();

                    if (r < Tablero.TAM) {
                        for (int col = 0; col < Tablero.TAM; col++) {
                            if (!esComida(col, elem)) {
                                tab[r] = col;
                                Tablero nuevo = new Tablero(tab.clone(), r + 1);
                                tab[r] = -1;
                                pila.add(nuevo);
                            }
                        }
                    } else {
                        numSol++;
                    }
                }
            } catch (NoSuchElementException e) {
                // La pila se vacio: terminamos la busqueda de este subproblema.
            }

            return numSol;
        }

        /**
         * Metodo principal del hilo.
         * 
         * Cada hilo toma un subconjunto de columnas del primer renglon:
         * idHilo, idHilo + totalHilos, idHilo + 2*totalHilos, ...
         */
        @Override
        public void run() {
            int totalLocal = 0;

            for (int col = idHilo; col < Tablero.TAM; col += totalHilos) {
                int[] tableroBase = new int[Tablero.TAM];

                for (int i = 0; i < Tablero.TAM; i++) {
                    tableroBase[i] = -1;
                }

                tableroBase[0] = col;

                Tablero inicial = new Tablero(tableroBase, 1);
                totalLocal += calcularDesde(inicial);
            }

            soluciones = totalLocal;
        }
    }

    /**
     * Metodo principal.
     * 
     * Crea tantos hilos como procesadores disponibles y reparte el
     * primer renglon entre ellos.
     */
    public static void main(String[] args) throws InterruptedException {

        int procesadores = Runtime.getRuntime().availableProcessors();
        int numHilos = Math.min(procesadores, Tablero.TAM);

        Thread[] hilos = new Thread[numHilos];
        TrabajadorReinas[] trabajadores = new TrabajadorReinas[numHilos];

        long inicio = System.nanoTime();

        for (int i = 0; i < numHilos; i++) {
            trabajadores[i] = new TrabajadorReinas(i, numHilos);
            hilos[i] = new Thread(trabajadores[i], "Hilo-Reinas-" + i);
            hilos[i].start();
        }

        int totalSoluciones = 0;

        for (int i = 0; i < numHilos; i++) {
            hilos[i].join();
            totalSoluciones += trabajadores[i].getSoluciones();
        }

        long fin = System.nanoTime();
        double tiempoSegundos = (fin - inicio) / 1_000_000_000.0;

        System.out.println("Tablero: " + Tablero.TAM);
        System.out.println("Procesadores disponibles: " + procesadores);
        System.out.println("Hilos utilizados: " + numHilos);
        System.out.println("Soluciones totales: " + totalSoluciones);
        System.out.println("Tiempo: " + tiempoSegundos + " segundos");
    }
}
