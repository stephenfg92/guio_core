package org.guio.app.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.UUID;

import org.guio.app.*;
import org.guio.data.*;
import org.junit.jupiter.api.*;

class SBoletosPessoaInexistenteTest {

    UUID uuidInexistente;
    RDataReferencia dataRef;

    @BeforeEach
    void setUp() {
        uuidInexistente = UUID.randomUUID();
        dataRef         = new RDataReferencia(LocalDate.of(2025, 9, 1));

        Dependencies.close();
        Dependencies.initializeCustom(new RDependencies(
            new BoletosMocks.MockPessoa(),
            new BoletosMocks.MockConfiguracaoCobranca(UUID.randomUUID(), java.util.List.of()),
            new BoletosMocks.MockValorCobranca(UUID.randomUUID(), java.util.List.of()),
            new BoletosMocks.MockDaoBoletoBancario()
        ));
    }

    @AfterEach
    void tearDown() {
        Dependencies.close();
    }

    @Test
    void retornaOptionalVazioParaPessoaInexistente() {
        var resultado = SBoletos.incluirRascunhosDeValoresEmAberto(uuidInexistente, dataRef);

        assertTrue(resultado.isEmpty());
    }
}
