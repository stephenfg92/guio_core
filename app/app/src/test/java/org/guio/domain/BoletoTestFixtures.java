package org.guio.domain;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.guio.data.*;
import org.guio.jooq.enums.*;

final class BoletoTestFixtures {

    private BoletoTestFixtures() {}

    static RConfiguracaoCobranca criarConfiguracao(
            UUID uuid,
            Tipocalculodatavencimento tipoCalculo,
            LocalDate dataInicio,
            List<Tipovalorcobranca> valoresObrigatorios) {
        return new RConfiguracaoCobranca(
            uuid,
            new RPeriodoRepeticao(Tipoperiodo.MESES, 1),
            tipoCalculo,
            new RConfiguracaoProtesto(Tipoprotesto.DIAS_CORRIDOS, 30),
            new RConfiguracaoMulta(10, 1),
            new RConfiguracaoJuros(1),
            new RListaImutavel<>(valoresObrigatorios),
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

    static IPessoa.RPessoaFisica criarPessoaFisica(String nome, String sobrenome, String cpf) {
        return new IPessoa.RPessoaFisica(
            UUID.randomUUID(), true, nome, sobrenome, cpf,
            LocalDate.of(1990, 1, 1), Tipogenero.MASCULINO, List.of()
        );
    }

    static RBoletoBancarioAguardandoEmissao criarBoletoAguardandoEmissao(
            LocalDate dataVencimento,
            RDataReferencia dataReferencia,
            RPeriodoRepeticao periodo,
            RListaImutavel<RValorCobranca> valores) {
        return new RBoletoBancarioAguardandoEmissao(
            UUID.randomUUID(),
            new RCodigoNSU(BigInteger.ONE, LocalDate.now()),
            dataVencimento,
            DBoletoBancario.calcularValorTotal(valores),
            periodo,
            valores,
            dataReferencia,
            "CODIGOTESTE01"
        );
    }

    /**
     * Cria um rascunho preservando a lista de valores exata — inclusive vazia.
     * Quando vazia, usa TARIFA_BANCARIA como valor de fachada para o total,
     * pois o construtor exige valor > 0.
     */
    static RBoletoBancarioRascunho criarRascunhoComValores(
            RConfiguracaoCobranca configuracao,
            LocalDate dataVencimento,
            RDataReferencia dataReferencia,
            List<RValorCobranca> valores) {
        var pessoa = criarPessoaFisica("João", "Silva", "40549228802");
        var valoresParaTotal = valores.isEmpty()
            ? RListaImutavel.of(criarValor(Tipovalorcobranca.TARIFA_BANCARIA, "7.64"))
            : new RListaImutavel<>(valores);
        return new RBoletoBancarioRascunho(
            dataVencimento,
            DBoletoBancario.calcularValorTotal(valoresParaTotal),
            configuracao,
            new RListaImutavel<>(valores),
            dataReferencia,
            new RCodigoBoletoSantander(pessoa, configuracao, dataVencimento)
        );
    }

    static RBoletoBancarioRascunho criarRascunho(
            RConfiguracaoCobranca configuracao,
            LocalDate dataVencimento,
            RDataReferencia dataReferencia,
            RListaImutavel<RValorCobranca> valores) {
        var pessoa = criarPessoaFisica("João", "Silva", "40549228802");
        return new RBoletoBancarioRascunho(
            dataVencimento,
            DBoletoBancario.calcularValorTotal(valores),
            configuracao,
            valores,
            dataReferencia,
            new RCodigoBoletoSantander(pessoa, configuracao, dataVencimento)
        );
    }
}
