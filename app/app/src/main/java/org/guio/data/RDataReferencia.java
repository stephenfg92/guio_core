package org.guio.data;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public record RDataReferencia(LocalDate data) {
	public RDataReferencia {
        Objects.requireNonNull(data, "A data referência não pode ser nula");
        data = data.withDayOfMonth(1);
    }
	
	public LocalDate ultimoDiaDoMesReferencia() {
		return data.plusMonths(1).minusDays(1);
	}
	
	public String toString(String formato) {
		return data.format(DateTimeFormatter.ofPattern(formato));
	}
    
	public String mesAnoReferenciaString() {
		return toString("MMyyyy");
	}
}