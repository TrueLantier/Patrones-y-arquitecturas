package ia.genéticos.maximizarfunción;

// Método de selección usado: ruleta.

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class AlgoritmoGenético {
    private final int MEJOR_SOLUCIÓN = 961;
    private final int tamañoPoblación;
    private final int tamañoCromosoma;
    private final double ratioMutación;
    private final int generaciones;

    private final Random random = new Random();
    private List<Individuo> población;

    public AlgoritmoGenético(int tamañoPoblación, int tamañoCromosoma, double ratioMutación, int generaciones) {
        this.tamañoPoblación = tamañoPoblación;
        this.tamañoCromosoma = tamañoCromosoma;
        this.ratioMutación = ratioMutación;
        this.generaciones = generaciones;
    }

    private void inicializarPoblación() {
        población = new ArrayList<>();
        for (int i = 0; i < tamañoPoblación; i++) {
            población.add(new Individuo(tamañoCromosoma));
        }
    }

    private Individuo seleccionarPadre() {
        double fitnessTotal = población.stream()
                .mapToDouble(Individuo::fitness)
                .sum();

        if (fitnessTotal == 0) {
            return población.get(random.nextInt(población.size()));
        }

        double puntoSelección = random.nextDouble(fitnessTotal);
        double fitnessAcumulado = 0;

        for (Individuo individuo: población) {
            fitnessAcumulado += individuo.fitness();
            if (fitnessAcumulado >= puntoSelección) {
                return individuo;
            }
        }

        return población.get(población.size() - 1);
    }

    private int[] cruce(Individuo padreUno, Individuo padreDos) {
        int[] cromosomaUno = padreUno.getCromosoma();
        int[] cromosomaDos = padreDos.getCromosoma();
        int punto = random.nextInt(1, tamañoCromosoma);
        int[] hijo = new int[tamañoCromosoma];

        for (int i = 0; i < tamañoCromosoma; i++) {
            hijo[i] = i < punto ? cromosomaUno[i] : cromosomaDos[i];
        }
        return hijo;
    }

    private void mutar(int[] cromosoma) {
        for (int i = 0; i < tamañoCromosoma; i++) {
            if (random.nextDouble() < ratioMutación) {
                cromosoma[i] = 1 - cromosoma[i];
            }
        }
    }

    private Individuo getMejorIndividuo() {
        return población.stream()
                .max(Comparator.comparingInt(Individuo::fitness))
                .orElseThrow();
    }

    private void evolucionar() {
        List<Individuo> nuevaPoblación = new ArrayList<>();

        // ELITISMO
        Individuo mejor = getMejorIndividuo();
        nuevaPoblación.add(new Individuo(mejor.getCromosoma()));

        // Generar el resto de la población.
        while (nuevaPoblación.size() < tamañoPoblación) {
            Individuo padreUno = seleccionarPadre();
            Individuo padreDos = seleccionarPadre();
            int[] cromosomaHijo = cruce(padreUno, padreDos);

            mutar(cromosomaHijo);
            Individuo hijo = new Individuo(cromosomaHijo);
            nuevaPoblación.add(hijo);
        }
        población = nuevaPoblación;
    }

    public Individuo iniciar() {
        inicializarPoblación();

        for (int generación = 0; generación < generaciones; generación++) {
            Individuo mejor = getMejorIndividuo();
            System.out.printf("Generación %d | %s%n", generación, mejor);

            if (mejor.fitness() == MEJOR_SOLUCIÓN) { break;}
            evolucionar();
        }

        return getMejorIndividuo();
    }

    // Otras formas de selección.
    private Individuo selecciónTorneo(int tamañoTorneo) {
        Individuo ganador = null;

        for (int i = 0; i < tamañoTorneo; i++) {
            Individuo candidato = población.get(random.nextInt(población.size()));
            if (ganador == null || candidato.fitness() > ganador.fitness()) {

                ganador = candidato;
            }
        }

        return ganador;
    }

    private Individuo selecciónRango() {
        List<Individuo> ordenado = new ArrayList<>(población);
        ordenado.sort(Comparator.comparingInt(Individuo::fitness));
        int totalRank = población.size() * (población.size() + 1) / 2;
        double point = random.nextDouble(totalRank);
        int accumulated = 0;

        for (int i = 0; i < ordenado.size(); i++) {
            int rank = i + 1;
            accumulated += rank;
            if (accumulated > point) {
                return ordenado.get(i);
            }
        }

        return ordenado.get(ordenado.size() - 1);
    }

    private Individuo selecciónTruncado(double percentage) {
        List<Individuo> sorted = new ArrayList<>(población);
        sorted.sort(Comparator.comparingInt(Individuo::fitness).reversed());
        int limit = Math.max(1, (int) Math.ceil(población.size() * percentage));

        return sorted.get(random.nextInt(limit));
    }

    private Individuo selecciónRandom() {
        return población.get(random.nextInt(población.size()));
    }


}
