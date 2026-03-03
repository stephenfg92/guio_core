-- V2: Simplificação de nomes de tabelas e colunas
--
-- Regras aplicadas:
--   - PKs de tabelas concretas → 'id'
--   - PKs de tabelas de abstração mantêm sufixo da tabela pai (ex: pessoafisica.idpessoa)
--   - FKs mantêm sufixo da tabela referenciada; FKs para tabelas renomeadas são atualizadas
--   - configuracaocobrancabase        → configuracaocobranca
--   - configuracaocobrancacontrato    → perfilcobranca
--   - relacionamento<A><B>            → r<A><B>

-- ============================================================
-- 1. DROP das views dependentes
-- ============================================================

DROP VIEW guio.viewapisantander;
DROP VIEW guio.viewpessoaeusuario;

-- ============================================================
-- 2. Rename de tabelas
-- ============================================================

ALTER TABLE guio.configuracaocobrancabase                    RENAME TO configuracaocobranca;
ALTER TABLE guio.configuracaocobrancacontrato                RENAME TO perfilcobranca;
ALTER TABLE guio.relacionamentoboletovalorcobranca           RENAME TO rboletovalorcobranca;
ALTER TABLE guio.relacionamentovalorcobrancaobjetoimovel     RENAME TO rvalorcobrancaobjetoimovel;
ALTER TABLE guio.relacionamentovalorconfiguracaocobrancacontrato RENAME TO rvalorperfilcobranca;
ALTER TABLE guio.relacionamentovalorpessoa                   RENAME TO rvalorpessoa;

-- ============================================================
-- 3. Rename de PKs → 'id'
-- ============================================================

ALTER TABLE guio.boletobancario          RENAME COLUMN idboletobancario          TO id;
ALTER TABLE guio.cidade                  RENAME COLUMN idcidade                   TO id;
ALTER TABLE guio.configuracaocobranca    RENAME COLUMN idconfiguracaocobrancabase TO id;
ALTER TABLE guio.configuracaojuros       RENAME COLUMN idconfiguracaojuros        TO id;
ALTER TABLE guio.configuracaomulta       RENAME COLUMN idconfiguracaomulta        TO id;
ALTER TABLE guio.configuracaoprotesto    RENAME COLUMN idconfiguracaoprotesto      TO id;
ALTER TABLE guio.email                   RENAME COLUMN idemail                    TO id;
ALTER TABLE guio.endereco                RENAME COLUMN idendereco                 TO id;
ALTER TABLE guio.objetoimovel            RENAME COLUMN idobjetoimovel             TO id;
ALTER TABLE guio.perfilcobranca          RENAME COLUMN idconfiguracaocobrancacontrato TO id;
ALTER TABLE guio.pessoa                  RENAME COLUMN idpessoa                   TO id;
ALTER TABLE guio.rboletovalorcobranca    RENAME COLUMN idrelacionamento           TO id;
ALTER TABLE guio.rvalorcobrancaobjetoimovel RENAME COLUMN idrelacionamento        TO id;
ALTER TABLE guio.rvalorperfilcobranca    RENAME COLUMN idrelacionamento           TO id;
ALTER TABLE guio.rvalorpessoa            RENAME COLUMN idrelacionamento           TO id;
ALTER TABLE guio.telefone                RENAME COLUMN idtelefone                 TO id;
ALTER TABLE guio.usuario                 RENAME COLUMN idusuario                  TO id;
ALTER TABLE guio.valorcobranca           RENAME COLUMN idvalorcobranca            TO id;

-- pessoafisica e pessoajuridica são abstrações de pessoa: idpessoa é mantido.

-- ============================================================
-- 4. Rename de FKs para tabelas renomeadas
-- ============================================================

-- perfilcobranca: FK para configuracaocobranca (antes configuracaocobrancabase)
ALTER TABLE guio.perfilcobranca       RENAME COLUMN idconfiguracaocobrancabase       TO idconfiguracaocobranca;

-- boletobancario: FK para perfilcobranca (antes configuracaocobrancacontrato)
ALTER TABLE guio.boletobancario       RENAME COLUMN idconfiguracaocobrancacontrato   TO idperfilcobranca;

-- rvalorperfilcobranca: FK para perfilcobranca (antes configuracaocobrancacontrato)
ALTER TABLE guio.rvalorperfilcobranca RENAME COLUMN idconfiguracaocobrancacontrato   TO idperfilcobranca;

-- ============================================================
-- 5. Rename de sequences
-- ============================================================

ALTER SEQUENCE guio.boletobancario_idboletobancario_seq                                    RENAME TO boletobancario_id_seq;
ALTER SEQUENCE guio.cidade_idcidade_seq                                                    RENAME TO cidade_id_seq;
ALTER SEQUENCE guio.configuracaocobrancabase_idconfiguracaocobrancabase_seq                RENAME TO configuracaocobranca_id_seq;
ALTER SEQUENCE guio.configuracaocobrancacontrato_idconfiguracaocobrancacontrato_seq        RENAME TO perfilcobranca_id_seq;
ALTER SEQUENCE guio.configuracaojuros_idconfiguracaojuros_seq                              RENAME TO configuracaojuros_id_seq;
ALTER SEQUENCE guio.configuracaomulta_idconfiguracaomulta_seq                              RENAME TO configuracaomulta_id_seq;
ALTER SEQUENCE guio.configuracaoprotesto_idconfiguracaoprotesto_seq                        RENAME TO configuracaoprotesto_id_seq;
ALTER SEQUENCE guio.email_idemail_seq                                                      RENAME TO email_id_seq;
ALTER SEQUENCE guio.endereco_idendereco_seq                                                RENAME TO endereco_id_seq;
ALTER SEQUENCE guio.objetoimovel_idobjetoimovel_seq                                        RENAME TO objetoimovel_id_seq;
ALTER SEQUENCE guio.pessoa_idpessoa_seq                                                    RENAME TO pessoa_id_seq;
ALTER SEQUENCE guio.relacionamentoboletovalorcobranca_idrelacionamento_seq                 RENAME TO rboletovalorcobranca_id_seq;
ALTER SEQUENCE guio.relacionamentovalorcobrancaobjetoimovel_idrelacionamento_seq           RENAME TO rvalorcobrancaobjetoimovel_id_seq;
ALTER SEQUENCE guio.relacionamentovalorconfiguracaocobrancacon_idrelacionamento_seq        RENAME TO rvalorperfilcobranca_id_seq;
ALTER SEQUENCE guio.relacionamentovalorpessoa_idrelacionamento_seq                         RENAME TO rvalorpessoa_id_seq;
ALTER SEQUENCE guio.telefone_idtelefone_seq                                                RENAME TO telefone_id_seq;
ALTER SEQUENCE guio.usuario_idusuario_seq                                                  RENAME TO usuario_id_seq;
ALTER SEQUENCE guio.valorcobranca_idvalorcobranca_seq                                      RENAME TO valorcobranca_id_seq;

-- ============================================================
-- 6. Recriação das views
-- ============================================================

CREATE VIEW guio.viewapisantander AS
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
    JOIN guio.endereco                e       ON ccc.idendereco              = e.id
    JOIN guio.cidade                  c       ON e.idcidade                  = c.id;

ALTER VIEW guio.viewapisantander OWNER TO usuario_teste;


CREATE VIEW guio.viewpessoaeusuario AS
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
        NULL::character varying AS nomefantasia,
        u.uuid             AS idusuario,
        u.codigonumerico,
        u.ultimoacesso,
        u.ativo            AS usuario_ativo
    FROM guio.pessoa p
    LEFT JOIN guio.pessoafisica pf ON p.id = pf.idpessoa
    LEFT JOIN guio.usuario      u  ON p.id = u.idpessoa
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
        pj.nomefantasia,
        u.uuid             AS idusuario,
        u.codigonumerico,
        u.ultimoacesso,
        u.ativo            AS usuario_ativo
    FROM guio.pessoa p
    LEFT JOIN guio.pessoajuridica pj ON p.id = pj.idpessoa
    LEFT JOIN guio.usuario        u  ON p.id = u.idpessoa
    WHERE pj.idpessoa IS NOT NULL;

ALTER VIEW guio.viewpessoaeusuario OWNER TO usuario_teste;
