# Queries Comuns

## Valores por pessoa

```sql
SELECT
        pessoafisica.nome, pessoafisica.sobrenome, pessoafisica.cpf, valorcobranca.tipovalorcobranca, valorcobranca.valor
FROM
        pessoafisica
JOIN
        perfilcobranca ON perfilcobranca.idpessoapagadora = pessoafisica.idpessoa
JOIN
        rvalorperfilcobranca ON rvalorperfilcobranca.idperfilcobranca = perfilcobranca.id
JOIN
        valorcobranca ON valorcobranca.id = rvalorperfilcobranca.idvalorcobranca
WHERE
	pessoafisica.cpf = '22448550824';
```

---

## Valores por UUID pessoa

```sql
SELECT
        pessoafisica.nome, pessoafisica.sobrenome, pessoafisica.cpf, valorcobranca.*
FROM
        pessoa
JOIN
        perfilcobranca ON perfilcobranca.idpessoapagadora = pessoa.id
JOIN
        rvalorperfilcobranca ON rvalorperfilcobranca.idperfilcobranca = perfilcobranca.id
JOIN
        valorcobranca ON valorcobranca.id = rvalorperfilcobranca.idvalorcobranca
JOIN
	pessoafisica ON pessoafisica.idpessoa = pessoa.id
WHERE
	pessoa.uuid = 'b8736690-c580-469a-9b51-8f5fb2f0e641'
AND
	valorcobranca.ativo = true;
```

---

## Valores associados a determinado boleto

```sql
SELECT valorcobranca.* FROM boletobancario LEFT JOIN rboletovalorcobranca ON rboletovalorcobranca.idBoletoBancario = boletobancario.id LEFT JOIN valorcobranca ON valorcobranca.id = rboletovalorcobranca.idvalorcobranca WHERE boletobancario.id = 2;
```

---

## Pessoa associada a determinado boleto

```sql
SELECT
	pessoafisica.idpessoa, pessoa.uuid, pessoafisica.nome, pessoafisica.cpf, boletobancario.id, boletobancario.idperfilcobranca, boletobancario.datavencimento, boletobancario.mesanoreferencia, boletobancario.valor
	FROM
boletobancario

LEFT JOIN
	perfilcobranca ON perfilcobranca.id = boletobancario.idperfilcobranca
LEFT JOIN
	pessoafisica ON pessoafisica.idpessoa = perfilcobranca.idpessoapagadora
LEFT JOIN
	pessoa ON pessoa.id = pessoafisica.idpessoa
WHERE
	boletobancario.id = 15;
```

---

## Boleto + pessoa, infos básicas

```sql
SELECT boletobancario.id, boletobancario.valor, boletobancario.datavencimento, boletobancario.dataemissao, pessoafisica.idpessoa, pessoafisica.cpf,pessoafisica.nome, pessoafisica.sobrenome FROM boletobancario JOIN perfilcobranca ON perfilcobranca.id = boletobancario.idperfilcobranca JOIN pessoa ON perfilcobranca.idpessoapagadora = pessoa.id JOIN pessoafisica ON pessoa.id = pessoafisica.idpessoa WHERE boletobancario.mesanoreferencia = '2025-11-01';
```

---

## Boletos a vencer com composição de valores

```sql
SELECT
    bb.id,
    bb.valor AS valor_total_boleto,
    bb.datavencimento,
    bb.mesanoreferencia,
    pf.idpessoa,
    pf.cpf,
    pf.nome,
    pf.sobrenome,
    -- Array JSON com os valores que compõem o boleto
    JSON_AGG(
        JSON_BUILD_OBJECT(
        	vc.tipovalorcobranca::TEXT, rbvc.valoritem
        ) ORDER BY vc.tipovalorcobranca
    ) AS valores_componentes
FROM
    boletobancario bb
    JOIN perfilcobranca ccc
        ON ccc.id = bb.idperfilcobranca
    JOIN pessoa p
        ON ccc.idpessoapagadora = p.id
    JOIN pessoafisica pf
        ON p.id = pf.idpessoa
    LEFT JOIN rboletovalorcobranca rbvc
        ON rbvc.idBoletoBancario = bb.id
    LEFT JOIN valorcobranca vc
        ON vc.id = rbvc.idvalorcobranca
WHERE
    bb.tipoestadoboleto = 'A_VENCER'
GROUP BY
    bb.id,
    bb.valor,
    bb.datavencimento,
    bb.mesanoreferencia,
    pf.idpessoa,
    pf.cpf,
    pf.nome,
    pf.sobrenome
ORDER BY
    bb.id;
```

---

## Perfis de cobrança por pessoa

```sql
SELECT
	pessoafisica.idpessoa, pessoa.uuid, pessoafisica.cpf,pessoafisica.nome, pessoafisica.sobrenome,
	configuracaocobranca.tipocalculodatavencimento, configuracaocobranca.tiposvalorobrigatorios
FROM
	pessoafisica
LEFT JOIN
	perfilcobranca ON perfilcobranca.idpessoapagadora = pessoafisica.idpessoa
LEFT JOIN
	configuracaocobranca ON configuracaocobranca.id = perfilcobranca.idconfiguracaocobranca
LEFT JOIN
	pessoa ON pessoafisica.idpessoa = pessoa.id;
ORDER BY
	pessoafisica.idpessoa,
	configuracaocobranca.tiposvalorobrigatorios,
	configuracaocobranca.tipocalculodatavencimento;
```

---

## Perfis de cobrança associados a determinada pessoa

```sql
SELECT
	pessoafisica.idpessoa, pessoa.uuid, pessoafisica.cpf,pessoafisica.nome, pessoafisica.sobrenome,
	perfilcobranca.id,
	configuracaocobranca.tipocalculodatavencimento, configuracaocobranca.tiposvalorobrigatorios
FROM
	pessoafisica
LEFT JOIN
	perfilcobranca ON perfilcobranca.idpessoapagadora = pessoafisica.idpessoa
LEFT JOIN
	configuracaocobranca ON configuracaocobranca.id = perfilcobranca.idconfiguracaocobranca
LEFT JOIN
	pessoa ON pessoafisica.idpessoa = pessoa.id
WHERE
	pessoa.uuid = '0fd7e46d-4ba8-479b-a381-3f719bbfc504'
ORDER BY
	pessoafisica.idpessoa,
	configuracaocobranca.tiposvalorobrigatorios,
	configuracaocobranca.tipocalculodatavencimento;
```

---

## Pagadores e alugueis

```sql
SELECT
    pessoa.uuid AS uuidpessoa,
    perfilcobranca.uuid AS uuidperfil,
    CONCAT(pessoafisica.nome, ' ' , pessoafisica.sobrenome) AS nome,
    pessoafisica.cpf,
    CONCAT(imovel.logradouro, ' ', imovel.numero, ' ', imovel.complemento) AS endereco,
    valorcobranca.valor,
    DATE_PART('day', perfilcobranca.datainicio) AS diacobranca
FROM
    pessoa
JOIN
    perfilcobranca ON perfilcobranca.idpessoapagadora = pessoa.id
JOIN
    rvalorperfilcobranca ON rvalorperfilcobranca.idperfilcobranca = perfilcobranca.id
JOIN
    valorcobranca ON valorcobranca.id = rvalorperfilcobranca.idvalorcobranca
JOIN
    pessoafisica ON pessoafisica.idpessoa = pessoa.id
JOIN
    imovel ON perfilcobranca.idendereco = imovel.id
WHERE
    tipovalorcobranca = 'ALUGUEL'
    AND perfilcobranca.ativo = true
    AND valorcobranca.datainiciocobranca <= CURRENT_DATE
    AND (valorcobranca.datafimcobranca IS NULL OR valorcobranca.datafimcobranca >= CURRENT_DATE)
ORDER BY
    imovel;
```

---

## Para gerar CSV necessário para os parsers

```bash
sudo docker exec -it guio_postgres psql -U usuario_teste -d Guio -c "SET search_path = Guio; COPY (
SELECT
    pessoafisica.CPF,
    imovel.complemento AS APARTAMENTO,
    REPLACE(perfilcobranca.parsercondominio, 'apartamento ', '') AS PREDIO,
    CONCAT(pessoafisica.nome, ' ', pessoafisica.sobrenome) AS NOME,
    '0.0' AS ALUGUEL
FROM
    pessoa
JOIN
    perfilcobranca ON perfilcobranca.idpessoapagadora = pessoa.id
JOIN
    rvalorperfilcobranca ON rvalorperfilcobranca.idperfilcobranca = perfilcobranca.id
JOIN
    valorcobranca ON valorcobranca.id = rvalorperfilcobranca.idvalorcobranca
JOIN
    pessoafisica ON pessoafisica.idpessoa = pessoa.id
JOIN
    endereco ON perfilcobranca.idendereco = imovel.id
WHERE
    tipovalorcobranca = 'TAXA_CONDOMINIAL'
    AND perfilcobranca.ativo = true
    AND valorcobranca.datainiciocobranca <= CURRENT_DATE
    AND (valorcobranca.datafimcobranca IS NULL OR valorcobranca.datafimcobranca >= CURRENT_DATE)
    AND parsercondominio IS NOT NULL
ORDER BY
    endereco
) TO STDOUT WITH CSV HEADER DELIMITER ';';" > input.csv
```

---

## Nome, aluguel e emails — útil para gerar reajustes

```sql
SELECT
	perfilcobranca.id,
        pessoafisica.nome,
        pessoafisica.sobrenome,
        valorcobranca.valor,
        valorcobranca.datainiciocobranca,
        valorcobranca.datafimcobranca,
        ARRAY_AGG(email.email) as emails
FROM
        pessoa
JOIN
        perfilcobranca ON perfilcobranca.idpessoapagadora = pessoa.id
JOIN
        rvalorperfilcobranca ON rvalorperfilcobranca.idperfilcobranca = perfilcobranca.id
JOIN
        valorcobranca ON valorcobranca.id = rvalorperfilcobranca.idvalorcobranca
JOIN
        pessoafisica ON pessoafisica.idpessoa = pessoa.id
JOIN
        endereco ON perfilcobranca.idendereco = imovel.id
JOIN
        email ON email.idpessoa = pessoa.id
WHERE
        tipovalorcobranca = 'ALUGUEL'
        AND perfilcobranca.uuid IN (
        	'19dd67c5-3d9a-4ec2-8701-c58ae4e006eb',
        	'278cd6f2-94ae-40d3-8fb1-3292d21c80c4',
        	'049e1fe1-722e-4086-bf8a-6c1ff1f3bddd',
        	'59bb1248-d421-477e-8312-0c4c8bf732c4',
        	'2a45f7d2-de9f-48a0-8e6f-28feb91a6be4',
        	'c56a14a7-aef4-46f7-bb9c-d2e524e7c366'
        )
GROUP BY
	perfilcobranca.id,
        pessoafisica.nome,
        pessoafisica.sobrenome,
        valorcobranca.valor,
        valorcobranca.datainiciocobranca,
        valorcobranca.datafimcobranca;
```

---

## Busca simples de boletos a vencer por apartamento

```sql
SELECT
    b.id,
    v.payer ->> 'name' AS nome,
    v.payer ->> 'documentNumber' AS cpf,
    v.payer ->> 'address' AS endereco,
    v."dueDate" AS vencimento,
    v."nominalValue" AS valor
FROM viewapisantander v
INNER JOIN boletobancario b ON b.uuid = v.uuidboleto
WHERE v.tipoestadoboleto = 'AGUARDANDO_EMISSAO'
  AND (
    v.payer ->> 'address' LIKE '%Apartamento 602%'
    OR v.payer ->> 'address' LIKE '%Apartamento 704%'
    OR v.payer ->> 'address' LIKE '%Apartamento 192%'
  );
```

---

## Valores faltantes por contrato

```sql
WITH parametros AS (
    SELECT '2025-12-15'::date as data_referencia
),
tipos_esperados AS (
    SELECT unnest(ARRAY['ALUGUEL', 'TAXA_CONDOMINIAL', 'IPTU', 'CONSUMO_AGUA', 'CONSUMO_GAS', 'TARIFA_BANCARIA']::tipovalorcobranca[]) as tipo
),
tipos_inseridos AS (
    SELECT DISTINCT vc.tipovalorcobranca as tipo
    FROM rvalorperfilcobranca rvcc
    JOIN valorcobranca vc ON rvcc.idvalorcobranca = vc.id
    CROSS JOIN parametros p
    WHERE rvcc.idperfilcobranca = 40
      AND vc.ativo = true
      -- Verifica se a data está entre datainiciocobranca e datafimcompetencia
      AND p.data_referencia >= vc.datainiciocobranca
      AND (p.data_referencia <= vc.datafimcompetencia OR vc.datafimcompetencia IS NULL)
)
SELECT
    te.tipo,
    CASE WHEN ti.tipo IS NOT NULL THEN '✓ Presente' ELSE '✗ FALTANDO' END as status
FROM tipos_esperados te
LEFT JOIN tipos_inseridos ti ON te.tipo = ti.tipo
ORDER BY te.tipo;
```

---

## Todos valores faltantes

```sql
WITH parametros AS (
    SELECT '2026-02-01'::date as data_referencia
),
tipos_esperados AS (
    SELECT unnest(ARRAY['ALUGUEL', 'TAXA_CONDOMINIAL', 'IPTU', 'CONSUMO_AGUA', 'CONSUMO_GAS', 'TARIFA_BANCARIA']::tipovalorcobranca[]) as tipo
),
configuracoes_ativas AS (
    SELECT id
    FROM perfilcobranca
    WHERE ativo = true
),
tipos_inseridos AS (
    SELECT
        rvcc.idperfilcobranca,
        vc.tipovalorcobranca as tipo
    FROM rvalorperfilcobranca rvcc
    JOIN valorcobranca vc ON rvcc.idvalorcobranca = vc.id
    CROSS JOIN parametros p
    JOIN configuracoes_ativas ca ON rvcc.idperfilcobranca = ca.id
    WHERE vc.ativo = true
      AND p.data_referencia >= vc.datainiciocobranca
      AND (p.data_referencia <= vc.datafimcompetencia OR vc.datafimcompetencia IS NULL)
      AND tipovalorcobranca = 'ALUGUEL'
),
resultado_por_config AS (
    SELECT
        ca.id,
        te.tipo,
        CASE WHEN ti.tipo IS NOT NULL THEN '✓' ELSE '✗' END as status
    FROM configuracoes_ativas ca
    CROSS JOIN tipos_esperados te
    LEFT JOIN tipos_inseridos ti ON ca.id = ti.idperfilcobranca
                                 AND te.tipo = ti.tipo
)
SELECT
    id,
    string_agg(tipo || ': ' || status, ' | ' ORDER BY tipo) as tipos_status
FROM resultado_por_config
GROUP BY id
ORDER BY id;
```

---

## Deletar todos os boletos

```sql
BEGIN;

DELETE FROM rboletovalorcobranca;

DELETE FROM BoletoBancario;

COMMIT;
```

---

## Mudar código numérico de um boleto

```sql
DROP TRIGGER IF EXISTS tr_gerar_codigo_boleto_santander ON BoletoBancario;

UPDATE boletobancario SET codigoboletosantandernumerico = '0000000004703' WHERE id = 2;

-- Reabilita o trigger (escolha uma das funções acima)
CREATE TRIGGER tr_gerar_codigo_boleto_santander
    BEFORE INSERT OR UPDATE ON BoletoBancario
    FOR EACH ROW
    EXECUTE FUNCTION trigger_gerar_codigo_boleto_santander();
```

---

## Inserir novo valor usando CPF

```sql
WITH novo_valor AS (
    INSERT INTO valorcobranca (tipovalorcobranca, valor, datainiciocobranca, datafimcobranca)
    VALUES ('TIPO_AQUI', 100.00, '2026-01-01', '2026-01-31')
    RETURNING id
)
INSERT INTO rvalorperfilcobranca (idperfilcobranca, idvalorcobranca)
SELECT
    perfilcobranca.id,
    novo_valor.id
FROM perfilcobranca, novo_valor
JOIN pessoafisica ON pessoafisica.idpessoa = perfilcobranca.idpessoapagadora
WHERE pessoafisica.cpf = '36672707808';
```

---

## Criar (se necessário) e associar valor

```sql
DO $$
DECLARE
    v_tipo_valor_cobranca tipovalorcobranca := 'IPTU'::tipovalorcobranca;
    v_data_inicio_cobranca DATE := '2026-02-01';
    v_data_fim_cobranca DATE := '2026-11-30';
    v_valor NUMERIC := valor;
    v_idvalor_cobranca INTEGER;
    v_config_id INTEGER;
BEGIN
    -- Verificar se já existe um valor de cobrança com as mesmas condições
    SELECT id INTO v_idvalor_cobranca
    FROM valorcobranca
    WHERE tipovalorcobranca = v_tipo_valor_cobranca
      AND datainiciocobranca = v_data_inicio_cobranca
      AND datafimcobranca = v_data_fim_cobranca
      AND valor = v_valor;

    -- Se não existir, criar um novo
    IF v_idvalor_cobranca IS NULL THEN
        INSERT INTO valorcobranca (
            tipovalorcobranca,
            datainiciocobranca,
            datafimcobranca,
            valor
        ) VALUES (
            v_tipo_valor_cobranca,
            v_data_inicio_cobranca,
            v_data_fim_cobranca,
            v_valor
        )
        RETURNING id INTO v_idvalor_cobranca;

        RAISE NOTICE 'Novo valor de cobrança criado: %', v_idvalor_cobranca;
    ELSE
        RAISE NOTICE 'Valor de cobrança existente encontrado: %', v_idvalor_cobranca;
    END IF;

    -- Associar a múltiplas configurações
    FOREACH v_config_id IN ARRAY ARRAY[18, 19, 20]
    LOOP
        -- Evitar duplicatas na tabela de relacionamento
        INSERT INTO rvalorperfilcobranca (
            idperfilcobranca,
            idvalorcobranca
        ) VALUES (
            v_config_id,
            v_idvalor_cobranca
        )
        ON CONFLICT DO NOTHING; -- Requer constraint única ou primary key

    END LOOP;

    RAISE NOTICE 'Valor de cobrança % associado a múltiplas configurações', v_idvalor_cobranca;
END $$;
```

---

## Relatório de boletos

```bash
sudo docker exec -it guio_postgres psql -U usuario_teste -d Guio -c "SET search_path = Guio; COPY (
SELECT
    TO_CHAR(bb.datavencimento, 'DD/MM/YYYY') AS vencimento,
    bb.codigoboletosantander AS codigo_boleto,
    -- Pagador
    CASE
        WHEN pag_pf.idpessoa IS NOT NULL THEN pag_pf.nome || ' ' || pag_pf.sobrenome
        ELSE pag_pj.razaosocial
    END AS nome_pagador,
    CASE
        WHEN pag_pf.idpessoa IS NOT NULL THEN 'CPF'
        ELSE 'CNPJ'
    END AS tipo_documento_pagador,
    CASE
        WHEN pag_pf.idpessoa IS NOT NULL THEN '''' || pag_pf.cpf
        ELSE '''' || pag_pj.cnpj
    END AS documento_pagador,
    -- Beneficiário
    CASE
        WHEN ben_pf.idpessoa IS NOT NULL THEN ben_pf.nome || ' ' || ben_pf.sobrenome
        ELSE ben_pj.razaosocial
    END AS nome_beneficiario,
    CASE
        WHEN ben_pf.idpessoa IS NOT NULL THEN 'CPF'
        ELSE 'CNPJ'
    END AS tipo_documento_beneficiario,
    CASE
        WHEN ben_pf.idpessoa IS NOT NULL THEN '''' || ben_pf.cpf
        ELSE '''' || ben_pj.cnpj
    END AS documento_beneficiario,
    -- Endereço completo do imóvel
    e.logradouro ||
    COALESCE(', ' || e.numero::text, '') ||
    COALESCE(' ' || e.complemento, '') ||
    ' - ' || e.bairro ||
    ', ' || c.nome || ' - ' || c.uf ||
    ', CEP: ' || e.cep AS endereco_imovel,
    -- Proprietário
    CASE
        WHEN prop_pf.idpessoa IS NOT NULL THEN prop_pf.nome || ' ' || prop_pf.sobrenome
        ELSE prop_pj.razaosocial
    END AS nome_proprietario,
    CASE
        WHEN prop_pf.idpessoa IS NOT NULL THEN 'CPF'
        ELSE 'CNPJ'
    END AS tipo_documento_proprietario,
    CASE
        WHEN prop_pf.idpessoa IS NOT NULL THEN '''' || prop_pf.cpf
        ELSE '''' || prop_pj.cnpj
    END AS documento_proprietario,
    -- Valores
    COALESCE((
        SELECT rbvc.valoritem
        FROM rboletovalorcobranca rbvc
        JOIN valorcobranca vc ON rbvc.idvalorcobranca = vc.id
        WHERE rbvc.idboletobancario = bb.id
        AND vc.tipovalorcobranca = 'ALUGUEL'
    ), 0) AS valor_aluguel,
    COALESCE((
        SELECT SUM(rbvc.valoritem)
        FROM rboletovalorcobranca rbvc
        JOIN valorcobranca vc ON rbvc.idvalorcobranca = vc.id
        WHERE rbvc.idboletobancario = bb.id
        AND vc.tipovalorcobranca != 'ALUGUEL'
    ), 0) AS valor_outros
FROM
    boletobancario bb
    JOIN perfilcobranca ccc ON bb.idperfilcobranca = ccc.id
    -- Pagador
    JOIN pessoa pag ON ccc.idpessoapagadora = pag.id
    LEFT JOIN pessoafisica pag_pf ON pag.id = pag_pf.idpessoa
    LEFT JOIN pessoajuridica pag_pj ON pag.id = pag_pj.idpessoa
    -- Beneficiário
    JOIN pessoa ben ON ccc.idpessoabeneficiada = ben.id
    LEFT JOIN pessoafisica ben_pf ON ben.id = ben_pf.idpessoa
    LEFT JOIN pessoajuridica ben_pj ON ben.id = ben_pj.idpessoa
    -- Endereço e Cidade
    JOIN endereco e ON ccc.idendereco = e.id
    JOIN cidade c ON e.idcidade = c.id
    -- Proprietário (pessoa do endereço)
    JOIN pessoa prop ON e.idpessoa = prop.id
    LEFT JOIN pessoafisica prop_pf ON prop.id = prop_pf.idpessoa
    LEFT JOIN pessoajuridica prop_pj ON prop.id = prop_pj.idpessoa
WHERE
    bb.tipoestadoboleto = 'A_VENCER'
    AND EXTRACT(MONTH FROM bb.datavencimento) = 10
ORDER BY
    bb.datavencimento, bb.codigoboletosantander
) TO STDOUT WITH CSV HEADER;" > boletos_outubro_completo.csv
```
