package ia.genéticos.maximizarfunción;

public class MFMain {
    static void main(String[] args) {
        AlgoritmoGenético algoritmo = new AlgoritmoGenético(
                10,
                5,
                0.01,
                50
        );

        Individuo mejor = algoritmo.iniciar();

        System.out.println("\nMejor solución encontrada: " + mejor);
    }
}
