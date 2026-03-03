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

class DBoletoBancarioValoresObrigatoriosTest {

    static Stream<Arguments> cenarios() {
        var dataRef  = new RDataReferencia(LocalDate.of(2025, 9, 1));
        var dataVenc = LocalDate.of(2025, 9, 19);

        var conf1 = criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 1, 5), List.of(Tipovalorcobranca.ALUGUEL, Tipovalorcobranca.TARIFA_BANCARIA));
        var conf2 = criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 1, 5), List.of(Tipovalorcobranca.ALUGUEL));
        var conf3 = criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 1, 5), List.of());
        var conf4 = criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 1, 5), List.of(Tipovalorcobranca.ALUGUEL, Tipovalorcobranca.TARIFA_BANCARIA, Tipovalorcobranca.IPTU));
        var conf5 = criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 1, 5), List.of(Tipovalorcobranca.ALUGUEL));

        return Stream.of(
            Arguments.of(
                "Possui todos os valores obrigatórios",
                criarRascunhoComValores(conf1, dataVenc, dataRef, List.of(
                    criarValor(Tipovalorcobranca.ALUGUEL,         "2000.00"),
                    criarValor(Tipovalorcobranca.TARIFA_BANCARIA, "7.64")
                )),
                conf1, true
            ),
            Arguments.of(
                "Possui os obrigatórios mais valores extras",
                criarRascunhoComValores(conf2, dataVenc, dataRef, List.of(
                    criarValor(Tipovalorcobranca.ALUGUEL,          "2000.00"),
                    criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "983.20"),
                    criarValor(Tipovalorcobranca.IPTU,             "240.17")
                )),
                conf2, true
            ),
            Arguments.of(
                "Nenhum valor obrigatório configurado: sempre ok",
                criarRascunhoComValores(conf3, dataVenc, dataRef, List.of(
                    criarValor(Tipovalorcobranca.ALUGUEL, "2000.00")
                )),
                conf3, true
            ),
            Arguments.of(
                "Falta um valor obrigatório (IPTU ausente)",
                criarRascunhoComValores(conf4, dataVenc, dataRef, List.of(
                    criarValor(Tipovalorcobranca.ALUGUEL,         "2000.00"),
                    criarValor(Tipovalorcobranca.TARIFA_BANCARIA, "7.64")
                    // IPTU ausente
                )),
                conf4, false
            ),
            Arguments.of(
                "Lista de valores do rascunho vazia mas há obrigatórios",
                criarRascunhoComValores(conf5, dataVenc, dataRef, List.of()),
                conf5, false
            )
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cenarios")
    void deveRetornarResultadoCorreto(
            String descricao,
            RBoletoBancarioRascunho rascunho,
            RConfiguracaoCobranca configuracao,
            boolean esperado) {

        assertEquals(esperado, DBoletoBancario.rascunhoPossuiAoMenosValoresObrigatorios(rascunho, configuracao), descricao);
    }
}
