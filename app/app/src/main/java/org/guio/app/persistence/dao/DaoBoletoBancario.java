package org.guio.app.persistence.dao;

import static org.guio.jooq.Tables.BOLETOBANCARIO;
import static org.guio.jooq.Tables.PERFILCOBRANCA;
import static org.guio.jooq.Tables.PESSOA;
import static org.guio.jooq.Tables.RBOLETOVALORCOBRANCA;
import static org.guio.jooq.Tables.VALORCOBRANCA;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.guio.app.persistence.IOpBoletoBancario;
import org.guio.data.IBoletoBancario;
import org.guio.data.IIntervaloDatas;
import org.guio.data.RBoletoBancarioAguardandoEmissao;
import org.guio.data.RBoletoBancarioEmitido;
import org.guio.data.RBoletoBancarioRascunho;
import org.guio.data.RCodigoBoletoSantanderNumerico;
import org.guio.data.RCodigoDeBarras;
import org.guio.data.RCodigoNSU;
import org.guio.data.RDataReferencia;
import org.guio.data.RLinhaDigitavel;
import org.guio.data.RListaImutavel;
import org.guio.data.RPeriodoRepeticao;
import org.guio.data.RQtdPositiva;
import org.guio.data.RValorCobranca;
import org.guio.jooq.enums.Tipoestadoboleto;
import org.jooq.DSLContext;

public class DaoBoletoBancario implements IOpBoletoBancario {
    private final DSLContext dsl;
    
	// Record para guardar valores temporários
	private record RBoletoSemValores(
				UUID uuid,
				RCodigoNSU codigoNSU,
				Optional<LocalDate> dataEmissao,
				LocalDate dataVencimento,
				RDataReferencia dataReferencia,
				BigDecimal valorTotal,
				Tipoestadoboleto tipoEstadoBoleto,
				RPeriodoRepeticao periodo,
			    Optional<String> codigoBarras,
			    Optional<String> linhaDigitavel,
			    String codigoBoleto,
			    RCodigoBoletoSantanderNumerico codigoBoletoNumerico
			) {}
	

    public DaoBoletoBancario(DSLContext dsl) {	
        this.dsl = dsl;
    }	
	
    @Override
    public RListaImutavel<RBoletoBancarioAguardandoEmissao> incluirRascunhosBoletoBancario(RListaImutavel<RBoletoBancarioRascunho> rascunhos) {
        List<RBoletoBancarioAguardandoEmissao> rascunhosIncluidos = new ArrayList<>();
        
        for (RBoletoBancarioRascunho rascunho : rascunhos) {
            // Obter o ID da configuração de cobrança contrato a partir do UUID
            Integer idPERFILCOBRANCA = dsl
                .select(PERFILCOBRANCA.ID)
                .from(PERFILCOBRANCA)
                .where(PERFILCOBRANCA.UUID.eq(rascunho.configuracao().uuidConfiguracaoCobrancaContrato()))
                .fetchOneInto(Integer.class);
            
            // Inserir o boleto bancário
            var result = dsl
                .insertInto(BOLETOBANCARIO)
                .set(BOLETOBANCARIO.IDPERFILCOBRANCA, idPERFILCOBRANCA)
                .set(BOLETOBANCARIO.DATAVENCIMENTO, rascunho.dataVencimento())
                .set(BOLETOBANCARIO.MESANOREFERENCIA, rascunho.dataReferencia().data())
                .set(BOLETOBANCARIO.VALOR, rascunho.valor())
                .set(BOLETOBANCARIO.TIPOESTADOBOLETO, rascunho.tipoEstadoBoleto())
                .set(BOLETOBANCARIO.TIPOPERIODO, rascunho.configuracao().periodoCobranca().tipoPeriodo())
                .set(BOLETOBANCARIO.TAMANHOPERIODO, rascunho.configuracao().periodoCobranca().tamanhoPeriodo()
                    .map(RQtdPositiva::quantidade)
                    .orElse(null))
                .set(BOLETOBANCARIO.CODIGOBOLETOSANTANDER, rascunho.codigoBoletoSantander().gerarCodigo())
                .returning(BOLETOBANCARIO.ID, BOLETOBANCARIO.UUID, BOLETOBANCARIO.CODIGONSU, BOLETOBANCARIO.DATANSU)
                .fetchOne();
            
            Integer idBoletoBancario = result.get(BOLETOBANCARIO.ID);
            UUID uuidBoletoBancario = result.get(BOLETOBANCARIO.UUID);
            RCodigoNSU codigoNSU = new RCodigoNSU(
            		result.get(BOLETOBANCARIO.CODIGONSU),
            		result.get(BOLETOBANCARIO.DATANSU)
            );
            
            // Inserir relacionamentos entre boleto e valores de cobrança
            for (RValorCobranca valor : rascunho.valores()) {
                // Obter o ID do valor de cobrança a partir do UUID
                Integer idValorCobranca = dsl
                    .select(VALORCOBRANCA.ID)
                    .from(VALORCOBRANCA)
                    .where(VALORCOBRANCA.UUID.eq(valor.uuidValorCobranca()))
                    .fetchOneInto(Integer.class);
                
                // Inserir relacionamento
                dsl.insertInto(RBOLETOVALORCOBRANCA)
                   .set(RBOLETOVALORCOBRANCA.IDBOLETOBANCARIO, idBoletoBancario)
                   .set(RBOLETOVALORCOBRANCA.IDVALORCOBRANCA, idValorCobranca)
                   .set(RBOLETOVALORCOBRANCA.MESANOREFERENCIAITEM, rascunho.dataReferencia().data())
                   .set(RBOLETOVALORCOBRANCA.VALORITEM, valor.valor())
                   .execute();
            }
            
            RBoletoBancarioAguardandoEmissao boletoCriado = new RBoletoBancarioAguardandoEmissao(
                uuidBoletoBancario,
                codigoNSU,
                rascunho.dataVencimento(),
                rascunho.valor(),
                rascunho.configuracao().periodoCobranca(), 
                rascunho.valores(), 
                rascunho.dataReferencia(),
                rascunho.codigoBoletoSantander().gerarCodigo()
            );
            
            rascunhosIncluidos.add(boletoCriado);
        }
        
        // Converter lista de boletos para RListaImutavel
        return new RListaImutavel<>(rascunhosIncluidos);
    }
    
	@Override
    public RListaImutavel<IBoletoBancario> obterBoletos(UUID uuidPessoaPagadora, RDataReferencia dataReferencia) {
		

        var rBoletos = dsl
    		.select(
    			BOLETOBANCARIO.ID,
                BOLETOBANCARIO.UUID,
                BOLETOBANCARIO.CODIGONSU,
                BOLETOBANCARIO.DATANSU,
                BOLETOBANCARIO.DATAEMISSAO,
                BOLETOBANCARIO.DATAVENCIMENTO,
                BOLETOBANCARIO.MESANOREFERENCIA,
                BOLETOBANCARIO.VALOR,
                BOLETOBANCARIO.TIPOESTADOBOLETO,
                BOLETOBANCARIO.TIPOPERIODO,
                BOLETOBANCARIO.TAMANHOPERIODO,
                BOLETOBANCARIO.CODIGOBARRAS,
                BOLETOBANCARIO.LINHADIGITAVEL,
                BOLETOBANCARIO.CODIGOBOLETOSANTANDER,
                BOLETOBANCARIO.CODIGOBOLETOSANTANDERNUMERICO
    		)
    		.from(BOLETOBANCARIO)
    		.join(PERFILCOBRANCA).on(BOLETOBANCARIO.IDPERFILCOBRANCA.eq(PERFILCOBRANCA.ID))
    		.join(PESSOA).on(PERFILCOBRANCA.IDPESSOAPAGADORA.eq(PESSOA.ID))
    		.where(PESSOA.UUID.eq(uuidPessoaPagadora))
    		.and(BOLETOBANCARIO.MESANOREFERENCIA.eq(dataReferencia.data()))
    		.fetch(); 
        
        Map<Integer, RBoletoSemValores> semValoresPorId = new HashMap<>();
        
        for (var r : rBoletos) {
            semValoresPorId.put( r.get(BOLETOBANCARIO.ID),new RBoletoSemValores(
                r.get(BOLETOBANCARIO.UUID),
                new RCodigoNSU(r.get(BOLETOBANCARIO.CODIGONSU), r.get(BOLETOBANCARIO.DATANSU)),
                Optional.ofNullable( r.get(BOLETOBANCARIO.DATAEMISSAO) ),
                r.get(BOLETOBANCARIO.DATAVENCIMENTO),
                dataReferencia,
                r.get(BOLETOBANCARIO.VALOR),
                r.get(BOLETOBANCARIO.TIPOESTADOBOLETO),
                new RPeriodoRepeticao( 
                		r.get(BOLETOBANCARIO.TIPOPERIODO),
                        Optional.ofNullable(r.get(BOLETOBANCARIO.TAMANHOPERIODO)).map(RQtdPositiva::new)
                ),
                Optional.ofNullable(r.get(BOLETOBANCARIO.CODIGOBARRAS)),
                Optional.ofNullable(r.get(BOLETOBANCARIO.LINHADIGITAVEL)),
                r.get(BOLETOBANCARIO.CODIGOBOLETOSANTANDER),
                new RCodigoBoletoSantanderNumerico(r.get(BOLETOBANCARIO.CODIGOBOLETOSANTANDERNUMERICO))
            	));
        }

        return obterValoresPorIdBoleto(semValoresPorId);
	}

	private RListaImutavel<IBoletoBancario> obterValoresPorIdBoleto(Map<Integer, RBoletoSemValores> semValoresPorId) {
		List<IBoletoBancario> boletos = new ArrayList<>();
		
		for (var par : semValoresPorId.entrySet()) {
			var result = dsl.
				select(
					VALORCOBRANCA.UUID,
					VALORCOBRANCA.TIPOVALORCOBRANCA,
					VALORCOBRANCA.DATAINICIOCOBRANCA,
					VALORCOBRANCA.DATAFIMCOBRANCA,
					VALORCOBRANCA.DATAINICIOCOMPETENCIA,
					VALORCOBRANCA.DATAFIMCOMPETENCIA,
					VALORCOBRANCA.VALOR
				)
				.from(VALORCOBRANCA)
				.join(RBOLETOVALORCOBRANCA)
					.on(RBOLETOVALORCOBRANCA.IDVALORCOBRANCA.eq(VALORCOBRANCA.ID))
				.where(RBOLETOVALORCOBRANCA.IDBOLETOBANCARIO.eq(par.getKey()))
				.fetch();
			
			List<RValorCobranca> valores = new ArrayList<>();
			
			for (var r : result) {
	            IIntervaloDatas periodoCobranca = IIntervaloDatas.criar(
	                r.get(VALORCOBRANCA.DATAINICIOCOBRANCA),
	                r.get(VALORCOBRANCA.DATAFIMCOBRANCA)
	            ).orElseThrow(() -> new IllegalStateException("Período de cobrança deve ter pelo menos data início"));

	            Optional<IIntervaloDatas> competencia = IIntervaloDatas.criar(
	                r.get(VALORCOBRANCA.DATAINICIOCOMPETENCIA),
	                r.get(VALORCOBRANCA.DATAFIMCOMPETENCIA)
	            );

	            var valor = new RValorCobranca(
	                r.get(VALORCOBRANCA.UUID),
	                r.get(VALORCOBRANCA.VALOR),
	                r.get(VALORCOBRANCA.TIPOVALORCOBRANCA),
	                periodoCobranca,
	                competencia
	            );

	            valores.add(valor);
	        }
			
			var provisorio = par.getValue();
			
			var boleto = switch (provisorio.tipoEstadoBoleto()) {
				case AGUARDANDO_EMISSAO, FALHA_EMISSAO -> new RBoletoBancarioAguardandoEmissao(
					provisorio.uuid(),
					provisorio.codigoNSU(),
					provisorio.dataVencimento(),
					provisorio.valorTotal(),
					provisorio.periodo(),
					new RListaImutavel<>(valores),
					provisorio.dataReferencia(),
					provisorio.codigoBoleto()
				);
				
				case A_VENCER, VENCIDO, LIQUIDADO, BAIXADO, PROTESTADO, PROTESTO_RESOLVIDO ->
                new RBoletoBancarioEmitido(
                    provisorio.uuid(),
                    provisorio.codigoNSU(),
                    provisorio.dataEmissao().orElseThrow(() -> new IllegalStateException("a data de emissão é obrigatória para boletos já emitidos.")),
                    provisorio.dataVencimento(),
                    provisorio.valorTotal(),
                    provisorio.tipoEstadoBoleto(),
                    provisorio.periodo(),
                    new RListaImutavel<>(valores),
                    provisorio.dataReferencia(),
                    new RCodigoDeBarras(provisorio.codigoBarras().orElseThrow(() -> new IllegalStateException("o código de barras é obrigatório para boletos já emitidos."))),
                    new RLinhaDigitavel(provisorio.linhaDigitavel().orElseThrow(() -> new IllegalStateException("a linha digitável é obrigatória para boletos já emitidos."))),
                    provisorio.codigoBoleto(),
                    provisorio.codigoBoletoNumerico()
                );
        };

		boletos.add(boleto);
			
			boletos.add(boleto);
		}
		
		return new RListaImutavel<>(boletos);
	}
}
