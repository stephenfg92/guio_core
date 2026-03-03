# Procedimento: Cadastro de Pagador

## Como executar

Copie o script para o container:

```bash
sudo docker cp este_script.sql guio_postgres:/tmp/script.sql
```

No psql, rode:

```
\i /tmp/script.sql
```

## Script

```sql
SET search_path TO guio;
BEGIN;

WITH dados_configuracao AS (
    SELECT
        -- Dados do Endereço
        'Rua X'::text AS logradouro,
        000::integer AS numero,
        'Apartamento 000' AS complemento,
        'Bairro'::text AS bairro,
        1::integer AS idcidade,
        '00000001'::text AS cep,

        -- Dados da Pessoa Física
        'ALPHA'::text AS nome,
        'BETA da GAMMA DELTA'::text AS sobrenome,
        '1111111111'::text AS cpf,
        '1901-01-01'::date AS datanascimento,
        'FEMININO'::tipogenero AS tipogenero,

        -- Configuração de Cobrança
        'MESES'::tipoperiodo AS tipoperiodo,
        1::integer AS tamanhoperiodo,
        'DATA_INICIO_MAIS_PERIODO'::tipocalculodatavencimento AS tipocalculodatavencimento,
        ARRAY['ALUGUEL', 'TAXA_CONDOMINIAL', 'IPTU', 'CONSUMO_AGUA', 'CONSUMO_GAS', 'TARIFA_BANCARIA']::tipovalorcobranca[] AS tiposvalorobrigatorios,

        -- Dados do Contrato
        2::integer AS idpessoabeneficiada,
        '2025-12-01'::date AS datainicio_contrato,
        NULL::date AS datafim_contrato
),
dados_emails AS (
    SELECT * FROM (VALUES
        ('email@gmail.com')
    ) AS t(email)
),
dados_telefones AS (
    SELECT * FROM (VALUES
        ('55', '11', '999999999', 'MOVEL'::tipotelefone)
    ) AS t(codigopais, codigoarea, numero, tipotelefone)
),
dados_valores_individuais AS (
    SELECT * FROM (VALUES
        ('ALUGUEL'::tipovalorcobranca, 2500.00::numeric(19,4), '2025-12-01'::date, '2026-11-30'::date)
    ) AS t(tipovalorcobranca, valor, datainiciocobranca, datafimcobranca)
),
dados_valores_compartilhados AS (
    SELECT * FROM (VALUES
        ('TAXA_CONDOMINIAL'::tipovalorcobranca, 716.2000::numeric(19,4), '2025-01-01'::date, NULL::date),
        ('TARIFA_BANCARIA'::tipovalorcobranca, 7.6400::numeric(19,4), '2025-01-01'::date, NULL::date),
        ('IPTU'::tipovalorcobranca, 0.0000::numeric(19,4), '2025-12-01'::date, '2026-01-30'::date)
    ) AS t(tipovalorcobranca, valor, datainiciocobranca, datafimcobranca)
),
inserir_endereco AS (
    INSERT INTO guio.endereco (logradouro, numero, complemento, bairro, idcidade, cep, idpessoa)
    SELECT logradouro, numero, complemento, bairro, idcidade, cep, 2
    FROM dados_configuracao
    RETURNING idendereco
),
inserir_pessoa AS (
    INSERT INTO pessoa DEFAULT VALUES
    RETURNING idpessoa
),
inserir_pessoafisica AS (
    INSERT INTO pessoafisica (idpessoa, nome, sobrenome, cpf, datanascimento, tipogenero)
    SELECT
        (SELECT idpessoa FROM inserir_pessoa),
        nome, sobrenome, cpf, datanascimento, tipogenero
    FROM dados_configuracao
    RETURNING idpessoa
),
inserir_emails AS (
    INSERT INTO email (idpessoa, email)
    SELECT (SELECT idpessoa FROM inserir_pessoa), email
    FROM dados_emails
    RETURNING idemail, email
),
inserir_telefones AS (
    INSERT INTO telefone (idpessoa, codigopais, codigoarea, numero, tipotelefone)
    SELECT (SELECT idpessoa FROM inserir_pessoa), codigopais, codigoarea, numero, tipotelefone
    FROM dados_telefones
    RETURNING idtelefone, codigopais, codigoarea, numero
),
buscar_config AS (
    SELECT ccb.idconfiguracaocobrancabase
    FROM configuracaocobrancabase ccb
    CROSS JOIN dados_configuracao dc
    WHERE ccb.tipoperiodo = dc.tipoperiodo
      AND ccb.tamanhoperiodo = dc.tamanhoperiodo
      AND ccb.tipocalculodatavencimento = dc.tipocalculodatavencimento
      AND ccb.tiposvalorobrigatorios = dc.tiposvalorobrigatorios
),
inserir_contrato AS (
    INSERT INTO configuracaocobrancacontrato
        (idconfiguracaocobrancabase, idpessoapagadora, idpessoabeneficiada, idendereco, datainicio, datafim)
    SELECT
        (SELECT idconfiguracaocobrancabase FROM buscar_config),
        (SELECT idpessoa FROM inserir_pessoa),
        idpessoabeneficiada,
        (SELECT idendereco FROM inserir_endereco),
        datainicio_contrato,
        datafim_contrato
    FROM dados_configuracao
    RETURNING idconfiguracaocobrancacontrato
),
inserir_valores_individuais AS (
    INSERT INTO valorcobranca (tipovalorcobranca, valor, datainiciocobranca, datafimcobranca)
    SELECT tipovalorcobranca, valor, datainiciocobranca, datafimcobranca
    FROM dados_valores_individuais
    RETURNING idvalorcobranca, tipovalorcobranca, valor
),
relacionar_valores_individuais AS (
    INSERT INTO relacionamentovalorconfiguracaocobrancacontrato (idconfiguracaocobrancacontrato, idvalorcobranca)
    SELECT
        (SELECT idconfiguracaocobrancacontrato FROM inserir_contrato),
        idvalorcobranca
    FROM inserir_valores_individuais
    RETURNING idrelacionamento
),
identificar_valores_existentes AS (
    SELECT
        vd.tipovalorcobranca,
        vd.valor,
        vd.datainiciocobranca,
        vd.datafimcobranca,
        vc.idvalorcobranca
    FROM dados_valores_compartilhados vd
    LEFT JOIN valorcobranca vc ON
        vc.tipovalorcobranca = vd.tipovalorcobranca
        AND vc.valor = vd.valor
        AND vc.datainiciocobranca = vd.datainiciocobranca
        AND vc.datafimcobranca IS NOT DISTINCT FROM vd.datafimcobranca
        AND vc.ativo = true
),
inserir_valores_novos AS (
    INSERT INTO valorcobranca (tipovalorcobranca, valor, datainiciocobranca, datafimcobranca)
    SELECT tipovalorcobranca, valor, datainiciocobranca, datafimcobranca
    FROM identificar_valores_existentes
    WHERE idvalorcobranca IS NULL
    RETURNING idvalorcobranca, tipovalorcobranca, valor
),
unir_valores_compartilhados AS (
    SELECT idvalorcobranca, tipovalorcobranca, valor
    FROM identificar_valores_existentes
    WHERE idvalorcobranca IS NOT NULL
    UNION ALL
    SELECT idvalorcobranca, tipovalorcobranca, valor
    FROM inserir_valores_novos
),
relacionar_valores_compartilhados AS (
    INSERT INTO relacionamentovalorconfiguracaocobrancacontrato (idconfiguracaocobrancacontrato, idvalorcobranca)
    SELECT
        (SELECT idconfiguracaocobrancacontrato FROM inserir_contrato),
        idvalorcobranca
    FROM unir_valores_compartilhados
    RETURNING idrelacionamento
),
resumo AS (
    SELECT 1 as ordem, 'PESSOA' as entidade,
           (SELECT idpessoa FROM inserir_pessoa)::text as id_criado,
           (SELECT nome || ' ' || sobrenome || ' - CPF: ' || cpf FROM dados_configuracao) as detalhes
    UNION ALL
    SELECT 2, 'ENDERECO',
           (SELECT idendereco FROM inserir_endereco)::text,
           (SELECT logradouro || ', ' || numero FROM dados_configuracao)
    UNION ALL
    SELECT 3, 'CONTRATO',
           (SELECT idconfiguracaocobrancacontrato FROM inserir_contrato)::text,
           'Data início: ' || (SELECT datainicio_contrato FROM dados_configuracao)::text
    UNION ALL
    SELECT 4, 'EMAIL',
           idemail::text,
           email
    FROM inserir_emails
    UNION ALL
    SELECT 5, 'TELEFONE',
           idtelefone::text,
           '+' || codigopais || ' (' || codigoarea || ') ' || numero
    FROM inserir_telefones
    UNION ALL
    SELECT 6, 'VALOR INDIVIDUAL',
           tipovalorcobranca::text,
           'R$ ' || to_char(valor, 'FM999999990.00')
    FROM inserir_valores_individuais
    UNION ALL
    SELECT 7, 'VALOR COMPARTILHADO',
           tipovalorcobranca::text,
           'R$ ' || to_char(valor, 'FM999999990.00')
    FROM unir_valores_compartilhados
)
SELECT entidade, id_criado, detalhes
FROM resumo
ORDER BY ordem, entidade, id_criado;
```
