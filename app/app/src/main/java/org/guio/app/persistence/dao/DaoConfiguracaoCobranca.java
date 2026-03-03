package org.guio.app.persistence.dao;

import org.guio.data.RPeriodoRepeticao;
import org.guio.jooq.enums.Tipovalorcobranca;
import org.guio.jooq.tables.Pessoa;
import org.guio.app.persistence.IOpConfiguracaoCobranca;
import org.guio.data.RConfiguracaoCobranca;
import org.guio.data.RConfiguracaoJuros;
import org.guio.data.RConfiguracaoMulta;
import org.guio.data.RConfiguracaoProtesto;
import org.guio.data.RListaImutavel;
import org.jooq.DSLContext;
import org.jooq.Record;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.guio.jooq.tables.Pessoa.PESSOA;
import static org.guio.jooq.tables.Perfilcobranca.PERFILCOBRANCA;
import static org.guio.jooq.tables.Configuracaocobranca.CONFIGURACAOCOBRANCA;
import static org.guio.jooq.tables.Configuracaoprotesto.CONFIGURACAOPROTESTO;
import static org.guio.jooq.tables.Configuracaomulta.CONFIGURACAOMULTA;
import static org.guio.jooq.tables.Configuracaojuros.CONFIGURACAOJUROS;

public class DaoConfiguracaoCobranca implements IOpConfiguracaoCobranca {
    private final DSLContext dsl;
    private static final Pessoa PP = PESSOA.as("pessoaPagadora");

    public DaoConfiguracaoCobranca (DSLContext dsl) {
        this.dsl = dsl;
    }

    public RListaImutavel<RConfiguracaoCobranca> obterConfiguracoesCobrancaPorUuidPessoaPagadora(UUID uuidPessoa) {
        var query = dsl
            .select(
                // Pessoa pagadora
                PP.ID.as("idPessoaPagadora"),
                PP.UUID.as("uuidPessoaPagadora"),
                
                // Campos da Configuração de Cobrança Contrato
                PERFILCOBRANCA.UUID,
                PERFILCOBRANCA.DATAINICIO,
                PERFILCOBRANCA.DATAFIM,
                
                // Campos da Configuração Base
                CONFIGURACAOCOBRANCA.TIPOPERIODO,
                CONFIGURACAOCOBRANCA.TAMANHOPERIODO,
                CONFIGURACAOCOBRANCA.TIPOCALCULODATAVENCIMENTO,
                CONFIGURACAOCOBRANCA.TIPOSVALOROBRIGATORIOS,
                
                // Campos da Configuração de Protesto
                CONFIGURACAOPROTESTO.TIPOPROTESTO,
                CONFIGURACAOPROTESTO.QUANTIDADEDIASAPOSVENCIMENTO.as("protestoDiasAposVencimento"),
                
                // Campos da Configuração de Multa
                CONFIGURACAOMULTA.PERCENTUALMULTA,
                CONFIGURACAOMULTA.QUANTIDADEDIASAPOSVENCIMENTO.as("multaDiasAposVencimento"),
                
                // Campos da Configuração de Juros
                CONFIGURACAOJUROS.PERCENTUALJUROSMENSAIS
            )
            .from(PERFILCOBRANCA)
            .join(PP)
                .on(PERFILCOBRANCA.IDPESSOAPAGADORA.eq(PP.ID))
            .join(CONFIGURACAOCOBRANCA)
                .on(PERFILCOBRANCA.IDCONFIGURACAOCOBRANCA.eq(CONFIGURACAOCOBRANCA.ID))
            .join(CONFIGURACAOPROTESTO)
                .on(CONFIGURACAOCOBRANCA.IDCONFIGURACAOPROTESTO.eq(CONFIGURACAOPROTESTO.ID))
            .join(CONFIGURACAOMULTA)
                .on(CONFIGURACAOCOBRANCA.IDCONFIGURACAOMULTA.eq(CONFIGURACAOMULTA.ID))
            .join(CONFIGURACAOJUROS)
                .on(CONFIGURACAOCOBRANCA.IDCONFIGURACAOJUROS.eq(CONFIGURACAOJUROS.ID))
            .where(PP.UUID.eq(uuidPessoa))
                .and(PERFILCOBRANCA.ATIVO.eq(true))
                .and(CONFIGURACAOCOBRANCA.ATIVO.eq(true))
                .and(CONFIGURACAOPROTESTO.ATIVO.eq(true))
                .and(CONFIGURACAOMULTA.ATIVO.eq(true))
                .and(CONFIGURACAOJUROS.ATIVO.eq(true))
            .orderBy(PERFILCOBRANCA.ID);
        
        var result = query.fetch();
        
        List<RConfiguracaoCobranca> configuracoes = new ArrayList<>();
        
        for (Record r : result) {
            // Criando o objeto de período
            RPeriodoRepeticao periodoCobranca = new RPeriodoRepeticao(
                r.get(CONFIGURACAOCOBRANCA.TIPOPERIODO),
                r.get(CONFIGURACAOCOBRANCA.TAMANHOPERIODO)
            );
            
            // Valores obrigatórios
            RListaImutavel<Tipovalorcobranca> valoresObrigatorios = 
            		converterValoresArray(r.get(CONFIGURACAOCOBRANCA.TIPOSVALOROBRIGATORIOS, String[].class));
            
            // Criando configuração de protesto
            RConfiguracaoProtesto configuracaoProtesto = new RConfiguracaoProtesto(
                r.get(CONFIGURACAOPROTESTO.TIPOPROTESTO),
                r.get("protestoDiasAposVencimento", Integer.class)
            );
            
            // Criando configuração de multa
            RConfiguracaoMulta configuracaoMulta = new RConfiguracaoMulta(
                r.get(CONFIGURACAOMULTA.PERCENTUALMULTA).intValue(),
                r.get("multaDiasAposVencimento", Integer.class)
            );
            
            // Criando configuração de juros
            RConfiguracaoJuros configuracaoJuros = new RConfiguracaoJuros(
                r.get(CONFIGURACAOJUROS.PERCENTUALJUROSMENSAIS).intValue()
            );
            
            // Criando a configuração de cobrança completa
            RConfiguracaoCobranca configuracao = new RConfiguracaoCobranca(
                r.get(PERFILCOBRANCA.UUID),
                periodoCobranca,
                r.get(CONFIGURACAOCOBRANCA.TIPOCALCULODATAVENCIMENTO),
                configuracaoProtesto,
                configuracaoMulta,
                configuracaoJuros,
                valoresObrigatorios,
                r.get(PERFILCOBRANCA.DATAINICIO),
                Optional.ofNullable(r.get(PERFILCOBRANCA.DATAFIM))
            );
            
            configuracoes.add(configuracao);
        }
        
        return new RListaImutavel<>(configuracoes);
    }

    @Override
    public Optional<RConfiguracaoCobranca> obterConfiguracaoCobrancaPorUuid(UUID uuidConfiguracao) {
        var query = dsl
            .select(
                // Campos da Configuração de Cobrança Contrato
                PERFILCOBRANCA.UUID,
                PERFILCOBRANCA.DATAINICIO,
                PERFILCOBRANCA.DATAFIM,

                // Campos da Configuração Base
                CONFIGURACAOCOBRANCA.TIPOPERIODO,
                CONFIGURACAOCOBRANCA.TAMANHOPERIODO,
                CONFIGURACAOCOBRANCA.TIPOCALCULODATAVENCIMENTO,
                CONFIGURACAOCOBRANCA.TIPOSVALOROBRIGATORIOS,

                // Campos da Configuração de Protesto
                CONFIGURACAOPROTESTO.TIPOPROTESTO,
                CONFIGURACAOPROTESTO.QUANTIDADEDIASAPOSVENCIMENTO.as("protestoDiasAposVencimento"),

                // Campos da Configuração de Multa
                CONFIGURACAOMULTA.PERCENTUALMULTA,
                CONFIGURACAOMULTA.QUANTIDADEDIASAPOSVENCIMENTO.as("multaDiasAposVencimento"),

                // Campos da Configuração de Juros
                CONFIGURACAOJUROS.PERCENTUALJUROSMENSAIS
            )
            .from(PERFILCOBRANCA)
            .join(CONFIGURACAOCOBRANCA)
                .on(PERFILCOBRANCA.IDCONFIGURACAOCOBRANCA.eq(CONFIGURACAOCOBRANCA.ID))
            .join(CONFIGURACAOPROTESTO)
                .on(CONFIGURACAOCOBRANCA.IDCONFIGURACAOPROTESTO.eq(CONFIGURACAOPROTESTO.ID))
            .join(CONFIGURACAOMULTA)
                .on(CONFIGURACAOCOBRANCA.IDCONFIGURACAOMULTA.eq(CONFIGURACAOMULTA.ID))
            .join(CONFIGURACAOJUROS)
                .on(CONFIGURACAOCOBRANCA.IDCONFIGURACAOJUROS.eq(CONFIGURACAOJUROS.ID))
            .where(PERFILCOBRANCA.UUID.eq(uuidConfiguracao))
            .and(PERFILCOBRANCA.ATIVO.eq(true)) 
            .and(CONFIGURACAOCOBRANCA.ATIVO.eq(true))
            .and(CONFIGURACAOPROTESTO.ATIVO.eq(true))
            .and(CONFIGURACAOMULTA.ATIVO.eq(true))
            .and(CONFIGURACAOJUROS.ATIVO.eq(true));

        // Usa fetchOptional para buscar no máximo um registro
        return query.fetchOptional()
                    .map(this::mapRecordToConfiguracaoCobranca);
    }
    
    private RConfiguracaoCobranca mapRecordToConfiguracaoCobranca(Record r) {
        // Criando o objeto de período
       RPeriodoRepeticao periodoCobranca = new RPeriodoRepeticao(
           r.get(CONFIGURACAOCOBRANCA.TIPOPERIODO),
            // Assuming tamanhoPeriodo maps directly to int constructor of RQtdPositiva
           r.get(CONFIGURACAOCOBRANCA.TAMANHOPERIODO)
       );

       // Criando configuração de protesto
       RConfiguracaoProtesto configuracaoProtesto = new RConfiguracaoProtesto(
           r.get(CONFIGURACAOPROTESTO.TIPOPROTESTO),
           r.get("protestoDiasAposVencimento", Integer.class)
       );

       // Criando configuração de multa
       RConfiguracaoMulta configuracaoMulta = new RConfiguracaoMulta(
           // Assuming percentual maps directly to int constructor of RPercentual
           // Assuming dias maps directly to int in RPeriodo constructor overload
            r.get(CONFIGURACAOMULTA.PERCENTUALMULTA).intValue(),
            r.get("multaDiasAposVencimento", Integer.class)
        );


        // Criando configuração de juros
        RConfiguracaoJuros configuracaoJuros = new RConfiguracaoJuros(
            // Assuming percentual maps directly to int constructor of RPercentual
           r.get(CONFIGURACAOJUROS.PERCENTUALJUROSMENSAIS).intValue()
        );
        
        RListaImutavel<Tipovalorcobranca> valoresObrigatorios = 
        		converterValoresArray(r.get(CONFIGURACAOCOBRANCA.TIPOSVALOROBRIGATORIOS, String[].class));


        // Criando a configuração de cobrança completa
        return new RConfiguracaoCobranca(
           r.get(PERFILCOBRANCA.UUID),
           periodoCobranca,
           r.get(CONFIGURACAOCOBRANCA.TIPOCALCULODATAVENCIMENTO),
           configuracaoProtesto,
           configuracaoMulta,
           configuracaoJuros,
           valoresObrigatorios,
           r.get(PERFILCOBRANCA.DATAINICIO),
           Optional.ofNullable(r.get(PERFILCOBRANCA.DATAFIM))
       );
   }
    
    private RListaImutavel<Tipovalorcobranca> converterValoresArray(String[] arrayTipos) {
        if (arrayTipos == null || arrayTipos.length == 0) {
            return RListaImutavel.vazia();
        }
        
        List<Tipovalorcobranca> tipos = Arrays.stream(arrayTipos)
            .filter(Objects::nonNull)
            .map(Tipovalorcobranca::valueOf)
            .collect(Collectors.toList());
        
        return new RListaImutavel<>(tipos);
    }
}