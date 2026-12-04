package ia.genéticos.viajero;

import java.util.List;

public class Individuo {
    private final int[] cromosoma;

    public Individuo(int[] cromosoma) {
        this.cromosoma = cromosoma.clone();
    }

    public double calculateDistance(List<Ciudad> ciudades) {
        double distanciaTotal = 0;

        for (int i = 0; i < cromosoma.length; i++) {
            Ciudad current = ciudades.get(cromosoma[i]);
            Ciudad siguiente = ciudades.get(cromosoma[(i + 1) % cromosoma.length]);
            distanciaTotal += current.distanciaA(siguiente);
        }

        return distanciaTotal;
    }

    public int[] getCromosoma() {
        return cromosoma.clone();
    }

    @Override
    public String toString() {
        return java.util.Arrays.toString(cromosoma);
    }
}
