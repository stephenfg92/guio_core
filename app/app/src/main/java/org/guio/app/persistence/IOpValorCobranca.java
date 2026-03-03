package org.guio.app.persistence;

import java.time.LocalDate;
import java.util.UUID;

import org.guio.data.RConfiguracaoCobranca;
import org.guio.data.RListaImutavel;
import org.guio.data.RValorCobranca;

public interface IOpValorCobranca {
	RListaImutavel<RValorCobranca> obterValoresCobrancaPorDataVencimento(RConfiguracaoCobranca configuracaoCobranca, LocalDate dataVencimento);
	RListaImutavel<RValorCobranca> obterValoresCobrancaPorBoleto(UUID uuidBoletoBancario);
}
