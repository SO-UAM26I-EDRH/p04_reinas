import java.util.Arrays;
import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * Clase Reina que implementa la solucion al problema de las n-reinas utilizando backtracking.
 */
public class Reina {

    // Lista enlazada para almacenar los diferentes estados del tablero durante la busqueda de soluciones.
    private LinkedList<Tablero> L = new LinkedList<Tablero>();

    /**
     * Constructor por defecto de la clase Reina.
     */
    public Reina() {
        // Inicializacion vacia.
    }

    /**
     * Constructor que inicializa la lista con un tablero inicial.
     * 
     * @param t Tablero inicial con el que se comienza la solucion.
     */
    public Reina(Tablero t) {
        L.add(t);
    }

    /**
     * Verifica si una reina en la columna especificada seria comida por otra reina
     * ya colocada en el tablero.
     * 
     * @param col     Columna donde se intenta colocar la reina.
     * @param tablero El estado actual del tablero.
     * @return true si la reina seria comida, false en caso contrario.
     */
    boolean esComida(int col, Tablero tablero) {
        boolean comida = true; // Inicialmente asumimos que la reina seria comida.
        int i, j = 0;
        int reng = tablero.getRenglon(); // Obtener el renglon actual del tablero.
        i = reng - 1;
        int[] tab = tablero.getTablero(); // Obtener el arreglo que representa el tablero.

        // Verificar si hay una reina en la misma columna en filas anteriores.
        while ((i >= 0) && (tab[i] != col)) {
            i--;
        }

        if (i < 0) {
            // Verificar la diagonal izquierda hacia arriba.
            i = reng - 1;
            j = col - 1;
            while ((i >= 0) && (j >= 0) && (tab[i] != j)) {
                i--;
                j--;
            }

            if ((i < 0) || (j < 0)) {
                // Verificar la diagonal derecha hacia arriba.
                i = reng - 1;
                j = col + 1;
                while ((i >= 0) && (j < Tablero.TAM) && (tab[i] != j)) {
                    i--;
                    j++;
                }

                if ((i < 0) || (j >= Tablero.TAM)) {
                    comida = false; // Si no hay ninguna amenaza, la reina no seria comida.
                }
            }
        }

        return comida;
    }

    /**
     * Calcula el numero de soluciones posibles para el problema de las n-reinas.
     * 
     * @return El numero de soluciones encontradas.
     */
    int calcularReinas() {
        int num_sol = 0; // Contador para el numero de soluciones encontradas.
        Tablero elem;
        Tablero nuevo;
        int r;
        int[] tab;

        try {
            // Mientras haya tableros en la lista, seguir procesando.
            while ((elem = L.removeLast()) != null) {
                r = elem.getRenglon(); // Obtener el renglon actual.
                tab = elem.getTablero(); // Obtener el estado actual del tablero.

                // Si el tablero no esta completo, intentar colocar una reina en cada columna.
                if (r < Tablero.TAM) {
                    for (int col = 0; col < Tablero.TAM; col++) {
                        if (!esComida(col, elem)) { // Si no hay amenazas, colocar la reina.
                            tab[r] = col; // Colocar la reina en la columna actual.
                            nuevo = new Tablero(tab.clone(), r + 1); // Crear un nuevo tablero con esta colocacion.
                            tab[r] = -1; // Restaurar el tablero original.
                            L.add(nuevo); // Agregar el nuevo tablero a la lista.
                        }
                    }
                } else {
                    // Si el tablero esta completo y valido, incrementa el contador de soluciones.
                    num_sol += 1;
                }
            }
        } catch (NoSuchElementException e) {
            // Capturar la excepcion si la lista esta vacia, finalizando la busqueda.
        }

        return num_sol;
    }

    /**
     * Metodo principal para ejecutar el programa.
     * 
     * @param n Dimension del tablero (n x n).
     */
    public static void main(String[] args) {
    
        Tablero init = new Tablero(); // Inicializar el tablero.
        int totalSoluciones;
        long inicio, fin;
        double tiempoSegundos;
        Reina reinas = new Reina(init); // Crear la instancia de Reina con el tablero inicial.

        inicio = System.nanoTime();;
        totalSoluciones = reinas.calcularReinas(); // Calcular las soluciones.


        fin = System.nanoTime();
        tiempoSegundos = (fin - inicio) / 1_000_000_000.0;

        System.out.println("Tablero: " + Tablero.TAM);
        System.out.println("Soluciones totales: " + totalSoluciones);
        System.out.println("Tiempo: " + tiempoSegundos + " segundos");        
        
        
        
        
    }
}

