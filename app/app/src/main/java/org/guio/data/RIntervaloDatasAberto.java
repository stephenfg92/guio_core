package org.guio.data;

import java.time.LocalDate;
import java.util.Objects;

public record RIntervaloDatasAberto(
	    LocalDate dataInicio
	) implements IIntervaloDatas {
	    public RIntervaloDatasAberto {
	        Objects.requireNonNull(dataInicio, "Data início não pode ser nula");
	    }
	}