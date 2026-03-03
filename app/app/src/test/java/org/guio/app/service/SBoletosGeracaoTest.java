package org.guio.app.service;

import static org.guio.app.service.SBoletosTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.UUID;

import org.guio.app.Dependencies;
import org.guio.app.service.BoletosMocks.MockDaoBoletoBancario;
import org.guio.data.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

class SBoletosGeracaoTest {

    MockDaoBoletoBancario dao;

    @BeforeEach
    void setUp() {
        dao = new BoletosMocks.MockDaoBoletoBancario();
    }

    @AfterEach
    void tearDown() {
        Dependencies.close();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("org.guio.app.service.SBoletosTestFixtures#cenariosDoCSV")
    void insereBoletoComValorCorreto(SBoletosTestFixtures.CenarioBoleto cenario) {
        var pessoa = criarPessoaFisica(cenario.nomePagador(), cenario.sobrenomePagador(), cenario.cpfPagador());
        var config = criarConfiguracao(
            UUID.randomUUID(),
            LocalDate.of(2024, 11, cenario.diaDaConfig()),
            cenario.tiposObrigatorios()
        );
        configurarDependencias(pessoa, config, cenario.valores(), dao);

        var resultado = SBoletos.incluirRascunhosDeValoresEmAberto(
            pessoa.uuid(), new RDataReferencia(cenario.dataReferencia())
        );

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().size());
        assertEquals(1, dao.getInseridos().size());

        var rascunho = dao.getInseridos().get(0);
        assertEquals(0, cenario.totalEsperado().compareTo(rascunho.valor()),
            "Valor total: " + cenario.totalEsperado());
        assertEquals(cenario.dataVencimentoEsperada(), rascunho.dataVencimento());
        assertEquals(cenario.valores().size(), rascunho.valores().size());
    }
}
