import java.util.concurrent.atomic.AtomicInteger;
import java.util.LinkedList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Version paralela de n-reinas con:
 * - Runnable
 * - lista compartida
 * - contador de trabajo pendiente
 */
public class ReinaManual {

    	/**
     	* Lista compartida entre todos los hilos.
     	* Se usa como pila de estados pendientes.
     	*/
    	private final LinkedList<Tablero> listaCompartida =
            new LinkedList<>();

    	/**
     	* Candado que protege el acceso a listaCompartida.
     	*/
    	private final ReentrantLock lock = new ReentrantLock();

    	/**
     	* Condicion asociada al lock para que los hilos esperen
     	* cuando no hay trabajo disponible.
     	*/
    	private final Condition hayTrabajo = lock.newCondition();

    	/**
     	* Contador de estados pendientes de procesar.
    	*
     	* La idea es:
     	* - cuando se agrega un tablero nuevo, se incrementa
     	* - cuando un tablero termina de procesarse, se decrementa
     	*
     	* Cuando llega a cero, ya no queda trabajo en todo el sistema.
     	*/
    	private final AtomicInteger pendientes = new AtomicInteger(0);

    	/**
     	* Contador global de soluciones.
     	*/
    	private final AtomicInteger soluciones = new AtomicInteger(0);

    	/**
     	* Verifica si una reina en la columna especificada seria comida
     	* por otra reina ya colocada en el tablero.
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
     	* Agrega un tablero a la lista compartida y aumenta el contador
     	* de trabajo pendiente.
     	*/
    	void agregarTrabajo(Tablero t) {
    		lock.lock();
		// Seccion critica
		try {
            		listaCompartida.addLast(t);
            		pendientes.incrementAndGet();
            		hayTrabajo.signal();
			// signal() despierta a algun hilo suspendido para adquerir el lock
        	} finally {
            	lock.unlock();
        	}
    	}

    	/**
     	* Trabajador que toma tableros de la lista compartida.
     	*/
    	class Trabajador implements Runnable {

        	@Override
        	public void run() {

            		while (true) {

                		Tablero elem;
				
				//1. se revisa si lista compartida esta vacia y hay pendientes
                		lock.lock();
                		try {
                    			while (listaCompartida.isEmpty() && pendientes.get() > 0) {
                        			try {
							// Mientras haya pendientes, await(), se suspende el hilo
                            				hayTrabajo.await();
                        			} catch (InterruptedException e) {
                            				Thread.currentThread().interrupt();
                            				return;
                        			}
                    			}
					// 2. Si ya no hay pendientes y la lista esta vacia, ya no hay trabajo
                    			if (listaCompartida.isEmpty() && pendientes.get() == 0) {
                        			break;
                    			}
					//Si la lista no esta vacia, el hilo toma el ultimo tablero
                    			elem = listaCompartida.pollLast();
                		} finally {
                    			lock.unlock();
                		}
				// Fin seccion critica
				
				//Empieza seccion de procesamiento de tablero
                		if (elem == null) {
                    			continue;
                		}

                		int r = elem.getRenglon();
                		int[] tab = elem.getTablero();

                		if (r < Tablero.TAM) {
                    			for (int col = 0; col < Tablero.TAM; col++) {
                        			if (!esComida(col, elem)) {
                            				tab[r] = col;
                            				Tablero nuevo = new Tablero(tab.clone(), r + 1);
                            				tab[r] = -1;
                            				agregarTrabajo(nuevo);
                        			}
                    			}
                		} else {
                    			soluciones.incrementAndGet();
                		}
                		// Este tablero ya fue completamente procesado.
                		int restantes = pendientes.decrementAndGet();
				
				// 4. Se abre seccion critica para despertar a los hilos restantes suspendidos
				// Estos hilos entrar al while, verifican que la lista esta vacia y que no hay pendientes, 
				// entonces terminan con break. 
                		if (restantes == 0) {
                    			lock.lock();
                    			try {
                        			hayTrabajo.signalAll();
                    			} finally {
                        			lock.unlock();
                    			}
                		}
            		}
        	}
	}

    	/**
     	* Inicializa la lista compartida con los tableros del primer renglon
     	* y lanza los hilos trabajadores.
     	*/
    	int calcularReinasParaleloCompartido() throws InterruptedException {

        	// En lugar de meter solo un tablero vacio, repartimos el primer renglon
        	// como estados iniciales.
        	for (int col = 0; col < Tablero.TAM; col++) {
            		int[] tab = new int[Tablero.TAM];
            		for (int i = 0; i < Tablero.TAM; i++) {
                		tab[i] = -1;
            		}
            		tab[0] = col;
            		agregarTrabajo(new Tablero(tab, 1));
        	}

        	int numHilos = Math.min(
                	Runtime.getRuntime().availableProcessors(),
                	Tablero.TAM
        	);

        	Thread[] hilos = new Thread[numHilos];

        	for (int i = 0; i < numHilos; i++) {
            		hilos[i] = new Thread(new Trabajador(), "Hilo-" + i);
            		hilos[i].start();
        	}

        	for (int i = 0; i < numHilos; i++) {
            		hilos[i].join();
        	}

        	return soluciones.get();
    	}

    	public static void main(String[] args) throws InterruptedException {
        	ReinaManual reinas = new ReinaManual();

        	long inicio = System.nanoTime();
        	int total = reinas.calcularReinasParaleloCompartido();
        	long fin = System.nanoTime();

        	double tiempo = (fin - inicio) / 1_000_000_000.0;

        	System.out.println("Tablero: " + Tablero.TAM);
        	System.out.println("Soluciones: " + total);
        	System.out.println("Tiempo: " + tiempo + " segundos");
    	}
}
