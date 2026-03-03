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

class SBoletosCodigoBoletoSantanderTest {

    MockDaoBoletoBancario dao;
    IPessoa pessoa;
    RDataReferencia dataRef;

    @BeforeEach
    void setUp() {
        pessoa     = criarPessoaFisica("Stephen", "Guarda", "40549228802");
        dataRef    = new RDataReferencia(LocalDate.of(2025, 9, 1));
        dao = new MockDaoBoletoBancario();

        var configUUID = UUID.randomUUID();
        var config     = criarConfiguracao(configUUID, LocalDate.of(2024, 11, 19), List.of(Tipovalorcobranca.TARIFA_BANCARIA));
        var valores    = List.of(criarValor(Tipovalorcobranca.TARIFA_BANCARIA, "7.64"));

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
    void codigoGeradoEhAlfanumericoComAte15Caracteres() {
        SBoletos.incluirRascunhosDeValoresEmAberto(pessoa.uuid(), dataRef);

        assertEquals(1, dao.getInseridos().size());
        var codigo = dao.getInseridos().get(0).codigoBoletoSantander().gerarCodigo();

        assertTrue(codigo.length() <= 15,
            "Esperado máximo 15 caracteres, tinha: " + codigo.length());
        assertTrue(codigo.matches("^[a-zA-Z0-9]+$"),
            "Esperado alfanumérico, era: " + codigo);
    }
}
