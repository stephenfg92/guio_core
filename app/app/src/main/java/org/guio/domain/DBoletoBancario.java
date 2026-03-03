package org.guio.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.math.BigDecimal;

import org.guio.data.RBoletoBancarioRascunho;
import org.guio.data.RConfiguracaoCobranca;
import org.guio.data.RDataReferencia;
import org.guio.data.IBoletoBancario;
import org.guio.data.RListaImutavel;
import org.guio.data.RValorCobranca;
import org.guio.domain.DBoletoBancario;
import org.guio.jooq.enums.Tipoperiodo;


public class DBoletoBancario {
	private DBoletoBancario() {}
	
	public static LocalDate determinarDataVencimento(RConfiguracaoCobranca configuracao, RDataReferencia dataReferencia) {
	    if (configuracao.periodoCobranca().tipoPeriodo() == Tipoperiodo.MESES) {
	        
	        switch (configuracao.tipoCalculoDataVencimento()) {
	            case DATA_INICIO_MAIS_PERIODO -> {
	                return LocalDate.of(
	                    dataReferencia.data().getYear(),
	                    dataReferencia.data().getMonthValue(),
	                    Math.min(configuracao.dataInicio().getDayOfMonth(),
	                        dataReferencia.data().withDayOfMonth(1).plusMonths(1).minusDays(1).getDayOfMonth())
	                );
	            }
	            
	            case ULTIMO_DIA_DO_MES -> {
	                return dataReferencia.data()
	                    .withDayOfMonth(1)
	                    .plusMonths(1)
	                    .minusDays(1);
	            }
	            
	            default -> throw new IllegalArgumentException("Tipo de cálculo de data de vencimento não implementado: " + configuracao.tipoCalculoDataVencimento());
	        }
	        
	    } else {
	        throw new IllegalArgumentException("Tipo de período não implementado: " + configuracao.periodoCobranca().tipoPeriodo());
	    }
	}
	
	public static BigDecimal calcularValorTotal(RListaImutavel<RValorCobranca> valores) {
	    BigDecimal valorTotal = BigDecimal.ZERO;
	    for (RValorCobranca valor : valores.elementos()) {
	        valorTotal = valorTotal.add(valor.valor());
	    }
	    return valorTotal;
	}
	
	public static boolean rascunhoJaRegistradoComoBoleto(RBoletoBancarioRascunho rascunho, RListaImutavel<IBoletoBancario> boletosJaExistentes) {
    	return boletosJaExistentes.stream()
        .anyMatch(boleto -> {
            // Compara valores totais
            boolean valoresIguais = boleto.valor().compareTo(rascunho.valor()) == 0;
            
            // Compara tipos de período
            boolean tiposPeriodoIguais = boleto.periodoCobranca().tipoPeriodo().equals(
                rascunho.configuracao().periodoCobranca().tipoPeriodo());
            
            // Compara tamanhos de período - ambos são Optional agora
            boolean tamanhosPeriodoIguais = Objects.equals(
                boleto.periodoCobranca().tamanhoPeriodo(),
                rascunho.configuracao().periodoCobranca().tamanhoPeriodo()
            );
            
            // Compara valores individuais
            boolean valoresIndividuaisIguais = comparaValoresIndividuais(boleto.valores(), rascunho.valores());
            
            // Compara datas de referência
            boolean datasReferenciaIguais = boleto.dataReferencia().data().equals(rascunho.dataReferencia().data());
            
            return valoresIguais && 
                   tiposPeriodoIguais && 
                   tamanhosPeriodoIguais && 
                   valoresIndividuaisIguais && 
                   datasReferenciaIguais;
        });
    }

    private static boolean comparaValoresIndividuais(
        RListaImutavel<RValorCobranca> valoresBoleto,
        RListaImutavel<RValorCobranca> valoresRascunho) {
        
        if (valoresBoleto.size() != valoresRascunho.size()) {
            return false;
        }

        return valoresRascunho.stream().allMatch(valorRascunho -> 
            valoresBoleto.stream().anyMatch(valorBoleto -> 

                valorBoleto.valor().compareTo(valorRascunho.valor()) == 0 &&
                
                valorBoleto.tipo().equals(valorRascunho.tipo()) &&
                
                valorBoleto.periodoCobranca().equals(valorRascunho.periodoCobranca()) &&
                
                Objects.equals(valorBoleto.competencia(), valorRascunho.competencia())
            )
        );
    }

	public static boolean rascunhoPossuiAoMenosValoresObrigatorios(RBoletoBancarioRascunho rascunho,
			RConfiguracaoCobranca configuracao) {
		
		var valoresNoRascunho = rascunho.valores().stream().map(RValorCobranca::tipo).toList();
		var valoresObrigatorios = configuracao.valoresObrigatorios();
		
		return valoresObrigatorios.stream().allMatch(valoresNoRascunho::contains);
	}
	 
}
