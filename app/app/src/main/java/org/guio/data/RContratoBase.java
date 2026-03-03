package org.guio.data;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import org.guio.jooq.enums.Tipocontrato;

public record RContratoBase(
    UUID uuidContrato,
    Tipocontrato tipoContrato,
    LocalDate dataInicio,
    LocalDate dataFim,
    boolean ativo
) {
    public RContratoBase {
        Objects.requireNonNull(uuidContrato, "UUID do contrato não pode ser nulo");
        Objects.requireNonNull(tipoContrato, "Tipo do contrato não pode ser nulo");
        Objects.requireNonNull(dataInicio, "Data de início não pode ser nula");
        Objects.requireNonNull(dataFim, "Data de fim não pode ser nula");
        
        if (dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("Data de início não pode ser posterior à data de fim");
        }
    }
}