package org.guio.app.service;

import static org.guio.app.service.SBoletosTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import org.guio.app.*;
import org.guio.app.persistence.IOpValorCobranca;
import org.guio.app.service.BoletosMocks.MockDaoBoletoBancario;
import org.guio.data.*;
import org.guio.jooq.enums.*;
import org.junit.jupiter.api.*;

class SBoletosMultiplaConfiguracoesTest {

    MockDaoBoletoBancario dao;
    IPessoa pessoa;
    RDataReferencia dataRef;

    @BeforeEach
    void setUp() {
        pessoa     = criarPessoaFisica("Carlos", "Pereira", "98765432100");
        dataRef    = new RDataReferencia(LocalDate.of(2025, 9, 1));
        dao = new BoletosMocks.MockDaoBoletoBancario();

        var uuid1   = UUID.randomUUID();
        var uuid2   = UUID.randomUUID();
        var config1 = criarConfiguracao(uuid1, LocalDate.of(2024, 11, 5),  List.of(Tipovalorcobranca.ALUGUEL));
        var config2 = criarConfiguracao(uuid2, LocalDate.of(2024, 11, 19), List.of(Tipovalorcobranca.TAXA_CONDOMINIAL));

        var valoresPorConfig = Map.of(
            uuid1, List.of(criarValor(Tipovalorcobranca.ALUGUEL,          "2000.00")),
            uuid2, List.of(criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "983.20"))
        );

        Dependencies.close();
        Dependencies.initializeCustom(new RDependencies(
            new BoletosMocks.MockPessoa(pessoa),
            new BoletosMocks.MockConfiguracaoCobranca(pessoa.uuid(), List.of(config1, config2)),
            new IOpValorCobranca() {
                @Override
                public RListaImutavel<RValorCobranca> obterValoresCobrancaPorDataVencimento(
                        RConfiguracaoCobranca config, LocalDate data) {
                    return new RListaImutavel<>(
                        valoresPorConfig.getOrDefault(config.uuidConfiguracaoCobrancaContrato(), List.of())
                    );
                }
                @Override
                public RListaImutavel<RValorCobranca> obterValoresCobrancaPorBoleto(UUID uuid) {
                    return RListaImutavel.vazia();
                }
            },
            dao
        ));
    }

    @AfterEach
    void tearDown() {
        Dependencies.close();
    }

    @Test
    void insereUmRascunhoPorConfiguracao() {
        SBoletos.incluirRascunhosDeValoresEmAberto(pessoa.uuid(), dataRef);

        assertEquals(2, dao.getInseridos().size());

        var tiposInseridos = dao.getInseridos().stream()
            .flatMap(r -> r.valores().stream())
            .map(RValorCobranca::tipo)
            .collect(Collectors.toSet());

        assertTrue(tiposInseridos.contains(Tipovalorcobranca.ALUGUEL));
        assertTrue(tiposInseridos.contains(Tipovalorcobranca.TAXA_CONDOMINIAL));
    }
}
