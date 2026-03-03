package org.guio.data;

import java.util.Objects;
import java.util.Optional;

import org.guio.jooq.enums.Tipoperiodo;

public record RPeriodoRepeticao(
	    Tipoperiodo tipoPeriodo,
	    Optional<RQtdPositiva> tamanhoPeriodo
	) {
	    public RPeriodoRepeticao {
	        Objects.requireNonNull(tipoPeriodo, "Tipo de período não pode ser nulo");	        
	        if (!tipoPeriodo.equals(Tipoperiodo.EVENTUAL)) {
		        Objects.requireNonNull(tamanhoPeriodo, "Tamanho do período não pode ser nulo");
	        }
	    }
	    
	    public RPeriodoRepeticao(Tipoperiodo tipoPeriodo, int tamanhoPeriodo) {
	        this(tipoPeriodo, Optional.of(new RQtdPositiva(tamanhoPeriodo)));
	    }
	    
	    public RPeriodoRepeticao(Tipoperiodo tipoPeriodo) {
	        this(tipoPeriodo, Optional.empty());
	    }
	}