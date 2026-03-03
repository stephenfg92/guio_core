package org.guio.app.persistence.dao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.guio.app.persistence.IOpValorCobranca;
import org.guio.data.IIntervaloDatas;
import org.guio.data.RConfiguracaoCobranca;
import org.guio.data.RListaImutavel;
import org.guio.data.RValorCobranca;
import org.jooq.DSLContext;

import static org.guio.jooq.tables.Valorcobranca.VALORCOBRANCA;
import static org.guio.jooq.tables.Rvalorperfilcobranca.RVALORPERFILCOBRANCA;
import static org.guio.jooq.tables.Perfilcobranca.PERFILCOBRANCA;
import static org.guio.jooq.tables.Rboletovalorcobranca.RBOLETOVALORCOBRANCA;
import static org.guio.jooq.tables.Boletobancario.BOLETOBANCARIO;
import static org.jooq.impl.DSL.val;

public class DaoValorCobranca implements IOpValorCobranca {
    private final DSLContext dsl;

    public DaoValorCobranca(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public RListaImutavel<RValorCobranca> obterValoresCobrancaPorDataVencimento(
            RConfiguracaoCobranca configuracaoCobranca, LocalDate dataVencimento) {

        var query = dsl
            .select(
                VALORCOBRANCA.ID,
                VALORCOBRANCA.TIPOVALORCOBRANCA,
                VALORCOBRANCA.DATAINICIOCOBRANCA,
                VALORCOBRANCA.DATAFIMCOBRANCA,
                VALORCOBRANCA.DATAINICIOCOMPETENCIA,
                VALORCOBRANCA.DATAFIMCOMPETENCIA,
                VALORCOBRANCA.VALOR,
                VALORCOBRANCA.ATIVO,
                VALORCOBRANCA.UUID
            )
            .from(VALORCOBRANCA)
            .leftJoin(RVALORPERFILCOBRANCA)
                .on(VALORCOBRANCA.ID
                    .eq(RVALORPERFILCOBRANCA.IDVALORCOBRANCA))
            .leftJoin(PERFILCOBRANCA)
                .on(RVALORPERFILCOBRANCA.IDPERFILCOBRANCA
                    .eq(PERFILCOBRANCA.ID))
            .where(PERFILCOBRANCA.UUID.eq(configuracaoCobranca.uuidConfiguracaoCobrancaContrato()))
            .and(val(dataVencimento).greaterOrEqual(VALORCOBRANCA.DATAINICIOCOBRANCA))
            .and(
                VALORCOBRANCA.DATAFIMCOBRANCA.isNull()
                .or(val(dataVencimento).lessOrEqual(VALORCOBRANCA.DATAFIMCOBRANCA))
            )
            .and(VALORCOBRANCA.ATIVO.isTrue());
        
        var result = query.fetch();

        List<RValorCobranca> valoresCobranca = new ArrayList<>();
        

        for (var r : result) {
            IIntervaloDatas periodoCobranca = IIntervaloDatas.criar(
                r.get(VALORCOBRANCA.DATAINICIOCOBRANCA),
                r.get(VALORCOBRANCA.DATAFIMCOBRANCA)
            ).orElseThrow(() -> new IllegalStateException("Período de cobrança deve ter pelo menos data início"));

            Optional<IIntervaloDatas> competencia = IIntervaloDatas.criar(
                r.get(VALORCOBRANCA.DATAINICIOCOMPETENCIA),
                r.get(VALORCOBRANCA.DATAFIMCOMPETENCIA)
            );

            RValorCobranca valorCobranca = new RValorCobranca(
                r.get(VALORCOBRANCA.UUID),
                r.get(VALORCOBRANCA.VALOR),
                r.get(VALORCOBRANCA.TIPOVALORCOBRANCA),
                periodoCobranca,
                competencia
            );

            valoresCobranca.add(valorCobranca);
        }
        
        return new RListaImutavel<>(valoresCobranca);
    }
    
    @Override
    public RListaImutavel<RValorCobranca> obterValoresCobrancaPorBoleto(UUID uuidBoletoBancario) {
        List<Integer> idValores = dsl.select(RBOLETOVALORCOBRANCA.IDVALORCOBRANCA)
                .from(RBOLETOVALORCOBRANCA)
                .join(BOLETOBANCARIO).on(RBOLETOVALORCOBRANCA.IDBOLETOBANCARIO.eq(BOLETOBANCARIO.ID))
                .where(BOLETOBANCARIO.UUID.eq(uuidBoletoBancario))
                .fetchInto(Integer.class);

         var result = dsl.select(
                                VALORCOBRANCA.UUID,
                                VALORCOBRANCA.VALOR,
                                VALORCOBRANCA.TIPOVALORCOBRANCA,
                                VALORCOBRANCA.DATAINICIOCOBRANCA,
                                VALORCOBRANCA.DATAFIMCOBRANCA,
                                VALORCOBRANCA.DATAINICIOCOMPETENCIA,
                                VALORCOBRANCA.DATAFIMCOMPETENCIA
                           )
                           .from(VALORCOBRANCA)
                           .where(VALORCOBRANCA.ID.in(idValores))
                           .fetch();


         List<RValorCobranca> valores = result.stream()
        	        .map(r -> {
        	            IIntervaloDatas periodoCobranca = IIntervaloDatas.criar(
        	                r.get(VALORCOBRANCA.DATAINICIOCOBRANCA),
        	                r.get(VALORCOBRANCA.DATAFIMCOBRANCA)
        	            ).orElseThrow(() -> new IllegalStateException("Período de cobrança deve ter pelo menos data início"));

        	            Optional<IIntervaloDatas> competencia = IIntervaloDatas.criar(
        	                r.get(VALORCOBRANCA.DATAINICIOCOMPETENCIA),
        	                r.get(VALORCOBRANCA.DATAFIMCOMPETENCIA)
        	            );

        	            return new RValorCobranca(
        	                r.get(VALORCOBRANCA.UUID),
        	                r.get(VALORCOBRANCA.VALOR),
        	                r.get(VALORCOBRANCA.TIPOVALORCOBRANCA),
        	                periodoCobranca,
        	                competencia
        	            );
        	        })
        	        .toList();

       return new RListaImutavel<>(valores);
    }
}
