package org.guio.data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import org.guio.jooq.enums.Tipoestadoboleto;

public record RBoletoBancarioEmitido(
    UUID uuid,
    RCodigoNSU codigoNSU,
    LocalDate dataEmissao,
    LocalDate dataVencimento,
    BigDecimal valor,
    Tipoestadoboleto tipoEstadoBoleto,
    RPeriodoRepeticao periodoCobranca,
    RListaImutavel<RValorCobranca> valores,
    RDataReferencia dataReferencia,
    RCodigoDeBarras codigoDeBarras,
    RLinhaDigitavel linhaDigitavel,
    String codigoBoleto,
    RCodigoBoletoSantanderNumerico codigoBoletoNumerico
) implements IBoletoBancario {
    
    public RBoletoBancarioEmitido {
        Objects.requireNonNull(uuid, "uuid não pode ser nulo");
        Objects.requireNonNull(codigoNSU, "codigoNSU não pode ser nulo");
        Objects.requireNonNull(dataEmissao, "dataEmissao não pode ser nula");
        Objects.requireNonNull(dataVencimento, "dataVencimento não pode ser nula");
        Objects.requireNonNull(valor, "valor não pode ser nulo");
        Objects.requireNonNull(tipoEstadoBoleto, "tipoEstadoBoleto não pode ser nulo");
        Objects.requireNonNull(periodoCobranca, "periodo não pode ser nulo");
        Objects.requireNonNull(valores, "a lista de valores não pode ser nula");
        Objects.requireNonNull(dataReferencia, "a data de referência não pode ser nula.");
        Objects.requireNonNull(codigoDeBarras, "O código de barras não pode ser nulo");
        Objects.requireNonNull(linhaDigitavel, "A linha digitavel não pode ser nula");
        Objects.requireNonNull(codigoBoleto, "codigoBoleto não pode ser nulo");
        Objects.requireNonNull(codigoBoletoNumerico, "codigoBoleto não pode ser nulo");
        
        
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor total do boleto não pode ser igual ou menor a zero");
        }
        
        if (valores.isEmpty()) {
            throw new IllegalArgumentException("A lista de composição de valores não pode ser vazia");
        }
        
        if (dataVencimento.isBefore(dataEmissao)) {
            throw new IllegalArgumentException("A data de vencimento do boleto não pode ser posterior a data de emissão.");
        }
    }
    
}