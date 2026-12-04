package ia.genéticos.viajero;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class AlgoritmoGenético {
    private final List<Ciudad> cities;
    private final int populationSize;
    private final int generations;
    private final double mutationRate;
    private final int tournamentSize = 3;
    private final Random random = new Random();
    private List<Individuo> population;

    public AlgoritmoGenético(
            List<Ciudad> cities, int populationSize, int generations, double mutationRate
    ) {
        if (cities.size() < 3 || populationSize < 2 ||
                generations < 1 ||
                mutationRate < 0 || mutationRate > 1) {
            throw new IllegalArgumentException("Parámetros inválidos");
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
            population.add(new Individuo(generateRandomRoute()));
        }
    }

    private Individuo tournamentSelection() {
        Individuo ganador = null;

        for (int i = 0; i < tournamentSize; i++) {
            Individuo candidate = population.get(random.nextInt(population.size()));
            if (ganador == null || candidate.calculateDistance(cities) < ganador.calculateDistance(cities)) {
                ganador = candidate;
            }
        }

        return ganador;
    }

    private int[] orderCrossover(
            Individuo parent1,
            Individuo parent2
    ) {
        int[] p1 = parent1.getCromosoma();
        int[] p2 = parent2.getCromosoma();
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

    private Individuo getBestIndividual() {
        return population.stream()
                .min(Comparator.comparingDouble(
                        individual ->
                                individual.calculateDistance(cities)
                ))
                .orElseThrow();
    }

    private void evolve() {
        List<Individuo> newPopulation = new ArrayList<>();
        // Elitismo.
        Individuo best = getBestIndividual();

        newPopulation.add(new Individuo(best.getCromosoma()));

        // Crear descendientes.
        while (newPopulation.size() < populationSize) {

            Individuo parent1 = tournamentSelection();
            Individuo parent2 = tournamentSelection();
            int[] child = orderCrossover(parent1, parent2);
            mutate(child);

            newPopulation.add(new Individuo(child));
        }

        population = newPopulation;
    }

    public Individuo run() {
        initializePopulation();

        for (int generation = 0; generation < generations; generation++) {
            Individuo best = getBestIndividual();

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

