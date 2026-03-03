package org.guio.domain;

import static org.guio.domain.BoletoTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import org.guio.data.*;
import org.guio.jooq.enums.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

class DBoletoBancarioCalcularValorTotalTest {

    static Stream<Arguments> cenarios() {
        return Stream.of(
            Arguments.of(
                "Boleto ALPHA (dez/2025): 6 valores somam 3233.76",
                new RListaImutavel<>(List.of(
                    criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "983.20"),
                    criarValor(Tipovalorcobranca.TARIFA_BANCARIA,  "7.64"),
                    criarValor(Tipovalorcobranca.IPTU,             "0.00"),
                    criarValor(Tipovalorcobranca.ALUGUEL,          "2159.55"),
                    criarValor(Tipovalorcobranca.CONSUMO_AGUA,     "43.62"),
                    criarValor(Tipovalorcobranca.CONSUMO_GAS,      "39.75")
                )),
                new BigDecimal("3233.76")
            ),
            Arguments.of(
                "Boleto BETA (fev/2026): 3 valores somam 3574.69",
                new RListaImutavel<>(List.of(
                    criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "742.00"),
                    criarValor(Tipovalorcobranca.ALUGUEL,          "2782.68"),
                    criarValor(Tipovalorcobranca.IPTU,             "50.01")
                )),
                new BigDecimal("3574.69")
            ),
            Arguments.of(
                "Boleto GAMMA (set/2025): 5 valores somam 1743.46",
                new RListaImutavel<>(List.of(
                    criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "983.20"),
                    criarValor(Tipovalorcobranca.IPTU,             "240.17"),
                    criarValor(Tipovalorcobranca.TARIFA_BANCARIA,  "7.64"),
                    criarValor(Tipovalorcobranca.CONSUMO_AGUA,     "228.56"),
                    criarValor(Tipovalorcobranca.CONSUMO_GAS,      "283.89")
                )),
                new BigDecimal("1743.46")
            ),
            Arguments.of(
                "Boleto DELTA (nov/2025): 2 valores somam 2452.79",
                new RListaImutavel<>(List.of(
                    criarValor(Tipovalorcobranca.TARIFA_BANCARIA, "7.64"),
                    criarValor(Tipovalorcobranca.ALUGUEL,         "2445.15")
                )),
                new BigDecimal("2452.79")
            ),
            Arguments.of(
                "Lista vazia retorna zero",
                new RListaImutavel<>(List.<RValorCobranca>of()),
                BigDecimal.ZERO
            )
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cenarios")
    void deveRetornarSomaCorreta(
            String descricao,
            RListaImutavel<RValorCobranca> valores,
            BigDecimal totalEsperado) {

        var resultado = DBoletoBancario.calcularValorTotal(valores);

        assertEquals(0, totalEsperado.compareTo(resultado), descricao);
    }
}
