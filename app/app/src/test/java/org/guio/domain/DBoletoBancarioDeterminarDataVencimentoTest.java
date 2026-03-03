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

class DBoletoBancarioDeterminarDataVencimentoTest {

    static Stream<Arguments> cenarios() {
        return Stream.of(
            // Dados do CSV: dueDate=2025-12-20, datareferencia=2025-12-01
            Arguments.of(
                "Dia 20 de dezembro (config iniciada dia 20)",
                criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 11, 20), List.of(Tipovalorcobranca.ALUGUEL)),
                LocalDate.of(2025, 12, 1),
                LocalDate.of(2025, 12, 20)
            ),
            // Dados do CSV: dueDate=2026-02-05, datareferencia=2026-02-01
            Arguments.of(
                "Dia 5 de fevereiro (config iniciada dia 5)",
                criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 11, 5), List.of(Tipovalorcobranca.ALUGUEL)),
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 5)
            ),
            // Dados do CSV: dueDate=2025-09-19, datareferencia=2025-09-01
            Arguments.of(
                "Dia 19 de setembro (config iniciada dia 19)",
                criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 11, 19), List.of(Tipovalorcobranca.ALUGUEL)),
                LocalDate.of(2025, 9, 1),
                LocalDate.of(2025, 9, 19)
            ),
            // Dados do CSV: dueDate=2025-11-05, datareferencia=2025-11-01
            Arguments.of(
                "Dia 5 de novembro (config iniciada dia 5)",
                criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 11, 5), List.of(Tipovalorcobranca.ALUGUEL)),
                LocalDate.of(2025, 11, 1),
                LocalDate.of(2025, 11, 5)
            ),
            // Dia 31 em fevereiro: deve ser truncado para o último dia do mês
            Arguments.of(
                "Dia 31 em fevereiro: truncado para 28",
                criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO, LocalDate.of(2024, 1, 31), List.of(Tipovalorcobranca.ALUGUEL)),
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 28)
            ),
            // ULTIMO_DIA_DO_MES em dezembro
            Arguments.of(
                "Último dia de dezembro de 2025 = 31",
                criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.ULTIMO_DIA_DO_MES, LocalDate.of(2024, 11, 12), List.of(Tipovalorcobranca.ALUGUEL)),
                LocalDate.of(2025, 12, 1),
                LocalDate.of(2025, 12, 31)
            ),
            // ULTIMO_DIA_DO_MES em fevereiro
            Arguments.of(
                "Último dia de fevereiro de 2026 = 28",
                criarConfiguracao(UUID.randomUUID(), Tipocalculodatavencimento.ULTIMO_DIA_DO_MES, LocalDate.of(2024, 11, 12), List.of(Tipovalorcobranca.ALUGUEL)),
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 28)
            )
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cenarios")
    void deveRetornarDataCorreta(
            String descricao,
            RConfiguracaoCobranca configuracao,
            LocalDate dataReferencia,
            LocalDate dataVencimentoEsperada) {

        var resultado = DBoletoBancario.determinarDataVencimento(configuracao, new RDataReferencia(dataReferencia));

        assertEquals(dataVencimentoEsperada, resultado, descricao);
    }
}
