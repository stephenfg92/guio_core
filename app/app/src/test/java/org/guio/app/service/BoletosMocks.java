package org.guio.app.service;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.*;

import org.guio.app.persistence.*;
import org.guio.data.*;

final class BoletosMocks {

    private BoletosMocks() {}
    
    static class MockDaoBoletoBancario implements IOpBoletoBancario {
        private final List<RBoletoBancarioRascunho> inseridos = new ArrayList<>();
        private final List<IBoletoBancario> existentes;

        MockDaoBoletoBancario(List<IBoletoBancario> existentes) {
            this.existentes = existentes;
        }

        MockDaoBoletoBancario() {
            this(Collections.emptyList());
        }

        List<RBoletoBancarioRascunho> getInseridos() {
            return Collections.unmodifiableList(inseridos);
        }

        @Override
        public RListaImutavel<RBoletoBancarioAguardandoEmissao> incluirRascunhosBoletoBancario(
                RListaImutavel<RBoletoBancarioRascunho> rascunhos) {
            inseridos.addAll(rascunhos.elementos());

            var aguardando = rascunhos.elementos().stream()
                .map(r -> new RBoletoBancarioAguardandoEmissao(
                    UUID.randomUUID(),
                    new RCodigoNSU(BigInteger.ONE, LocalDate.now()),
                    r.dataVencimento(),
                    r.valor(),
                    r.configuracao().periodoCobranca(),
                    r.valores(),
                    r.dataReferencia(),
                    r.codigoBoletoSantander().gerarCodigo()
                ))
                .toList();

            return new RListaImutavel<>(aguardando);
        }

        @Override
        public RListaImutavel<IBoletoBancario> obterBoletos(
                UUID uuidPessoaPagadora, RDataReferencia dataReferencia) {
            return new RListaImutavel<>(existentes);
        }
    }

    static class MockConfiguracaoCobranca implements IOpConfiguracaoCobranca {
        private final Map<UUID, List<RConfiguracaoCobranca>> porPessoa;

        MockConfiguracaoCobranca(UUID uuidPessoa, List<RConfiguracaoCobranca> configs) {
            this.porPessoa = Map.of(uuidPessoa, configs);
        }

        @Override
        public RListaImutavel<RConfiguracaoCobranca> obterConfiguracoesCobrancaPorUuidPessoaPagadora(UUID uuidPessoa) {
            return new RListaImutavel<>(porPessoa.getOrDefault(uuidPessoa, List.of()));
        }

        @Override
        public Optional<RConfiguracaoCobranca> obterConfiguracaoCobrancaPorUuid(UUID uuid) {
            return porPessoa.values().stream()
                .flatMap(Collection::stream)
                .filter(c -> c.uuidConfiguracaoCobrancaContrato().equals(uuid))
                .findFirst();
        }
    }

    static class MockValorCobranca implements IOpValorCobranca {
        private final Map<UUID, List<RValorCobranca>> porConfig;

        MockValorCobranca(UUID uuidConfig, List<RValorCobranca> valores) {
            this.porConfig = Map.of(uuidConfig, valores);
        }

        @Override
        public RListaImutavel<RValorCobranca> obterValoresCobrancaPorDataVencimento(
                RConfiguracaoCobranca configuracao, LocalDate dataVencimento) {
            return new RListaImutavel<>(
                porConfig.getOrDefault(configuracao.uuidConfiguracaoCobrancaContrato(), List.of())
            );
        }

        @Override
        public RListaImutavel<RValorCobranca> obterValoresCobrancaPorBoleto(UUID uuidBoletoBancario) {
            return RListaImutavel.vazia();
        }
    }

    static class MockPessoa implements IOpPessoa {
        private final Map<UUID, IPessoa> pessoas;

        MockPessoa(IPessoa... pessoas) {
            this.pessoas = new LinkedHashMap<>();
            for (var p : pessoas) this.pessoas.put(p.uuid(), p);
        }

        @Override
        public Optional<IPessoa> findByUUID(UUID uuid) {
            return Optional.ofNullable(pessoas.get(uuid));
        }

        @Override
        public RListaImutavel<IPessoa> obterPessoasPagadorasComConfiguracoesDeCobrancaAtivas() {
            return new RListaImutavel<>(new ArrayList<>(pessoas.values()));
        }
    }
}
