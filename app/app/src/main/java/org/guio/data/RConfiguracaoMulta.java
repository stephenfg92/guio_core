package org.guio.data;

import java.util.Objects;

import org.guio.jooq.enums.Tipoperiodo;

public record RConfiguracaoMulta(
			RPercentual percentual,
			RPeriodoRepeticao diasAposVencimento
		) {
	
	public RConfiguracaoMulta {
		Objects.requireNonNull(percentual, "O percentual não pode ser nulo");
	    Objects.requireNonNull(diasAposVencimento, "Dias após vencimento não pode ser nulo");
	}
	
	public RConfiguracaoMulta(int percentual, int dias) {
		this(new RPercentual(percentual), new RPeriodoRepeticao(Tipoperiodo.DIAS, dias));
	}
	
}