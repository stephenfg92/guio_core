package org.guio.app.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import org.guio.app.Dependencies;
import org.guio.app.RDependencies;
import org.guio.data.*;
import org.guio.jooq.enums.*;
import org.junit.jupiter.params.provider.Arguments;

final class SBoletosTestFixtures {

    private SBoletosTestFixtures() {}

    record CenarioBoleto(
        String descricao,
        String nomePagador,
        String sobrenomePagador,
        String cpfPagador,
        int diaDaConfig,
        LocalDate dataReferencia,
        LocalDate dataVencimentoEsperada,
        List<Tipovalorcobranca> tiposObrigatorios,
        List<RValorCobranca> valores,
        BigDecimal totalEsperado
    ) {
        @Override public String toString() { return descricao; }
    }

    static IPessoa.RPessoaFisica criarPessoaFisica(String nome, String sobrenome, String cpf) {
        return new IPessoa.RPessoaFisica(
            UUID.randomUUID(), true, nome, sobrenome, cpf,
            LocalDate.of(1990, 1, 1), Tipogenero.MASCULINO, List.of()
        );
    }

    static RConfiguracaoCobranca criarConfiguracao(
            UUID uuid,
            LocalDate dataInicio,
            List<Tipovalorcobranca> obrigatorios) {
        return new RConfiguracaoCobranca(
            uuid,
            new RPeriodoRepeticao(Tipoperiodo.MESES, 1),
            Tipocalculodatavencimento.DATA_INICIO_MAIS_PERIODO,
            new RConfiguracaoProtesto(Tipoprotesto.DIAS_CORRIDOS, 30),
            new RConfiguracaoMulta(10, 1),
            new RConfiguracaoJuros(1),
            new RListaImutavel<>(obrigatorios),
            dataInicio,
            Optional.empty()
        );
    }

    static RValorCobranca criarValor(Tipovalorcobranca tipo, String valor) {
        return new RValorCobranca(
            UUID.randomUUID(),
            new BigDecimal(valor),
            tipo,
            new RIntervaloDatasAberto(LocalDate.of(2024, 1, 1)),
            Optional.empty()
        );
    }

    static void configurarDependencias(
            IPessoa pessoa,
            RConfiguracaoCobranca config,
            List<RValorCobranca> valores,
            BoletosMocks.MockDaoBoletoBancario dao) {
        Dependencies.close();
        Dependencies.initializeCustom(new RDependencies(
            new BoletosMocks.MockPessoa(pessoa),
            new BoletosMocks.MockConfiguracaoCobranca(pessoa.uuid(), List.of(config)),
            new BoletosMocks.MockValorCobranca(config.uuidConfiguracaoCobrancaContrato(), valores),
            dao
        ));
    }

    static Stream<Arguments> cenariosDoCSV() {
        var valoresHelds = List.of(
            criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "983.20"),
            criarValor(Tipovalorcobranca.TARIFA_BANCARIA,  "7.64"),
            criarValor(Tipovalorcobranca.IPTU,             "0.00"),
            criarValor(Tipovalorcobranca.ALUGUEL,          "2159.55"),
            criarValor(Tipovalorcobranca.CONSUMO_AGUA,     "43.62"),
            criarValor(Tipovalorcobranca.CONSUMO_GAS,      "39.75")
        );
        var valoresStephen = List.of(
            criarValor(Tipovalorcobranca.TAXA_CONDOMINIAL, "983.20"),
            criarValor(Tipovalorcobranca.IPTU,             "240.17"),
            criarValor(Tipovalorcobranca.TARIFA_BANCARIA,  "7.64"),
            criarValor(Tipovalorcobranca.CONSUMO_AGUA,     "228.56"),
            criarValor(Tipovalorcobranca.CONSUMO_GAS,      "283.89")
        );
        var valoresJuliana = List.of(
            criarValor(Tipovalorcobranca.TARIFA_BANCARIA, "7.64"),
            criarValor(Tipovalorcobranca.ALUGUEL,         "2445.15")
        );

        return Stream.of(
            Arguments.of(new CenarioBoleto(
                "ALPHA – dez/2025 – 6 valores – total 3233.76",
                "ALPHA", "UM", "01795098104",
                20, LocalDate.of(2025, 12, 1), LocalDate.of(2025, 12, 20),
                List.of(Tipovalorcobranca.ALUGUEL, Tipovalorcobranca.TAXA_CONDOMINIAL,
                        Tipovalorcobranca.IPTU,    Tipovalorcobranca.CONSUMO_AGUA,
                        Tipovalorcobranca.CONSUMO_GAS, Tipovalorcobranca.TARIFA_BANCARIA),
                valoresHelds, new BigDecimal("3233.76")
            )),
            Arguments.of(new CenarioBoleto(
                "BETA – set/2025 – 5 valores – total 1743.46",
                "BETA", "DOI", "40549228802",
                19, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 19),
                List.of(Tipovalorcobranca.TAXA_CONDOMINIAL, Tipovalorcobranca.IPTU,
                        Tipovalorcobranca.CONSUMO_AGUA,     Tipovalorcobranca.CONSUMO_GAS,
                        Tipovalorcobranca.TARIFA_BANCARIA),
                valoresStephen, new BigDecimal("1743.46")
            )),
            Arguments.of(new CenarioBoleto(
                "GAMMA – nov/2025 – 2 valores – total 2452.79",
                "GAMMA", "TRÊS", "16175899857",
                5, LocalDate.of(2025, 11, 1), LocalDate.of(2025, 11, 5),
                List.of(Tipovalorcobranca.ALUGUEL, Tipovalorcobranca.TARIFA_BANCARIA),
                valoresJuliana, new BigDecimal("2452.79")
            ))
        );
    }
}
