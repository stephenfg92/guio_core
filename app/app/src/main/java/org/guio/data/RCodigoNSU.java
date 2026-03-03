package org.guio.data;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Objects;

public record RCodigoNSU(BigInteger nsu, LocalDate dataNSU) {
    private static final BigInteger MAX_BIGINT_VALUE = new BigInteger("99999999999999999999"); // 20 dígitos
    private static final BigInteger MIN_VALUE = BigInteger.ONE;
    
    public RCodigoNSU {
        Objects.requireNonNull(nsu, "O código NSU não pode ser nulo");
        Objects.requireNonNull(dataNSU, "A dataNSU não pode ser nulo. Esta data corresponde a data em que o código foi gerado");
        
        if (nsu.compareTo(MIN_VALUE) < 0) {
            throw new IllegalArgumentException(
                "O código NSU deve ser maior que zero (valor atual: " + nsu + ")"
            );
        }
        
        if (nsu.compareTo(MAX_BIGINT_VALUE) > 0) {
            throw new IllegalArgumentException(
                "O código NSU não pode ter mais de 20 dígitos (valor atual: " + nsu + ")"
            );
        }
    }
}