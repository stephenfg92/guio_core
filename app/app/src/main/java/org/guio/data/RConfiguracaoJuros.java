package org.guio.data;

import java.util.Objects;

public record RConfiguracaoJuros(
			RPercentual percentual
		) {
	
	public RConfiguracaoJuros {
		Objects.requireNonNull(percentual);
	}
	
	public RConfiguracaoJuros(int percentual) {
		this(new RPercentual(percentual));
	}
	
}
