package org.guio.data;

import java.time.LocalDate;
import java.util.Objects;

public record RIntervaloDatasFechado(
	    LocalDate dataInicio, 
	    LocalDate dataFim
	) implements IIntervaloDatas {
	    public RIntervaloDatasFechado {
	        Objects.requireNonNull(dataInicio, "Data início não pode ser nula");
	        Objects.requireNonNull(dataFim, "Data fim não pode ser nula");
	        
	        if (dataFim.isBefore(dataInicio)) {
	            throw new IllegalArgumentException("Data fim deve ser posterior à data início");
	        }
	    }
	}