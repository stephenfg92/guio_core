package org.guio.app.persistence;

import java.util.Optional;
import java.util.UUID;

import org.guio.data.RConfiguracaoCobranca;
import org.guio.data.RListaImutavel;

public interface IOpConfiguracaoCobranca {
	RListaImutavel<RConfiguracaoCobranca> obterConfiguracoesCobrancaPorUuidPessoaPagadora(UUID uuidPessoa);
	Optional<RConfiguracaoCobranca> obterConfiguracaoCobrancaPorUuid(UUID uuidConfiguracao);
}
