package ia.genéticos.viajero;

import java.util.List;

public record Ciudad(double x, double y) {
    public double distanciaA(Ciudad otra) {
        double dx = otra.x - x;
        double dy = otra.y - y;
        return Math.sqrt(dx * dx + dy * dy);
    }
}

