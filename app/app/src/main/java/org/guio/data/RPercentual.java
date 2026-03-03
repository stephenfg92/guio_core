package org.guio.data;

public record RPercentual(int percentual) {
    public RPercentual {
        if (percentual < 0) {
            throw new IllegalArgumentException("Um percentual não pode ser negativo");
        }
        if (percentual > 100) {
        	throw new IllegalArgumentException("Um percentual não pode ser maior que 100");
        }
    }
}
