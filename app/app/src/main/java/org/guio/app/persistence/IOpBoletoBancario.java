package org.guio.app.persistence;

import java.util.UUID;

import org.guio.data.RBoletoBancarioRascunho;
import org.guio.data.RDataReferencia;
import org.guio.data.RListaImutavel;
import org.guio.data.IBoletoBancario;
import org.guio.data.RBoletoBancarioAguardandoEmissao;

public interface IOpBoletoBancario {
	
	RListaImutavel<RBoletoBancarioAguardandoEmissao> incluirRascunhosBoletoBancario(RListaImutavel<RBoletoBancarioRascunho> rascunhos);

	RListaImutavel<IBoletoBancario> obterBoletos(UUID uuidPessoaPagadora, RDataReferencia dataReferencia);
}
