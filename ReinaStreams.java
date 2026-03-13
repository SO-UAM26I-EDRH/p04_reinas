import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * Clase ReinaStreams que implementa la solucion al problema de las n-reinas
 * utilizando backtracking y paralelizacion con parallel streams.
 */
public class ReinaStreams {

    /**
     * Constructor por defecto.
     */
    public ReinaStreams() {
    }

    /**
     * Verifica si una reina en la columna especificada seria comida
     * por otra reina ya colocada en el tablero.
     *
     * @param col columna donde se intenta colocar la reina
     * @param tablero estado actual del tablero
     * @return true si la reina seria comida, false en caso contrario
     */
    boolean esComida(int col, Tablero tablero) {
        boolean comida = true;
        int i, j = 0;
        int reng = tablero.getRenglon();
        i = reng - 1;
        int[] tab = tablero.getTablero();

        while ((i >= 0) && (tab[i] != col)) {
            i--;
        }

        if (i < 0) {
            i = reng - 1;
            j = col - 1;
            while ((i >= 0) && (j >= 0) && (tab[i] != j)) {
                i--;
                j--;
            }

            if ((i < 0) || (j < 0)) {
                i = reng - 1;
                j = col + 1;
                while ((i >= 0) && (j < Tablero.TAM) && (tab[i] != j)) {
                    i--;
                    j++;
                }

                if ((i < 0) || (j >= Tablero.TAM)) {
                    comida = false;
                }
            }
        }

        return comida;
    }

    /**
     * Resuelve secuencialmente el problema a partir de un tablero inicial.
     *
     * @param inicial tablero inicial
     * @return numero de soluciones encontradas desde ese estado
     */
    int calcularDesde(Tablero inicial) {
        int numSol = 0;
        LinkedList<Tablero> lista = new LinkedList<Tablero>();
        Tablero elem;
        Tablero nuevo;
        int r;
        int[] tab;

        lista.add(inicial);

        try {
            while ((elem = lista.removeLast()) != null) {
                r = elem.getRenglon();
                tab = elem.getTablero();

                if (r < Tablero.TAM) {
                    for (int col = 0; col < Tablero.TAM; col++) {
                        if (!esComida(col, elem)) {
                            tab[r] = col;
                            nuevo = new Tablero(tab.clone(), r + 1);
                            tab[r] = -1;
                            lista.add(nuevo);
                        }
                    }
                } else {
                    numSol += 1;
                }
            }
        } catch (NoSuchElementException e) {
            // La lista se vacio y termina la exploracion de este subproblema.
        }

        return numSol;
    }

    /**
     * Resuelve el subproblema donde la reina del primer renglon
     * se coloca en una columna especifica.
     *
     * @param col columna fija del primer renglon
     * @return numero de soluciones para ese subproblema
     */
    int resolverPrimeraColumna(int col) {
        int[] tab = new int[Tablero.TAM];

        for (int i = 0; i < Tablero.TAM; i++) {
            tab[i] = -1;
        }

        tab[0] = col;

        Tablero inicial = new Tablero(tab, 1);
        return calcularDesde(inicial);
    }

    /**
     * Version paralela usando parallel streams.
     *
     * @return numero total de soluciones
     */
    int calcularReinasParallelStream() {
        return IntStream.range(0, Tablero.TAM)
                .parallel()
                .map(this::resolverPrimeraColumna)
                .sum();
    }

    /**
     * Metodo principal.
     *
     * @param args argumentos de linea de comandos
     */
    public static void main(String[] args) {
        ReinaStreams reinas = new ReinaStreams();

        long inicio = System.nanoTime();
        int soluciones = reinas.calcularReinasParallelStream();
        long fin = System.nanoTime();

        double tiempoSegundos = (fin - inicio) / 1_000_000_000.0;

        System.out.println("Tablero: " + Tablero.TAM);
        System.out.println("Soluciones: " + soluciones);
        System.out.println("Tiempo: " + tiempoSegundos + " segundos");
    }
}
