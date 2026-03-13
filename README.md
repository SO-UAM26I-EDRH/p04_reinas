
# Problema de las N-Reinas en Java (Versiones Secuencial y Paralelas)

Este repositorio contiene diferentes implementaciones del problema clásico de las **N‑reinas**, con el objetivo de comparar **distintas estrategias de paralelización en Java**.

El problema consiste en colocar **N reinas en un tablero de ajedrez de tamaño N×N** de forma que ninguna reina ataque a otra. Esto implica que no puede haber dos reinas en:

- la misma fila
- la misma columna
- la misma diagonal

La solución se obtiene mediante **backtracking**, generando y explorando configuraciones posibles del tablero.

El objetivo de este proyecto es **comparar diferentes modelos de programación en Java**:

- secuencial
- hilos con `Runnable`
- estructuras de datos concurrentes
- `parallelStream()`

La intención principal es **didáctica**, para estudiar distintos enfoques de concurrencia.

---

# Estructura del proyecto

El proyecto contiene los siguientes archivos:

```
Reina.java
ReinaCompartida.java
ReinaParalela.java
ReinaStreams.java
Tablero.java
```

## 1. Reina.java

Implementación **secuencial** del problema.

Características:

- utiliza **backtracking**
- emplea una **LinkedList como pila de estados**
- explora todas las configuraciones posibles del tablero
- sirve como **referencia base** para comparar las versiones paralelas

Algoritmo general:

1. Se coloca una reina por fila.
2. Se verifica si la posición es válida.
3. Si es válida, se genera un nuevo estado del tablero.
4. Se continúa hasta completar el tablero.
5. Cada tablero completo representa una solución.

---

## 2. ReinaParalela.java

Implementación paralela utilizando **hilos (`Runnable`)**.

Estrategia:

- Se crean **tantos hilos como procesadores disponibles**.
- El trabajo se divide **repartiendo las columnas del primer renglón**.
- Cada hilo resuelve de forma secuencial el resto del tablero.

Ejemplo conceptual para un tablero de tamaño 8 con 4 hilos:

```
Hilo 0 → columnas 0,4
Hilo 1 → columnas 1,5
Hilo 2 → columnas 2,6
Hilo 3 → columnas 3,7
```

Cada hilo calcula el número de soluciones de su subconjunto y luego se **suman los resultados**.

Ventajas:

- paralelismo simple
- no se comparten estructuras de datos
- evita sincronización compleja

---

## 3. ReinaStreams.java

Implementación usando **Streams paralelos de Java**.

La paralelización se realiza mediante:

```java
IntStream.range(0, Tablero.TAM)
        .parallel()
        .map(this::resolverPrimeraColumna)
        .sum();
```

Idea:

1. Se generan todas las columnas del primer renglón.
2. Cada columna se convierte en un subproblema.
3. Los subproblemas se ejecutan en paralelo mediante `parallel()`.
4. Los resultados se suman con `sum()`.

Este enfoque muestra el modelo de **paralelismo declarativo** de Java.

---

## 4. ReinaCompartida.java

Implementación paralela utilizando:

- **hilos (`Runnable`)**
- **estructura de datos concurrente compartida**

En este caso todos los hilos trabajan sobre una **cola compartida de estados del tablero**.

Se utilizan estructuras de `java.util.concurrent` como:

- `ConcurrentLinkedDeque`
- `AtomicInteger`

Funcionamiento:

1. Los tableros pendientes se almacenan en una cola compartida.
2. Cada hilo toma un tablero disponible.
3. Genera nuevos tableros posibles.
4. Los vuelve a insertar en la cola.
5. Cuando no quedan tableros pendientes, el algoritmo termina.

Este enfoque muestra un modelo de **reparto dinámico del trabajo**.

---

## 5. Tablero.java

Clase que representa el **estado de un tablero parcial**.

Contiene:

- un arreglo con las posiciones de las reinas
- el renglón actual que se está procesando
- utilidades para clonar el estado del tablero

Cada posición del arreglo representa:

```
tab[i] = columna donde está la reina en el renglón i
```

Ejemplo:

```
[0, 4, 7, 5, 2, 6, 1, 3]
```

Representa una solución válida para el tablero 8×8.

---

# Comparación de enfoques

| Implementación | Tipo de paralelismo | Característica |
|---|---|---|
| Reina | Secuencial | Base de referencia |
| ReinaParalela | Hilos con Runnable | División estática del primer renglón |
| ReinaStreams | Streams paralelos | Paralelismo declarativo |
| ReinaCompartida | Cola concurrente | Reparto dinámico de trabajo |

---

# Compilación

Desde la carpeta del proyecto:

```
javac *.java
```

---

# Ejecución

Ejemplo de ejecución:

```
java Reina
java ReinaParalela
java ReinaStreams
java ReinaCompartida
```

Cada programa imprimirá:

- tamaño del tablero
- número de soluciones
- tiempo de ejecución

---

# Objetivo académico

Este proyecto permite estudiar:

- backtracking
- paralelismo en Java
- programación con hilos
- colecciones concurrentes
- streams paralelos
- comparación de modelos de concurrencia

También permite analizar:

- balance de carga
- overhead de paralelización
- diferencias entre paralelismo manual y declarativo

---

# Posibles extensiones

Algunas mejoras posibles para el proyecto:

- medir **speedup**
- comparar tiempos con distintos tamaños de tablero
- usar **ForkJoinPool**
- implementar **work stealing**
- paralelizar más niveles del árbol de búsqueda

---

# Autor

Proyecto desarrollado con fines **académicos y didácticos** para explorar distintas técnicas de **programación concurrente en Java**.
