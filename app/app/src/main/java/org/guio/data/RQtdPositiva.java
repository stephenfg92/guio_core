package org.guio.data;

public record RQtdPositiva(int quantidade) {
    public RQtdPositiva {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Uma quantidade não pode ser negativa");
        }
    }
}