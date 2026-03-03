package org.guio.app;

import org.guio.app.persistence.IOpBoletoBancario;
import org.guio.app.persistence.IOpConfiguracaoCobranca;
import org.guio.app.persistence.IOpPessoa;
import org.guio.app.persistence.IOpValorCobranca;

public record RDependencies(
	IOpPessoa opPessoaUsuario,
	IOpConfiguracaoCobranca opConfiguracaoCobranca,
	IOpValorCobranca opValorCobranca,
	IOpBoletoBancario opBoletoBancario
) {}