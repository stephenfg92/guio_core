package org.guio.app.service;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.guio.app.Dependencies;
import org.guio.data.RBoletoBancarioRascunho;
import org.guio.data.RCodigoBoletoSantander;
import org.guio.data.RConfiguracaoCobranca;
import org.guio.data.RDataReferencia;
import org.guio.data.RListaImutavel;
import org.guio.data.IBoletoBancario;
import org.guio.data.RBoletoBancarioAguardandoEmissao;
import org.guio.data.RValorCobranca;
import org.guio.data.IPessoa;
import org.guio.domain.DBoletoBancario;
import org.guio.domain.DPessoa;
import org.guio.jooq.enums.Tipovalorcobranca;

public class SBoletos {
	private SBoletos() {}

	
	public static Map<IPessoa, RListaImutavel<RBoletoBancarioAguardandoEmissao>> incluirRascunhosDeValoresEmAberto() {
	    return incluirRascunhosDeValoresEmAberto(new RDataReferencia(LocalDate.now()));
	}

	public static Optional<RListaImutavel<RBoletoBancarioAguardandoEmissao>> incluirRascunhosDeValoresEmAberto(UUID uuidPessoa, RDataReferencia dataReferencia) {
	    return incluirRascunhosDeValoresEmAbertoPorPessoaPagadora(uuidPessoa, dataReferencia);
	}
	
	public static Map<IPessoa, RListaImutavel<RBoletoBancarioAguardandoEmissao>> incluirRascunhosDeValoresEmAberto(RDataReferencia dataReferencia) {
	    var pessoas = SPessoa.obterPessoasPagadorasComConfiguracoesDeCobrancaAtivas();

	    Map<IPessoa, RListaImutavel<RBoletoBancarioAguardandoEmissao>> mapPessoaBoletos = new HashMap<>();

	    for (IPessoa p : pessoas) {
	        var boletos = incluirRascunhosDeValoresEmAbertoPorPessoaPagadora(p, dataReferencia);
	        mapPessoaBoletos.put(p, boletos);
	    }

	    return mapPessoaBoletos;
	}
    
	public static RListaImutavel<RBoletoBancarioAguardandoEmissao> incluirRascunhosDeValoresEmAbertoPorPessoaPagadora(IPessoa pessoaPagadora) {
		return incluirRascunhosDeValoresEmAbertoPorPessoaPagadora(pessoaPagadora, new RDataReferencia(LocalDate.now()));
	}
	
	private static Optional<RListaImutavel<RBoletoBancarioAguardandoEmissao>> incluirRascunhosDeValoresEmAbertoPorPessoaPagadora(UUID uuidPessoa, RDataReferencia dataReferencia) {
	    Optional<IPessoa> optPessoa = SPessoa.obterPessoaPorUUID(uuidPessoa);
	    
	    if (optPessoa.isEmpty()) {
	        return Optional.empty();
	    }
	    
	    IPessoa pessoaPagadora = optPessoa.get();
	    
	    RListaImutavel<RBoletoBancarioAguardandoEmissao> resultado = 
	        incluirRascunhosDeValoresEmAbertoPorPessoaPagadora(pessoaPagadora, dataReferencia);
	    
	    return Optional.of(resultado);
	}
    
   private static RListaImutavel<RBoletoBancarioAguardandoEmissao> incluirRascunhosDeValoresEmAbertoPorPessoaPagadora(IPessoa pessoaPagadora, RDataReferencia dataReferencia) {
	   
	   RListaImutavel<IBoletoBancario> boletosJaExistentes = Dependencies.get().opBoletoBancario().obterBoletos(pessoaPagadora.uuid(), dataReferencia);
	   
	   RListaImutavel<RConfiguracaoCobranca> configuracoesCobranca = Dependencies.get().opConfiguracaoCobranca().obterConfiguracoesCobrancaPorUuidPessoaPagadora(pessoaPagadora.uuid());
	   
	   
	   List<RBoletoBancarioRascunho> rascunhos = new ArrayList<>();
	   
	   for (RConfiguracaoCobranca configuracao : configuracoesCobranca) {
			RBoletoBancarioRascunho rascunho = gerarRascunhoBoletoBancario(pessoaPagadora, configuracao, dataReferencia);
			
			boolean rascunhoInexistente = !DBoletoBancario.rascunhoJaRegistradoComoBoleto(rascunho, boletosJaExistentes);
			
			boolean possuiAoMenosValoresObrigatorios = DBoletoBancario.rascunhoPossuiAoMenosValoresObrigatorios(rascunho, configuracao);
			
			if (rascunhoInexistente && possuiAoMenosValoresObrigatorios) {
				rascunhos.add(rascunho);
				relatarSucessoAoInserirRascunho(pessoaPagadora.uuid(), dataReferencia, configuracao);
			} else {
				relatarErroAoInserirRascunho(pessoaPagadora.uuid(), dataReferencia, configuracao, rascunho,
						rascunhoInexistente, possuiAoMenosValoresObrigatorios);
			}
		}
	   
	   return Dependencies.get().opBoletoBancario()
				.incluirRascunhosBoletoBancario( new RListaImutavel<>(rascunhos) );
   }
   
   private static void relatarSucessoAoInserirRascunho(UUID uuidPessoaPagadora, RDataReferencia dataReferencia, RConfiguracaoCobranca configuracao) {
		
 		var logger = LogManager.getLogger(DBoletoBancario.class);
 		
 		var pessoaOpt = Dependencies.get().opPessoaUsuario().findByUUID(uuidPessoaPagadora);
 		String identificacaoPessoa = pessoaOpt.map(DPessoa::obterIdentificacaoPessoa)
 			.orElse("Pessoa não encontrada (UUID: " + uuidPessoaPagadora + ")");
 		
 		logger.info("BOLETO INSERIDO - {} : Configuração de cobrança {} na data de referência {}", 
 			identificacaoPessoa, configuracao.uuidConfiguracaoCobrancaContrato(), dataReferencia);
 	}


   private static void relatarErroAoInserirRascunho(UUID uuidPessoaPagadora, RDataReferencia dataReferencia,
			RConfiguracaoCobranca configuracao, RBoletoBancarioRascunho rascunho, boolean rascunhoInexistente,
			boolean possuiAoMenosValoresObrigatorios) {
		
		var logger = LogManager.getLogger(DBoletoBancario.class);
		
		var pessoaOpt = Dependencies.get().opPessoaUsuario().findByUUID(uuidPessoaPagadora);
		String identificacaoPessoa = pessoaOpt.map(DPessoa::obterIdentificacaoPessoa)
			.orElse("Pessoa não encontrada (UUID: " + uuidPessoaPagadora + ")");
		
		if (!rascunhoInexistente) {
			logger.info("BOLETO NÃO EMITIDO - CONTRATO {}, {} : Boleto já existe para esta configuração de cobrança na data de referência {}", 
				configuracao.uuidConfiguracaoCobrancaContrato() ,identificacaoPessoa, dataReferencia);
		}
		
		if (!possuiAoMenosValoresObrigatorios) {
			var tiposNoRascunho = rascunho.valores().stream()
				.map(RValorCobranca::tipo)
				.toList();
			
			var tiposObrigatorios = configuracao.valoresObrigatorios();
			var tiposFaltantes = tiposObrigatorios.removeAll(tiposNoRascunho);
			
			StringBuilder aviso = new StringBuilder();
			aviso.append(MessageFormat.format(
			    "BOLETO NÃO EMITIDO - CONTRATO {0}, {1} : Valores obrigatórios ausentes: {2}. Data de referência {3}. ",
			    configuracao.uuidConfiguracaoCobrancaContrato(),
			    identificacaoPessoa, 
			    tiposFaltantes.elementos(), 
			    dataReferencia
			));
			
			if (tiposFaltantes.contains(Tipovalorcobranca.ALUGUEL) && tiposObrigatorios.contains(Tipovalorcobranca.ALUGUEL)) {
				aviso.append("Verifique se não é hora de reajustar o aluguel!");
			}
			
			logger.info(aviso::toString);
		}
	}

   private static RBoletoBancarioRascunho gerarRascunhoBoletoBancario(IPessoa pessoaPagadora, RConfiguracaoCobranca configuracao, RDataReferencia dataReferencia) {
	   LocalDate dataVencimento = DBoletoBancario.determinarDataVencimento(configuracao, dataReferencia);				
	   RListaImutavel<RValorCobranca> valores = obterValoresPorDataVencimento(configuracao, dataVencimento);
	   RCodigoBoletoSantander codigoBoletoSantander = new RCodigoBoletoSantander(pessoaPagadora, configuracao, dataVencimento);
	   
	   return new RBoletoBancarioRascunho(
			   dataVencimento, 
			   DBoletoBancario.calcularValorTotal(valores), 
			   configuracao, 
			   valores, 
			   dataReferencia,
			   codigoBoletoSantander
			   );
   }
		
   private static RListaImutavel<RValorCobranca> obterValoresPorDataVencimento(RConfiguracaoCobranca configuracaoCobranca, LocalDate dataVencimento) {
	   return Dependencies.get().opValorCobranca().obterValoresCobrancaPorDataVencimento(configuracaoCobranca, dataVencimento);
   }
}
