package ia.genéticos.viajero;

import java.util.List;

public class Main {
    static void main(String[] args) {
        List<Ciudad> cities = List.of(
                new Ciudad(0, 0),
                new Ciudad(2, 5),
                new Ciudad(5, 2),
                new Ciudad(8, 3),
                new Ciudad(7, 8),
                new Ciudad(3, 9),
                new Ciudad(1, 7),
                new Ciudad(9, 0)
        );

        AlgoritmoGenético algoritmo =
                new AlgoritmoGenético(
                        cities,
                        100,
                        500,
                        0.05
                );

        Individuo best = algoritmo.run();

        System.out.println("\nBest route:");
        System.out.println(best);

        System.out.printf(
                "Total distance: %.2f%n",
                best.calculateDistance(cities)
        );
    }
}


