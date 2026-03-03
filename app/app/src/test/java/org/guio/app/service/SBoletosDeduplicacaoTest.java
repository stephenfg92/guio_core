package org.guio.app.service;

import static org.guio.app.service.SBoletosTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.guio.app.*;
import org.guio.app.service.BoletosMocks.MockDaoBoletoBancario;
import org.guio.data.*;
import org.guio.jooq.enums.*;
import org.junit.jupiter.api.*;


class SBoletosDeduplicacaoTest {

    MockDaoBoletoBancario dao;
    IPessoa pessoa;
    RDataReferencia dataRef;

    @BeforeEach
    void setUp() {
        pessoa  = criarPessoaFisica("João", "Silva", "40549228802");
        dataRef = new RDataReferencia(LocalDate.of(2025, 9, 1));

        var configUUID   = UUID.randomUUID();
        var dataVenc     = LocalDate.of(2025, 9, 19);
        var config       = criarConfiguracao(configUUID, LocalDate.of(2024, 11, 19), List.of(Tipovalorcobranca.ALUGUEL));
        var listaValores = new RListaImutavel<>(List.of(criarValor(Tipovalorcobranca.ALUGUEL, "2000.00")));

        var boletoExistente = new RBoletoBancarioAguardandoEmissao(
            UUID.randomUUID(),
            new RCodigoNSU(BigInteger.ONE, LocalDate.now()),
            dataVenc,
            new BigDecimal("2000.00"),
            config.periodoCobranca(),
            listaValores,
            dataRef,
            "CODIGOTESTE01"
        );

        dao = new BoletosMocks.MockDaoBoletoBancario(List.of(boletoExistente));

        Dependencies.close();
        Dependencies.initializeCustom(new RDependencies(
            new BoletosMocks.MockPessoa(pessoa),
            new BoletosMocks.MockConfiguracaoCobranca(pessoa.uuid(), List.of(config)),
            new BoletosMocks.MockValorCobranca(configUUID, listaValores.elementos()),
            dao
        ));
    }

    @AfterEach
    void tearDown() {
        Dependencies.close();
    }

    @Test
    void naoInsereQuandoBoletoIdenticoJaExiste() {
        SBoletos.incluirRascunhosDeValoresEmAberto(pessoa.uuid(), dataRef);

        assertEquals(0, dao.getInseridos().size());
    }
}
