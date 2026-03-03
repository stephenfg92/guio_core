package org.guio.data;

import java.math.BigDecimal;
import java.time.LocalDate;

public sealed interface IBoletoBancario permits RBoletoBancarioAguardandoEmissao, RBoletoBancarioEmitido {

	BigDecimal valor();
	LocalDate dataVencimento();
	RPeriodoRepeticao periodoCobranca();
	RListaImutavel<RValorCobranca> valores();
	RDataReferencia dataReferencia();
}
