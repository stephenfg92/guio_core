package org.guio.app.service;

import org.guio.app.Dependencies;
import org.guio.data.IPessoa;
import org.guio.data.RListaImutavel;
import java.util.Optional;
import java.util.UUID;

public class SPessoa {

    private SPessoa() {}

    static RListaImutavel<IPessoa> obterPessoasPagadorasComConfiguracoesDeCobrancaAtivas() {
    	return Dependencies.get().opPessoaUsuario().obterPessoasPagadorasComConfiguracoesDeCobrancaAtivas();
    }
    
    static Optional<IPessoa> obterPessoaPorUUID(UUID uuidPessoa) {
    	return Dependencies.get().opPessoaUsuario().findByUUID(uuidPessoa);
    }

}
