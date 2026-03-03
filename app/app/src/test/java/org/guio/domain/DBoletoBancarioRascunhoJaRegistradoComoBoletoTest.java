package org.guio.domain;

import static org.guio.domain.BoletoTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.guio.data.*;
import org.guio.jooq.enums.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

class DBoletoBancarioRascunhoJaRegistradoComoBoletoTest {

    static Stream<Arguments> cenarios() {
        var dataRef  = new RDataReferencia(LocalDate.of(2025, 12, 1));
        var dataVenc = LocalDate.of(2025, 12, 20);
        var conf     = criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 1, 20), List.of(Tipovalorcobranca.ALUGUEL));

        var valores2000  = RListaImutavel.of(criarValor(Tipovalorcobranca.ALUGUEL, "2000.00"));
        var rascunho     = criarRascunho(conf, dataVenc, dataRef, valores2000);

        var boletoMesmos   = criarBoletoAguardandoEmissao(dataVenc, dataRef, conf.periodoCobranca(), valores2000);
        var boletoValorDif = criarBoletoAguardandoEmissao(dataVenc, dataRef, conf.periodoCobranca(), RListaImutavel.of(criarValor(Tipovalorcobranca.ALUGUEL, "1999.00")));
        var boletoDataDif  = criarBoletoAguardandoEmissao(LocalDate.of(2025, 11, 20), new RDataReferencia(LocalDate.of(2025, 11, 1)), conf.periodoCobranca(), valores2000);

        var conf2        = criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 1, 20), List.of(Tipovalorcobranca.ALUGUEL));
        var valores983   = RListaImutavel.of(criarValor(Tipovalorcobranca.ALUGUEL, "983.20"));
        var rascunho2    = criarRascunho(conf2, dataVenc, dataRef, valores983);
        var boletoTipoDif = criarBoletoAguardandoEmissao(dataVenc, dataRef, conf2.periodoCobranca(), RListaImutavel.of(criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "983.20")));

        return Stream.of(
            Arguments.of("Boletos com mesmos valores",      rascunho,  RListaImutavel.of((IBoletoBancario) boletoMesmos),   true),
            Arguments.of("Sem boletos existentes",          rascunho,  RListaImutavel.<IBoletoBancario>vazia(),              false),
            Arguments.of("Valor total diferente",           rascunho,  RListaImutavel.of((IBoletoBancario) boletoValorDif),  false),
            Arguments.of("Data de referência diferente",    rascunho,  RListaImutavel.of((IBoletoBancario) boletoDataDif),   false),
            Arguments.of("Tipo de valor diferente",         rascunho2, RListaImutavel.of((IBoletoBancario) boletoTipoDif),  false)
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cenarios")
    void deveRetornarResultadoCorreto(
            String descricao,
            RBoletoBancarioRascunho rascunho,
            RListaImutavel<IBoletoBancario> boletos,
            boolean esperado) {

        assertEquals(esperado, DBoletoBancario.rascunhoJaRegistradoComoBoleto(rascunho, boletos), descricao);
    }
}
