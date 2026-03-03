package org.guio.data;

import java.util.Objects;

import org.guio.jooq.enums.Tipoperiodo;
import org.guio.jooq.enums.Tipoprotesto;

public record RConfiguracaoProtesto(
	    Tipoprotesto tipoProtesto,
	    RPeriodoRepeticao diasAposVencimento
	) {
	    public RConfiguracaoProtesto {
	        Objects.requireNonNull(tipoProtesto, "Tipo de protesto não pode ser nulo");
	        Objects.requireNonNull(diasAposVencimento, "Dias após vencimento não pode ser nulo");
	    }
	    
	    public RConfiguracaoProtesto(Tipoprotesto tipoProtesto, int quantidadeDiasAposVencimento) {
	        this(tipoProtesto, new RPeriodoRepeticao(Tipoperiodo.DIAS, quantidadeDiasAposVencimento));
	    }
	}