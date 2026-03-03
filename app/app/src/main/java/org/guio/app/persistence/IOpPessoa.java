package org.guio.app.persistence;

import java.util.Optional;
import java.util.UUID;

import org.guio.data.IPessoa;
import org.guio.data.RListaImutavel;

public interface IOpPessoa {    
    Optional<IPessoa> findByUUID(UUID uuidPessoa);

	RListaImutavel<IPessoa> obterPessoasPagadorasComConfiguracoesDeCobrancaAtivas();
}

