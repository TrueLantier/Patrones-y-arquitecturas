package ia.genéticos.maximizarfunción;

import java.util.Arrays;
import java.util.Random;

public class Individuo {
    private final int[] cromosoma;

    public Individuo(int tamañoCromosoma) {
        cromosoma = new int[tamañoCromosoma];
        Random random = new Random();

        for (int i = 0; i < tamañoCromosoma; i++) {
            cromosoma[i] = random.nextInt(2);
        }
    }

    public Individuo(int[] cromosoma) {
        this.cromosoma = cromosoma.clone();
    }

    public int decodificar() {
        int valor = 0;
        for (int gen: cromosoma) {
            valor = valor * 2 + gen;
        }
        return valor;
    }

    public int fitness() {
        int x = decodificar();
        return x * x;
    }

    public int[] getCromosoma() {
        return cromosoma.clone();
    }

    @Override
    public String toString() {
        return "Cromosoma: " +
                Arrays.toString(cromosoma) + ", x: " +
                decodificar() + ", fitness: " + fitness();
    }
}
