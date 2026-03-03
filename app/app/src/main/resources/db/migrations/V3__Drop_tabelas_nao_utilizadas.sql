SET search_path = guio;

BEGIN;

-- 1. Drop das views dependentes
DROP VIEW viewapisantander;
DROP VIEW viewpessoaeusuario;

-- 2. Drop de tabelas não utilizadas
DROP TABLE rvalorcobrancaobjetoimovel;
DROP TABLE objetoimovel;
DROP TABLE usuario;

-- 3. Renomear endereco → imovel
ALTER TABLE endereco RENAME TO imovel;

-- 4. Recriar viewpessoa sem os campos de usuario
CREATE VIEW viewpessoa AS
    SELECT
        p.id               AS idpessoa_numerico,
        p.uuid             AS idpessoa,
        p.ativo,
        pf.nome,
        pf.sobrenome,
        pf.cpf             AS documento,
        pf.datanascimento,
        pf.tipogenero,
        'PF'::guio.tipopessoa AS tipopessoa,
        NULL::character varying AS razaosocial,
        NULL::character varying AS nomefantasia
    FROM guio.pessoa p
    LEFT JOIN guio.pessoafisica pf ON p.id = pf.idpessoa
    WHERE pf.idpessoa IS NOT NULL

    UNION ALL

    SELECT
        p.id               AS idpessoa_numerico,
        p.uuid             AS idpessoa,
        p.ativo,
        NULL::character varying AS nome,
        NULL::character varying AS sobrenome,
        pj.cnpj            AS documento,
        NULL::date         AS datanascimento,
        NULL::guio.tipogenero AS tipogenero,
        'PJ'::guio.tipopessoa AS tipopessoa,
        pj.razaosocial,
        pj.nomefantasia
    FROM guio.pessoa p
    LEFT JOIN guio.pessoajuridica pj ON p.id = pj.idpessoa
    WHERE pj.idpessoa IS NOT NULL;

ALTER VIEW viewpessoa OWNER TO usuario_teste;

-- 5. Recriar viewapisantander com referência corrigida para imovel
CREATE VIEW viewapisantander AS
    SELECT
        7801530 AS "covenantCode",
        bb.codigonsu AS "nsuCode",
        bb.datansu AS "nsuDate",
        bb.dataemissao AS "issueDate",
        bb.datavencimento AS "dueDate",
        to_char(bb.valor, 'FM999999999D00') AS "nominalValue",
        CASE
            WHEN cm.percentualmulta IS NOT NULL THEN to_char(cm.percentualmulta, 'FM999999999D00')
            ELSE '0.00'
        END AS "finePercentage",
        cm.quantidadediasaposvencimento AS "fineQuantityDays",
        CASE
            WHEN cj.percentualjurosmensais IS NOT NULL THEN to_char(cj.percentualjurosmensais, 'FM999999999D00')
            ELSE '0.00'
        END AS "interestPercentage",
        cp.tipoprotesto AS "protestType",
        cp.quantidadediasaposvencimento AS "protestQuantityDays",
        bb.codigoboletosantandernumerico AS "bankNumber",
        bb.codigoboletosantander AS "clientNumber",
        jsonb_build_object(
            'name',           CASE WHEN pag_pf.idpessoa IS NOT NULL
                                   THEN (pag_pf.nome || ' ' || pag_pf.sobrenome)::character varying
                                   ELSE pag_pj.razaosocial END,
            'documentType',   CASE WHEN pag_pf.idpessoa IS NOT NULL THEN 'CPF' ELSE 'CNPJ' END,
            'documentNumber', CASE WHEN pag_pf.idpessoa IS NOT NULL THEN pag_pf.cpf ELSE pag_pj.cnpj END,
            'address',        e.logradouro || COALESCE(' ' || e.numero, '') || COALESCE(' ' || e.complemento, ''),
            'neighborhood',   e.bairro,
            'city',           c.nome,
            'state',          c.uf,
            'zipCode',        CASE
                                  WHEN length(regexp_replace(e.cep::text, '[^0-9]', '', 'g')) = 8
                                  THEN (substring(regexp_replace(e.cep::text, '[^0-9]', '', 'g'), 1, 5)
                                       || '-'
                                       || substring(regexp_replace(e.cep::text, '[^0-9]', '', 'g'), 6, 3))::bpchar
                                  ELSE e.cep
                              END
        ) AS payer,
        jsonb_build_object(
            'name',           CASE WHEN ben_pf.idpessoa IS NOT NULL
                                   THEN left(ben_pf.nome || ' ' || ben_pf.sobrenome, 40)
                                   ELSE left(ben_pj.razaosocial::text, 40) END,
            'documentType',   CASE WHEN ben_pf.idpessoa IS NOT NULL THEN 'CPF' ELSE 'CNPJ' END,
            'documentNumber', CASE WHEN ben_pf.idpessoa IS NOT NULL THEN ben_pf.cpf ELSE ben_pj.cnpj END
        ) AS beneficiary,
        'DUPLICATA_MERCANTIL' AS "documentKind",
        'REGISTRO' AS "paymentType",
        COALESCE((
            SELECT jsonb_agg((vc.tipovalorcobranca || ': ' || to_char(rbvc.valoritem, 'FM999999999D00') || ' reais.')::text)
            FROM guio.rboletovalorcobranca rbvc
            JOIN guio.valorcobranca vc ON rbvc.idvalorcobranca = vc.id
            WHERE rbvc.idboletobancario = bb.id
        ), '[]'::jsonb) AS messages,
        bb.uuid AS uuidboleto,
        bb.mesanoreferencia AS datareferencia,
        bb.tipoestadoboleto,
        bb.linhadigitavel AS "digitableLine",
        bb.emailenviado,
        bb.dataenvio,
        COALESCE((
            SELECT jsonb_agg(em.email)
            FROM guio.email em
            WHERE em.idpessoa = pag.id
        ), '[]'::jsonb) AS "payerEmails"
    FROM guio.boletobancario bb
    JOIN guio.perfilcobranca          ccc     ON bb.idperfilcobranca        = ccc.id
    JOIN guio.configuracaocobranca    ccb     ON ccc.idconfiguracaocobranca = ccb.id
    JOIN guio.configuracaoprotesto    cp      ON ccb.idconfiguracaoprotesto  = cp.id
    JOIN guio.configuracaomulta       cm      ON ccb.idconfiguracaomulta     = cm.id
    JOIN guio.configuracaojuros       cj      ON ccb.idconfiguracaojuros     = cj.id
    JOIN guio.pessoa                  pag     ON ccc.idpessoapagadora        = pag.id
    LEFT JOIN guio.pessoafisica       pag_pf  ON pag.id                      = pag_pf.idpessoa
    LEFT JOIN guio.pessoajuridica     pag_pj  ON pag.id                      = pag_pj.idpessoa
    JOIN guio.pessoa                  ben     ON ccc.idpessoabeneficiada     = ben.id
    LEFT JOIN guio.pessoafisica       ben_pf  ON ben.id                      = ben_pf.idpessoa
    LEFT JOIN guio.pessoajuridica     ben_pj  ON ben.id                      = ben_pj.idpessoa
    JOIN guio.imovel                  e       ON ccc.idendereco              = e.id
    JOIN guio.cidade                  c       ON e.idcidade                  = c.id;

ALTER VIEW viewapisantander OWNER TO usuario_teste;

COMMIT;
