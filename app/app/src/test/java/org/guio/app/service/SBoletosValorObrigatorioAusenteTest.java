package org.guio.app.service;

import static org.guio.app.service.SBoletosTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.guio.app.*;
import org.guio.app.service.BoletosMocks.MockDaoBoletoBancario;
import org.guio.data.*;
import org.guio.jooq.enums.*;
import org.junit.jupiter.api.*;

class SBoletosValorObrigatorioAusenteTest {

    MockDaoBoletoBancario dao;
    IPessoa pessoa;
    RDataReferencia dataRef;

    @BeforeEach
    void setUp() {
        pessoa     = criarPessoaFisica("Maria", "Santos", "12345678901");
        dataRef    = new RDataReferencia(LocalDate.of(2025, 9, 1));
        dao = new BoletosMocks.MockDaoBoletoBancario();

        var configUUID = UUID.randomUUID();
        var config     = criarConfiguracao(configUUID, LocalDate.of(2024, 11, 5),
            List.of(Tipovalorcobranca.ALUGUEL, Tipovalorcobranca.TARIFA_BANCARIA));
        var valores    = List.of(criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "983.20"));

        Dependencies.close();
        Dependencies.initializeCustom(new RDependencies(
            new BoletosMocks.MockPessoa(pessoa),
            new BoletosMocks.MockConfiguracaoCobranca(pessoa.uuid(), List.of(config)),
            new BoletosMocks.MockValorCobranca(configUUID, valores),
            dao
        ));
    }

    @AfterEach
    void tearDown() {
        Dependencies.close();
    }

    @Test
    void naoInsereQuandoFaltaValorObrigatorio() {
        SBoletos.incluirRascunhosDeValoresEmAberto(pessoa.uuid(), dataRef);

        assertEquals(0, dao.getInseridos().size());
    }
}
