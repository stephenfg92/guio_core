package org.guio.data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import org.guio.jooq.enums.Tipoestadoboleto;
import org.guio.jooq.enums.Tipoperiodo;

public record RBoletoBancarioAguardandoEmissao(
	    UUID uuidBoletoBancario,
	    RCodigoNSU codigoNSU,
	    LocalDate dataVencimento,
	    BigDecimal valor,
	    RPeriodoRepeticao periodoCobranca,
	    RListaImutavel<RValorCobranca> valores,
	    RDataReferencia dataReferencia,
	    String codigoBoleto
	) implements IBoletoBancario {
	    public RBoletoBancarioAguardandoEmissao {
	        Objects.requireNonNull(uuidBoletoBancario, "uuidBoletoBancario não pode ser nulo");
	        Objects.requireNonNull(codigoNSU, "codigoNSU não pode ser nulo");
	        Objects.requireNonNull(dataVencimento, "dataVencimento não pode ser nula");
	        Objects.requireNonNull(valor, "valor não pode ser nulo");
	        Objects.requireNonNull(periodoCobranca, "periodoCobranca não pode ser nula");
	        Objects.requireNonNull(valores, "valores não pode ser nulo");
	        Objects.requireNonNull(dataReferencia, "dataReferencia não pode ser nulo");
	        Objects.requireNonNull(codigoBoleto, "codigoBoleto não pode ser nulo");
	        
	        // Validar que a data de vencimento é igual ou posterior à data de referência
	        if (dataVencimento.isBefore(dataReferencia.data())) {
	            throw new IllegalArgumentException("A data de vencimento não pode ser anterior à data de referência");
	        }
	        
	        var tipoPeriodoInserido = periodoCobranca.tipoPeriodo();
	        // Se o período de cobrança for mensal, validar que a data está dentro do mês de referência
	        if (tipoPeriodoInserido == Tipoperiodo.MESES &&
	        	    periodoCobranca.tamanhoPeriodo()
	        	        .map(tamanho -> tamanho.quantidade() == 1)
	        	        .orElse(false)) {
	        	    
	        	    LocalDate fimMesReferencia = dataReferencia.ultimoDiaDoMesReferencia();

        	    if (dataVencimento.isAfter(fimMesReferencia)) {
        	        throw new IllegalArgumentException(
        	            "Para cobrança mensal, a data de vencimento deve estar dentro do mês de referência");
        	    }
        	}
	        
	        
	    }
	    
	    public Tipoestadoboleto tipoEstadoBoleto() {
	        return Tipoestadoboleto.AGUARDANDO_EMISSAO;
	    }
	    
	}