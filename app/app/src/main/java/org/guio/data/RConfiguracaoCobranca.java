package org.guio.data;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.guio.jooq.enums.Tipocalculodatavencimento;
import org.guio.jooq.enums.Tipovalorcobranca;

public record RConfiguracaoCobranca(
		UUID uuidConfiguracaoCobrancaContrato,
	    RPeriodoRepeticao periodoCobranca,
	    Tipocalculodatavencimento tipoCalculoDataVencimento,
	    RConfiguracaoProtesto configuracaoProtesto,
	    RConfiguracaoMulta configuracaoMulta,
	    RConfiguracaoJuros configuracaoJuros,
	    RListaImutavel<Tipovalorcobranca> valoresObrigatorios,
	    LocalDate dataInicio,
	    Optional<LocalDate> dataFim
	) {
	    public RConfiguracaoCobranca {
	        Objects.requireNonNull(periodoCobranca, "PeriodoCobranca não pode ser nulo");
	        Objects.requireNonNull(configuracaoProtesto, "Configuração de protesto não pode ser nula");
	        Objects.requireNonNull(configuracaoMulta, "Configuração de multa não pode ser nula");
	        Objects.requireNonNull(configuracaoJuros, "Configuração de juros não pode ser nula");
	        Objects.requireNonNull(valoresObrigatorios, "A lista de valores obrigatórios não pode ser nula");
	        Objects.requireNonNull(dataInicio, "Data de início não pode ser nula");
	
	        dataFim.ifPresent(fim -> {
	            if (fim.isBefore(dataInicio)) {
	                throw new IllegalArgumentException("A data de fim não pode ser anterior à data de início");
	            }
	        });
	    }
}
