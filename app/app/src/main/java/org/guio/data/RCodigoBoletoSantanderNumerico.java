package org.guio.data;

import java.util.Objects;

public record RCodigoBoletoSantanderNumerico(String valor) {
    
    public RCodigoBoletoSantanderNumerico {
        Objects.requireNonNull(valor, "Código boleto Santander não pode ser null");
        
        if (valor.length() != 13) {
            throw new IllegalArgumentException("Código boleto numérico Santander deve ter exatamente 13 dígitos");
        }
        
        if (!valor.matches("^\\d+$")) {
            throw new IllegalArgumentException("Código boleto numérico Santander deve conter apenas dígitos numéricos");
        }
    }
}
