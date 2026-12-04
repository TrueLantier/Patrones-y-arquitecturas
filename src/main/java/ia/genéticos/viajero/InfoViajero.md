Hay varias estrategias de selección en los algoritmos genéticos. De hecho, es una de las partes que más merece la pena experimentar, porque el método de selección influye directamente en la presión selectiva, la diversidad genética y la velocidad de convergencia.

Te voy a presentar cinco alternativas a la ruleta, con sus ventajas, inconvenientes y código Java. Después construiremos otro algoritmo genético con una representación completamente diferente: en lugar de buscar un número mediante bits, resolveremos un problema de optimización de rutas.

# **1. Métodos de selección**

Primero, una idea que debes tener clara:

La selección no genera hijos ni modifica cromosomas. Su única responsabilidad es escoger individuos que actuarán como padres.

Por tanto, podemos cambiar el método de selección sin modificar necesariamente el cruce, la mutación o la representación de los individuos.

## **1.1. Selección por torneo (Tournament Selection)**

Mi recomendación para empezar

Es uno de los métodos más sencillos de implementar.

Su funcionamiento:

1. Escogemos aleatoriamente K individuos de la población.
2. Comparamos sus aptitudes.
3. Seleccionamos al mejor.
4. Repetimos el proceso cuando necesitemos otro padre.

Por ejemplo, tenemos esta población:

| Individuo | Fitness |
| --------- | ------- |
| A         | 50      |
| B         | 120     |
| C         | 300     |
| D         | 450     |
| E         | 700     |

Supongamos que el tamaño del torneo es 3 y seleccionamos aleatoriamente:

```
A → fitness 50
C → fitness 300
E → fitness 700
```

El ganador será E.

No importa que D tenga un fitness de 450. No participó en ese torneo.

**Implementación Java:**

```
private Individual tournamentSelection(int tournamentSize) {

    Individual winner = null;

    for (int i = 0; i < tournamentSize; i++) {

        Individual candidate =
                population.get(random.nextInt(population.size()));

        if (winner == null ||
                candidate.fitness() > winner.fitness()) {

            winner = candidate;
        }
    }

    return winner;
}
```

Un detalle importante: un mismo individuo puede ser seleccionado varias veces dentro de un torneo. Esto se conoce como selección con reemplazo.

**Ventajas:**

- Muy sencillo de implementar.
- No necesita calcular probabilidades.
- No depende de que el fitness sea positivo.
- Puedes controlar la presión selectiva modificando el tamaño del torneo.

**Desventajas:**

- Un torneo demasiado grande favorece excesivamente a los mejores.
- Un torneo pequeño permite que individuos mediocres tengan más oportunidades.

Por ejemplo:

- K = 2: presión selectiva relativamente baja.
- K = 3: presión moderada.
- K = población completa: siempre gana el mejor individuo.

Es un método excelente para experimentar.

## **1.2. Selección por rango (Rank Selection)**

Aquí cambiamos la manera de asignar probabilidades.

En la ruleta tradicional utilizábamos directamente el fitness:

\\[ P(i)=\frac{fitness(i)}{\sum fitness} \\]

El problema es que un individuo con una aptitud extraordinariamente alta puede dominar la selección.

En la selección por rango, primero ordenamos los individuos según su aptitud y después asignamos probabilidades según su posición.

Ejemplo:

| Individuo | Fitness | Rango |
| --------- | ------- | ----- |
| A         | 50      | 1     |
| B         | 120     | 2     |
| C         | 300     | 3     |
| D         | 450     | 4     |
| E         | 700     | 5     |

Podemos utilizar los rangos como pesos:

\\[ P(i)=\frac{rango(i)}{\sum rango} \\]

Así obtenemos:

| Individuo | Probabilidad |
| --------- | ------------ |
| A         | 6.67 %       |
| B         | 13.33 %      |
| C         | 20 %         |
| D         | 26.67 %      |
| E         | 33.33 %      |

Observa algo interesante: aunque E tiene una aptitud 14 veces mayor que A, su probabilidad de selección es solamente cinco veces mayor.

**Implementación Java:**

```
private Individual rankSelection() {

    List<Individual> sorted =
            new ArrayList<>(population);

    sorted.sort(
            Comparator.comparingInt(Individual::fitness)
    );

    int totalRank =
            population.size() * (population.size() + 1) / 2;

    double point = random.nextDouble(totalRank);

    int accumulated = 0;

    for (int i = 0; i < sorted.size(); i++) {

        int rank = i + 1;
        accumulated += rank;

        if (accumulated > point) {
            return sorted.get(i);
        }
    }

    return sorted.get(sorted.size() - 1);
}
```

**Ventajas:**

- Reduce el dominio excesivo de individuos extraordinariamente buenos.
- Funciona con fitness negativos, siempre que podamos ordenar las aptitudes.
- Mantiene una presión selectiva más controlada.

**Desventajas:**

- Pierde información sobre la magnitud real de las diferencias de aptitud.
- Requiere ordenar la población.
- Puede favorecer una evolución más lenta si existen individuos claramente superiores.

## **1.3. Selección por truncamiento (Truncation Selection)**

Este método es bastante directo.

1. Ordenamos la población según su fitness.
2. Nos quedamos con el mejor porcentaje.
3. Elegimos los padres aleatoriamente entre esos individuos.

Supongamos que tenemos 100 individuos y utilizamos un porcentaje de truncamiento del 20 %.

Solo los 20 mejores podrán reproducirse.

```
Población:
100 individuos

Ordenamos:
1, 2, 3, ..., 100

Seleccionables:
1, 2, 3, ..., 20
```

Implementación:

```
private Individual truncationSelection(double percentage) {

    List<Individual> sorted =
            new ArrayList<>(population);

    sorted.sort(
            Comparator.comparingInt(Individual::fitness).reversed()
    );

    int limit = Math.max(
            1,
            (int) Math.ceil(population.size() * percentage)
    );

    return sorted.get(random.nextInt(limit));
}
```

Aquí `percentage` sería, por ejemplo, `0.2`.

**Ventajas:**

- Muy fácil de entender.
- Reduce considerablemente el espacio de selección.
- Puede acelerar la convergencia.

**Desventajas:**

- Los individuos fuera del porcentaje seleccionado no pueden reproducirse.
- Puede reducir la diversidad genética rápidamente.
- Es sensible al porcentaje elegido.

Es un método especialmente interesante para comparar con el torneo.

## **1.4. Selección por estado estacionario (Steady-State Selection)**

Este método introduce una diferencia importante: cambia la manera de construir las generaciones.

Hasta ahora utilizábamos un modelo generacional:

- Creamos una población nueva.
- Sustituimos completamente la anterior.
- Repetimos.

En el modelo de estado estacionario no reemplazamos toda la población simultáneamente.

Por ejemplo:

1. Seleccionamos dos padres.
2. Generamos dos hijos.
3. Evaluamos los hijos.
4. Reemplazamos a dos individuos de la población, normalmente los peores.
5. Repetimos.

Representación:

**Antes**

**A**

**B**

**C**

**D**

**E**

**Después de introducir dos hijos**

**A**

**B**

**H1**

**H2**

**E**

Los individuos B y D fueron reemplazados en este ejemplo.

Este método no es exactamente otro mecanismo de selección de padres: es también una estrategia de reemplazo generacional. Conviene distinguir ambas responsabilidades.

**Ventajas:**

- Permite una evolución gradual.
- No destruye toda la población en cada iteración.
- Puede conservar diversidad si se diseña adecuadamente.

**Desventajas:**

- El reemplazo puede ser más complejo.
- Si se reemplaza siempre a los peores, puede producir convergencia prematura.
- Hay que decidir cuándo y cómo insertar a los descendientes.

## **1.5. Selección aleatoria uniforme (Random Selection)**

Aquí seleccionamos cualquier individuo con la misma probabilidad.

\\[ P(i)=\frac{1}{N} \\]

No importa su fitness.

```
private Individual randomSelection() {
    return population.get(
            random.nextInt(population.size())
    );
}
```

¿Para qué sirve si no considera la calidad?

Es útil como referencia experimental y puede ayudar a mantener diversidad. También sirve para comprobar si realmente la selección está aportando mejoras frente a una reproducción aleatoria.

**Ventajas:**

- Extremadamente sencilla.
- Mantiene oportunidades iguales.
- No depende del fitness.

**Desventajas:**

- No dirige la evolución hacia mejores soluciones.
- Puede desperdiciar muchas generaciones.

# **2. Comparación de los métodos**

Antes de pasar al segundo proyecto, quiero resumir cuándo utilizaría cada uno.

| Método              | Presión selectiva             | Dificultad | Particularidad                      |
| ------------------- | ----------------------------- | ---------- | ----------------------------------- |
| Ruleta              | Depende del fitness           | Baja       | Probabilidad proporcional a aptitud |
| Torneo              | Ajustable con K               | Baja       | Compiten varios individuos          |
| Rango               | Controlada                    | Media      | Utiliza posiciones, no magnitudes   |
| Truncamiento        | Alta                          | Baja       | Solo se reproducen los mejores      |
| Aleatoria           | Nula                          | Muy baja   | Todos tienen igual oportunidad      |
| Estado estacionario | Depende de la selección usada | Media-alta | Reemplaza pocos individuos          |

Una aclaración: los primeros cinco son métodos para elegir padres. El estado estacionario es principalmente una estrategia de evolución y reemplazo de población. No son categorías exactamente equivalentes.

## **¿Cómo los compararía experimentalmente?**

Te recomiendo que no te limites a ejecutar cada método una vez y observar quién gana.

Utiliza:

- El mismo problema.
- La misma población inicial.
- Los mismos parámetros de cruce y mutación.
- Varias ejecuciones con distintas semillas aleatorias.

Registra estas métricas:

| Métrica                    | Qué te permite observar              |
| -------------------------- | ------------------------------------ |
| Mejor fitness              | Calidad de la solución               |
| Fitness promedio           | Calidad general de la población      |
| Generación de convergencia | Velocidad de evolución               |
| Diversidad genética        | Cuánto se diferencian los individuos |
| Tiempo de ejecución        | Coste computacional                  |

Una observación importante: no siempre interesa encontrar la solución óptima lo más rápido posible. Un algoritmo que converge demasiado rápido puede quedarse atrapado en un óptimo local.

# **3. Segundo ejemplo: problema del viajante (TSP)**

Ahora vamos a cambiar completamente el tipo de problema.

Este ejemplo es bastante más interesante porque nos obliga a modificar la representación de los individuos y los operadores genéticos.

Problema clásico de optimización combinatoria

El problema del viajante, conocido como *Traveling Salesman Problem*, consiste en encontrar la ruta más corta que permita visitar una serie de ciudades, pasando exactamente una vez por cada ciudad y regresando al punto de partida.

Imagina que tenemos estas ciudades:

[Traveling Salesperson Problem (TSP), Explained with Examples | Learn Graph Theory](https://images.openai.com/static-rsc-4/ovsXn7b0c_zvj-Fu7NGXBKqp5U3hV8ZXBiuXWiSnch7UHHFQWstCD0k1y-f5u7oCfVSwTNCjfxl72ymYpyxy3thFkRf2jEMf6QrlAl6OHi12xIc7rdDRb06ek92tpp2SK36yX4a1tbU-PIpeB1h2s3a3zdHYRHV6GRlDeDjKn90?purpose=inline)

[learngraphtheory.org](https://learngraphtheory.org/articles/traveling-salesperson-problem.html?utm_source=chatgpt.com)

Queremos encontrar el recorrido de menor distancia.

## **3.1. Representación del individuo**

En el ejemplo anterior utilizábamos cromosomas binarios:

```
10100
```

Pero aquí necesitamos representar rutas.

Podemos utilizar una permutación de números:

```
[0, 3, 1, 4, 2]
```

Esto representa el recorrido:

```
Ciudad 0
   ↓
Ciudad 3
   ↓
Ciudad 1
   ↓
Ciudad 4
   ↓
Ciudad 2
   ↓
Ciudad 0
```

Observa las diferencias:

| Algoritmo anterior     | Nuevo algoritmo                        |
| ---------------------- | -------------------------------------- |
| Cromosoma binario      | Permutación                            |
| Genes 0 y 1            | Genes que representan ciudades         |
| Fitness = x²           | Fitness basado en distancia            |
| Mutación: invertir bit | Mutación: intercambiar ciudades        |
| Cruce de un punto      | Cruce especializado para permutaciones |

**Aquí aparece un concepto fundamental: los operadores genéticos dependen de la representación del problema.**

No podemos utilizar directamente el cruce binario anterior.

¿Por qué?

Imagina que cruzamos:

```
Padre 1: [0, 1, 2, 3, 4]
Padre 2: [4, 3, 2, 1, 0]
```

Un cruce convencional podría producir:

```
Hijo:   [0, 1, 2, 1, 0]
```

Tenemos ciudades repetidas y otras desaparecidas.

Eso no representa una ruta válida.

Necesitamos operadores que respeten las restricciones del problema.

## **3.2. Clase City**

Primero representamos las ciudades mediante sus coordenadas.

Utilizaremos un `record`, que resulta bastante apropiado porque una ciudad solo necesita almacenar dos valores.

```
public record City(double x, double y) {
}
```

La distancia euclidiana entre dos ciudades es:

\\[ d(A,B)=\sqrt{(x_B-x_A)^2+(y_B-y_A)^2} \\]

Implementación:

```
public double distanceTo(City other) {

    double dx = other.x - x;
    double dy = other.y - y;

    return Math.sqrt(dx * dx + dy * dy);
}
```

Puedes incorporar este método directamente al record.

## **3.3. Clase Individual**

Ahora cada individuo representa una ruta.

Su cromosoma será un array de enteros.

```
import java.util.List;

public class Individual {

    private final int[] chromosome;

    public Individual(int[] chromosome) {
        this.chromosome = chromosome.clone();
    }

    public double calculateDistance(List<City> cities) {

        double totalDistance = 0;

        for (int i = 0; i < chromosome.length; i++) {

            City current = cities.get(chromosome[i]);

            City next = cities.get(
                    chromosome[(i + 1) % chromosome.length]
            );

            totalDistance += current.distanceTo(next);
        }

        return totalDistance;
    }

    public int[] getChromosome() {
        return chromosome.clone();
    }

    @Override
    public String toString() {
        return java.util.Arrays.toString(chromosome);
    }
}
```

Hay un detalle interesante:

```
chromosome[(i + 1) % chromosome.length]
```

Cuando llegamos al último elemento, volvemos al primero.

Así cerramos el recorrido y regresamos a la ciudad inicial.

### **¿Qué pasa con el fitness?**

En este problema queremos minimizar distancias.

En el anterior queríamos maximizar \\(x^2\\).

Por tanto, nuestra función de evaluación ya no puede ser simplemente `x * x`.

Podríamos utilizar:

\\[ fitness=\frac{1}{distancia} \\]

De esa forma, una distancia menor produce un fitness mayor.

Sin embargo, para este ejemplo vamos a trabajar directamente con la distancia y seleccionar al individuo con menor distancia.

Esto evita introducir transformaciones innecesarias.

## **3.4. Inicialización de la población**

Necesitamos generar rutas válidas aleatoriamente.

Una ruta válida debe contener todas las ciudades exactamente una vez.

Podemos crear una permutación utilizando Fisher-Yates:

```
private int[] generateRandomRoute() {

    int[] route = new int[cities.size()];

    for (int i = 0; i < route.length; i++) {
        route[i] = i;
    }

    for (int i = route.length - 1; i > 0; i--) {

        int j = random.nextInt(i + 1);

        int temp = route[i];
        route[i] = route[j];
        route[j] = temp;
    }

    return route;
}
```

Esto genera permutaciones sin repetir ciudades.

Ejemplo:

```
[0, 1, 2, 3, 4]
        ↓
[3, 0, 4, 1, 2]
```

Todas las rutas tienen las mismas ciudades, pero en distinto orden.

## **3.5. Selección por torneo**

Vamos a utilizar el método de torneo que vimos anteriormente.

Pero hay una diferencia:

Antes ganaba el individuo con mayor fitness.

Ahora gana el individuo con menor distancia.

```
private Individual tournamentSelection(int tournamentSize) {

    Individual winner = null;

    for (int i = 0; i < tournamentSize; i++) {

        Individual candidate =
                population.get(random.nextInt(population.size()));

        if (winner == null ||
                candidate.calculateDistance(cities) <
                winner.calculateDistance(cities)) {

            winner = candidate;
        }
    }

    return winner;
}
```

Observa que el mecanismo de selección es prácticamente idéntico. Solo cambia el criterio de comparación.

Esto es una buena demostración de que podemos reutilizar un operador con pequeñas adaptaciones según el problema.

## **3.6. Cruce: Order Crossover (OX)**

Aquí llegamos a una parte especialmente interesante.

Utilizaremos un operador llamado *Order Crossover* (OX).

Su objetivo es combinar dos rutas sin generar ciudades duplicadas.

Supongamos:

```
Padre 1: [0, 1, 2, 3, 4, 5, 6, 7]
Padre 2: [4, 6, 1, 5, 7, 2, 0, 3]
```

Elegimos dos puntos de corte, por ejemplo, las posiciones 2 y 4.

Primero copiamos el segmento del padre 1:

```
Hijo:    [_, _, 2, 3, 4, _, _, _]
```

Después recorremos el padre 2 desde la posición posterior al segundo corte, respetando su orden, y vamos insertando las ciudades que todavía no estén en el hijo.

El resultado será:

```
Hijo:    [7, 0, 2, 3, 4, 6, 1, 5]
```

Tenemos:

- Todas las ciudades.
- Ninguna repetida.
- Parte del orden del primer padre.
- Parte del orden relativo del segundo padre.

[Fitness Landscape Analysis and Edge Weighting-Based Optimization of Vehicle Routing Problems](https://images.openai.com/static-rsc-4/tvjk9I5KBCG5lBmcxowmw0iMTy0766lVeu_OWUDx4498ATqlBinTYsshKeVh6SAATNu3dMi0gMKzS4wm8Z8a-3Z4JU-koi8lsLHbvoJYTm_XzIUzMs_BMqUoMnXlfayqeKY5e_WVuKSG-dzxeW1zLMdqRzEyBhuvBKQvrhib9rw?purpose=inline)

[mdpi.com](https://www.mdpi.com/2227-9717/8/11/1363?utm_source=chatgpt.com)

Implementación:

```

private int[] orderCrossover(
        Individual parent1,
        Individual parent2
) {
    int[] p1 = parent1.getChromosome();
    int[] p2 = parent2.getChromosome();

    int size = p1.length;

    int start = random.nextInt(size);
    int end = random.nextInt(size);

    if (start > end) {
        int temp = start;
        start = end;
        end = temp;
    }

    int[] child = new int[size];

    java.util.Arrays.fill(child, -1);

    // Copiar segmento del primer padre.
    for (int i = start; i <= end; i++) {
        child[i] = p1[i];
    }

    // Recorrer el segundo padre desde después del corte.
    int parentIndex = (end + 1) % size;
    int childIndex = (end + 1) % size;

    for (int i = 0; i < size; i++) {

        int gene = p2[parentIndex];

        if (!contains(child, gene)) {

            while (child[childIndex] != -1) {
                childIndex = (childIndex + 1) % size;
            }

            child[childIndex] = gene;

            childIndex = (childIndex + 1) % size;
        }

        parentIndex = (parentIndex + 1) % size;
    }

    return child;
}

private boolean contains(int[] array, int value) {

    for (int element : array) {
        if (element == value) {
            return true;
        }
    }

    return false;
}

```

Este código es más complejo que nuestro cruce binario, pero resuelve un problema diferente.

También es importante que entiendas que OX no es el único operador de cruce para permutaciones. Existen PMX (*Partially Mapped Crossover*) y CX (*Cycle Crossover*), entre otros.

## **3.7. Mutación: intercambio (Swap Mutation)**

En nuestro anterior algoritmo invertíamos un bit.

Aquí intercambiamos dos ciudades de posición.

Por ejemplo:

```
Antes:    [0, 1, 2, 3, 4, 5]

Intercambiamos posiciones 1 y 4.

Después:  [0, 4, 2, 3, 1, 5]
```

Seguimos teniendo una ruta válida.

Implementación:

```
private void mutate(int[] chromosome) {

    if (random.nextDouble() >= mutationRate) {
        return;
    }

    int i = random.nextInt(chromosome.length);
    int j = random.nextInt(chromosome.length);

    int temp = chromosome[i];

    chromosome[i] = chromosome[j];
    chromosome[j] = temp;
}
```

Aquí la probabilidad de mutación se aplica al cromosoma completo, no individualmente a cada gen.

Esta es una diferencia que debes tener presente al comparar los parámetros de ambos algoritmos.

## **3.8. Clase GeneticAlgorithm**

Ahora reunimos todo.

Esta clase coordina la evolución, igual que en el ejercicio anterior, pero utiliza operadores adaptados a permutaciones.

```

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class GeneticAlgorithm {

    private final List<City> cities;
    private final int populationSize;
    private final int generations;
    private final double mutationRate;

    private final int tournamentSize = 3;
    private final Random random = new Random();

    private List<Individual> population;

    public GeneticAlgorithm(
            List<City> cities,
            int populationSize,
            int generations,
            double mutationRate
    ) {
        if (cities.size() < 3 || populationSize < 2 ||
                generations < 1 ||
                mutationRate < 0 || mutationRate > 1) {
            throw new IllegalArgumentException("Invalid parameters");
        }

        this.cities = List.copyOf(cities);
        this.populationSize = populationSize;
        this.generations = generations;
        this.mutationRate = mutationRate;
    }

    private int[] generateRandomRoute() {

        int[] route = new int[cities.size()];

        for (int i = 0; i < route.length; i++) {
            route[i] = i;
        }

        for (int i = route.length - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            int temp = route[i];
            route[i] = route[j];
            route[j] = temp;
        }

        return route;
    }

    private void initializePopulation() {

        population = new ArrayList<>();

        for (int i = 0; i < populationSize; i++) {
            population.add(
                    new Individual(generateRandomRoute())
            );
        }
    }

    private Individual tournamentSelection() {

        Individual winner = null;

        for (int i = 0; i < tournamentSize; i++) {

            Individual candidate =
                    population.get(random.nextInt(population.size()));

            if (winner == null ||
                    candidate.calculateDistance(cities) <
                    winner.calculateDistance(cities)) {

                winner = candidate;
            }
        }

        return winner;
    }

    private int[] orderCrossover(
            Individual parent1,
            Individual parent2
    ) {
        int[] p1 = parent1.getChromosome();
        int[] p2 = parent2.getChromosome();

        int size = p1.length;

        int start = random.nextInt(size);
        int end = random.nextInt(size);

        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }

        int[] child = new int[size];

        java.util.Arrays.fill(child, -1);

        for (int i = start; i <= end; i++) {
            child[i] = p1[i];
        }

        int parentIndex = (end + 1) % size;
        int childIndex = (end + 1) % size;

        for (int i = 0; i < size; i++) {

            int gene = p2[parentIndex];

            if (!contains(child, gene)) {

                while (child[childIndex] != -1) {
                    childIndex = (childIndex + 1) % size;
                }

                child[childIndex] = gene;

                childIndex = (childIndex + 1) % size;
            }

            parentIndex = (parentIndex + 1) % size;
        }

        return child;
    }

    private boolean contains(int[] array, int value) {

        for (int element : array) {
            if (element == value) {
                return true;
            }
        }

        return false;
    }

    private void mutate(int[] chromosome) {

        if (random.nextDouble() >= mutationRate) {
            return;
        }

        int i = random.nextInt(chromosome.length);
        int j = random.nextInt(chromosome.length);

        int temp = chromosome[i];
        chromosome[i] = chromosome[j];
        chromosome[j] = temp;
    }

    private Individual getBestIndividual() {

        return population.stream()
                .min(Comparator.comparingDouble(
                        individual ->
                                individual.calculateDistance(cities)
                ))
                .orElseThrow();
    }

    private void evolve() {

        List<Individual> newPopulation = new ArrayList<>();

        // Elitismo.
        Individual best = getBestIndividual();

        newPopulation.add(
                new Individual(best.getChromosome())
        );

        // Crear descendientes.
        while (newPopulation.size() < populationSize) {

            Individual parent1 = tournamentSelection();
            Individual parent2 = tournamentSelection();

            int[] child = orderCrossover(parent1, parent2);

            mutate(child);

            newPopulation.add(new Individual(child));
        }

        population = newPopulation;
    }

    public Individual run() {

        initializePopulation();

        for (int generation = 0;
             generation < generations;
             generation++) {

            Individual best = getBestIndividual();

            System.out.printf(
                    "Generation %d | Route: %s | Distance: %.2f%n",
                    generation,
                    best,
                    best.calculateDistance(cities)
            );

            evolve();
        }

        return getBestIndividual();
    }
}

```

## **3.9. Clase Main**

Vamos a crear ocho ciudades con coordenadas inventadas.

```

import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<City> cities = List.of(
                new City(0, 0),
                new City(2, 5),
                new City(5, 2),
                new City(8, 3),
                new City(7, 8),
                new City(3, 9),
                new City(1, 7),
                new City(9, 0)
        );

        GeneticAlgorithm algorithm =
                new GeneticAlgorithm(
                        cities,
                        100,
                        500,
                        0.05
                );

        Individual best = algorithm.run();

        System.out.println("\nBest route:");
        System.out.println(best);

        System.out.printf(
                "Total distance: %.2f%n",
                best.calculateDistance(cities)
        );
    }
}

```

Recuerda que necesitas incluir el método `distanceTo()` en nuestro record:

```
public record City(double x, double y) {

    public double distanceTo(City other) {

        double dx = other.x - x;
        double dy = other.y - y;

        return Math.sqrt(dx * dx + dy * dy);
    }
}
```

Una ejecución podría terminar encontrando una ruta como:

```
[0, 1, 5, 6, 4, 3, 7, 2]

Total distance: ...
```

No existe garantía de que sea la ruta óptima. Tampoco debes esperar que todas las ejecuciones encuentren la misma ruta.

# **4. Lo que acabamos de aprender**

Quiero que observes algo que considero especialmente importante para tu formación como programador.

Hemos implementado dos algoritmos genéticos y la estructura general es prácticamente la misma.

**Comparación de las dos implementaciones**

[Genetic Algorithm / Andreas Rau | Observable](https://images.openai.com/static-rsc-4/5NNtyWnnh6sBmkiyhLfR9dy34LBIPrYkNgWuz0z_0vn5ngO0y_uDFee-gTom25SjvYHMp_n7u3hd1qISRn307QkwnncCw6Wzdvu1PA8u-6f6l2dglpbb9O5q0J2w0-YlHAm96yafNDF-TcdIfYWXAkFWaeYsdDn_IvNDTKyZQqE?purpose=inline)

**Maximización matemática**

Representación binaria

- Cromosoma: bits.
- Evaluación: función matemática.
- Cruce: un punto.
- Mutación: invertir bit.
- Selección: ruleta.

[Tutorial - Travelling Saleperson Problems — mlrose 1.3.0 documentation](https://images.openai.com/static-rsc-4/yYIXf-SNsRn_JLIOb97gJ1dFGzsbh2gymdTFtMEMnZsu9047394YDB5yiRPr67dkJAfbxNVMDqiNs_WoCVgAo9HAwasFMCOaxPhBq1aZ1rBS3E5jT3ENqwqAjNAq2pwFuo3tl84HROSDeANHKPmMkbt1ANJ-3G8pQw7--_TaRzk?purpose=inline)

**Problema del viajante**

Representación por permutaciones

- Cromosoma: ciudades.
- Evaluación: distancia.
- Cruce: OX.
- Mutación: intercambio.
- Selección: torneo.

**Componentes que se mantienen**

- Población.
- Evaluación de individuos.
- Selección de padres.
- Reproducción.
- Mutación.
- Reemplazo y elitismo.
- Criterio de terminación.

Esta es la idea que quiero que te lleves: **un algoritmo genético es una estrategia general de búsqueda y optimización, no una implementación fija de cromosomas binarios.**

La representación y los operadores dependen del problema.

# **5. Qué haría después**

Te propongo tres ejercicios, en este orden:

1. **Experimentación:** implementa los cinco métodos de selección que vimos y compáralos utilizando el primer problema.
2. **Nuevos operadores:** implementa PMX y compara sus resultados con OX en el problema del viajante.
3. **Arquitectura:** intenta separar la lógica genética de la representación de los individuos y de la función de evaluación.

El tercer ejercicio es especialmente interesante para tu aprendizaje de Java. Podrías terminar diseñando algo como:

```
interface SelectionStrategy {
    Individual select(...);
}

interface CrossoverStrategy {
    Individual crossover(...);
}

interface MutationStrategy {
    void mutate(...);
}
```

Incluso podrías utilizar genéricos para que el algoritmo no dependa de una clase `Individual` concreta.

No empezaría por ahí todavía: primero quiero que entiendas bien los operadores y sus restricciones.

# **6. Preguntas para comprobar tu comprensión**

Intenta responderlas razonando, no memorizando el código.

1. ¿Por qué el cruce de un punto no es adecuado para representar rutas del viajante?
2. ¿Qué garantiza que el operador OX no genere ciudades repetidas?
3. ¿Por qué podemos utilizar torneo tanto para maximizar como para minimizar?
4. ¿Qué diferencia existe entre aplicar mutación a cada gen con probabilidad del 1 % y aplicar mutación al cromosoma completo con probabilidad del 1 %?
5. ¿Qué ocurriría si utilizáramos un tamaño de torneo igual al tamaño de toda la población?
6. ¿Por qué conservar al mejor individuo no garantiza que la diversidad genética se mantenga?
7. ¿Qué ventajas tendría separar `SelectionStrategy`, `CrossoverStrategy` y `MutationStrategy` mediante interfaces?

**Mi consejo:** no te apresures a construir un framework genético. Implementa los dos problemas, experimenta con los operadores y después intenta diseñar una arquitectura reutilizable. Así tendrás una comprensión mucho más sólida de lo que estás abstra­yendo.