package org.guio.data;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.guio.jooq.enums.Tipovalorcobranca;

public record RValorCobranca(
	    UUID uuidValorCobranca,
	    BigDecimal valor,
	    Tipovalorcobranca tipo,
	    IIntervaloDatas periodoCobranca, 
	    Optional<IIntervaloDatas> competencia
	) {

	    public RValorCobranca {
	        Objects.requireNonNull(valor);
	        Objects.requireNonNull(tipo);
	        Objects.requireNonNull(periodoCobranca);  

	        if (tipo != Tipovalorcobranca.DESCONTO && valor.compareTo(BigDecimal.ZERO) < 0) {
	            throw new IllegalArgumentException("O valor não pode ser negativo. Só descontos podem ser negativos");
	        }
	        
	        if (tipo == Tipovalorcobranca.DESCONTO && valor.compareTo(BigDecimal.ZERO) > 0) {
	            throw new IllegalArgumentException("Descontos não podem ser positivos.");
	        }
	    }
	}