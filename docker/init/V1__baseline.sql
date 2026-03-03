CREATE DATABASE Guio
    WITH
    ENCODING = 'UTF8'
    ICU_LOCALE = 'pt-BR'
    LOCALE_PROVIDER = 'icu'
    TEMPLATE = template0;

\c Guio

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: guio; Type: SCHEMA; Schema: -; Owner: usuario_teste
--

CREATE SCHEMA guio;


ALTER SCHEMA guio OWNER TO usuario_teste;

--
-- Name: uuid-ossp; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS "uuid-ossp" WITH SCHEMA guio;


--
-- Name: EXTENSION "uuid-ossp"; Type: COMMENT; Schema: -; Owner: 
--

COMMENT ON EXTENSION "uuid-ossp" IS 'generate universally unique identifiers (UUIDs)';


--
-- Name: tipocalculodatavencimento; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipocalculodatavencimento AS ENUM (
    'DATA_INICIO_MAIS_PERIODO',
    'ULTIMO_DIA_DO_MES'
);


ALTER TYPE guio.tipocalculodatavencimento OWNER TO usuario_teste;

--
-- Name: tipocontrato; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipocontrato AS ENUM (
    'LOCACAO_RESIDENCIAL',
    'LOCACAO_TEMPORADA',
    'LOCACAO_COMERCIAL'
);


ALTER TYPE guio.tipocontrato OWNER TO usuario_teste;

--
-- Name: tipoestadoboleto; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipoestadoboleto AS ENUM (
    'AGUARDANDO_EMISSAO',
    'FALHA_EMISSAO',
    'A_VENCER',
    'VENCIDO',
    'LIQUIDADO',
    'BAIXADO',
    'PROTESTADO',
    'PROTESTO_RESOLVIDO'
);


ALTER TYPE guio.tipoestadoboleto OWNER TO usuario_teste;

--
-- Name: tipogenero; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipogenero AS ENUM (
    'FEMININO',
    'MASCULINO'
);


ALTER TYPE guio.tipogenero OWNER TO usuario_teste;

--
-- Name: tipoperiodo; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipoperiodo AS ENUM (
    'DIAS',
    'MESES',
    'ANOS',
    'EVENTUAL'
);


ALTER TYPE guio.tipoperiodo OWNER TO usuario_teste;

--
-- Name: tipopessoa; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipopessoa AS ENUM (
    'PF',
    'PJ'
);


ALTER TYPE guio.tipopessoa OWNER TO usuario_teste;

--
-- Name: tipoprotesto; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipoprotesto AS ENUM (
    'DIAS_CORRIDOS',
    'DIAS_UTEIS'
);


ALTER TYPE guio.tipoprotesto OWNER TO usuario_teste;

--
-- Name: tipotelefone; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipotelefone AS ENUM (
    'FIXO',
    'MOVEL'
);


ALTER TYPE guio.tipotelefone OWNER TO usuario_teste;

--
-- Name: tipovalorcobranca; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipovalorcobranca AS ENUM (
    'ALUGUEL',
    'TAXA_CONDOMINIAL',
    'IPTU',
    'ALUGUEL_CHURRASQUEIRA',
    'ALUGUEL_SALAO_FESTAS',
    'LAVANDERIA_CONDOMINIAL',
    'AQUISICAO_CONTROLE_GARAGEM',
    'AQUISICAO_CARTAO_LIBERACAO_CARRINHO',
    'VAGA_GARAGEM',
    'MULTA_CONDOMINIAL',
    'CONSUMO_AGUA',
    'CONSUMO_GAS',
    'TARIFA_BANCARIA',
    'DESCONTO',
    'DIAS_PROPORCIONAIS'
);


ALTER TYPE guio.tipovalorcobranca OWNER TO usuario_teste;

--
-- Name: tipovinculocontratual; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.tipovinculocontratual AS ENUM (
    'LOCADOR',
    'LOCATARIO',
    'FIADOR'
);


ALTER TYPE guio.tipovinculocontratual OWNER TO usuario_teste;

--
-- Name: uf; Type: TYPE; Schema: guio; Owner: usuario_teste
--

CREATE TYPE guio.uf AS ENUM (
    'AC',
    'AL',
    'AM',
    'AP',
    'BA',
    'CE',
    'DF',
    'ES',
    'GO',
    'MA',
    'MG',
    'MS',
    'MT',
    'PA',
    'PB',
    'PE',
    'PI',
    'PR',
    'RJ',
    'RN',
    'RO',
    'RR',
    'RS',
    'SC',
    'SE',
    'SP',
    'TO'
);


ALTER TYPE guio.uf OWNER TO usuario_teste;

--
-- Name: formatar_documento(); Type: FUNCTION; Schema: guio; Owner: usuario_teste
--

CREATE FUNCTION guio.formatar_documento() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    -- Se a coluna for CPF
    IF TG_ARGV[0] = 'cpf' THEN
        NEW.cpf := REGEXP_REPLACE(NEW.cpf, '[^0-9]', '', 'g');
    -- Se a coluna for CNPJ    
    ELSIF TG_ARGV[0] = 'cnpj' THEN
        NEW.cnpj := REGEXP_REPLACE(NEW.cnpj, '[^0-9]', '', 'g');
    END IF;
    
    RETURN NEW;
END;
$$;


ALTER FUNCTION guio.formatar_documento() OWNER TO usuario_teste;

--
-- Name: obter_proximo_codigo_boleto_santander(); Type: FUNCTION; Schema: guio; Owner: usuario_teste
--

CREATE FUNCTION guio.obter_proximo_codigo_boleto_santander() RETURNS bigint
    LANGUAGE plpgsql
    AS $$
DECLARE
    novo_codigo BIGINT;
BEGIN
    -- Tenta atualizar registro existente
    UPDATE guio.controleBoletoNumericoSantander 
    SET ultimoCodigoBoletoNumerico = ultimoCodigoBoletoNumerico + 1
    WHERE id = 1
    RETURNING ultimoCodigoBoletoNumerico INTO novo_codigo;
    
    -- Se não existe registro, cria o primeiro
    IF novo_codigo IS NULL THEN
        INSERT INTO guio.controleBoletoNumericoSantander (id, ultimoCodigoBoletoNumerico)
        VALUES (1, 1)
        ON CONFLICT (id) 
        DO UPDATE SET ultimoCodigoBoletoNumerico = controleBoletoNumericoSantander.ultimoCodigoBoletoNumerico + 1
        RETURNING ultimoCodigoBoletoNumerico INTO novo_codigo;
    END IF;
    
    -- Verifica se não ultrapassou o limite de 13 dígitos
    IF novo_codigo > 9999999999999 THEN
        RAISE EXCEPTION 'Limite de 13 dígitos ultrapassado para código boleto Santander. Último código: %', novo_codigo;
    END IF;
    
    RETURN novo_codigo;
END;
$$;


ALTER FUNCTION guio.obter_proximo_codigo_boleto_santander() OWNER TO usuario_teste;

--
-- Name: obter_proximo_nsu(); Type: FUNCTION; Schema: guio; Owner: usuario_teste
--

CREATE FUNCTION guio.obter_proximo_nsu() RETURNS bigint
    LANGUAGE plpgsql
    AS $$
DECLARE
    novo_nsu BIGINT;
BEGIN
    -- Tenta atualizar registro existente
    UPDATE guio.controlensu 
    SET 
        ultimoNSU = CASE 
            WHEN dataUltimoNSU = CURRENT_DATE THEN ultimoNSU + 1
            ELSE 1  -- Reinicia se mudou o dia
        END,
        dataUltimoNSU = CURRENT_DATE
    WHERE id = 1
    RETURNING ultimoNSU INTO novo_nsu;
    
    -- Se não existe registro, cria o primeiro
    IF novo_nsu IS NULL THEN
        INSERT INTO guio.controlensu (id, dataUltimoNSU, ultimoNSU)
        VALUES (1, CURRENT_DATE, 1)
        ON CONFLICT (id) 
        DO UPDATE SET
            ultimoNSU = CASE 
                WHEN controlensu.dataUltimoNSU = CURRENT_DATE THEN controlensu.ultimoNSU + 1
                ELSE 1
            END,
            dataUltimoNSU = CURRENT_DATE
        RETURNING ultimoNSU INTO novo_nsu;
    END IF;
    
    RETURN novo_nsu;
END;
$$;


ALTER FUNCTION guio.obter_proximo_nsu() OWNER TO usuario_teste;

--
-- Name: trigger_gerar_codigo_boleto_santander(); Type: FUNCTION; Schema: guio; Owner: usuario_teste
--

CREATE FUNCTION guio.trigger_gerar_codigo_boleto_santander() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    -- Para INSERT: sempre gera um novo código se não foi fornecido
    IF (TG_OP = 'INSERT') THEN
        IF NEW.codigoboletosantandernumerico IS NULL OR NEW.codigoboletosantandernumerico = '' THEN
            -- Gera o próximo código e formata com zeros à esquerda para 13 dígitos
            NEW.codigoboletosantandernumerico := LPAD(guio.obter_proximo_codigo_boleto_santander()::TEXT, 13, '0');
        END IF;
    END IF;
    
    -- Para UPDATE: não permite alterar o código uma vez definido
    IF (TG_OP = 'UPDATE') THEN
        -- IMPEDE alteração do codigoboletosantandernumerico
        NEW.codigoboletosantandernumerico := OLD.codigoboletosantandernumerico;
    END IF;
    
    RETURN NEW;
END;
$$;


ALTER FUNCTION guio.trigger_gerar_codigo_boleto_santander() OWNER TO usuario_teste;

--
-- Name: trigger_gerar_nsu_boleto(); Type: FUNCTION; Schema: guio; Owner: usuario_teste
--

CREATE FUNCTION guio.trigger_gerar_nsu_boleto() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    -- Para INSERT: sempre força dataNSU como data atual e gera NSU
    IF (TG_OP = 'INSERT') THEN
        NEW.dataNSU := CURRENT_DATE;
        
        IF NEW.codigoNSU IS NULL THEN
            NEW.codigoNSU := guio.obter_proximo_nsu();
        END IF;
    END IF;
    
    -- Para UPDATE: não permite alterar dataNSU
    IF (TG_OP = 'UPDATE') THEN
        -- IMPEDE alteração da dataNSU
        NEW.dataNSU := OLD.dataNSU;
    END IF;
    
    RETURN NEW;
END;
$$;


ALTER FUNCTION guio.trigger_gerar_nsu_boleto() OWNER TO usuario_teste;

--
-- Name: validar_cnpj(text); Type: FUNCTION; Schema: guio; Owner: usuario_teste
--

CREATE FUNCTION guio.validar_cnpj(cnpj text) RETURNS boolean
    LANGUAGE plpgsql IMMUTABLE
    AS $_$
DECLARE
    digitos INTEGER[];
    soma INTEGER;
    resto INTEGER;
    primeiro_digito INTEGER;
    segundo_digito INTEGER;
    multiplicadores1 INTEGER[] := ARRAY[5,4,3,2,9,8,7,6,5,4,3,2];
    multiplicadores2 INTEGER[] := ARRAY[6,5,4,3,2,9,8,7,6,5,4,3,2];
    i INTEGER;
BEGIN
    -- Remove caracteres não numéricos
    cnpj := REGEXP_REPLACE(cnpj, '[^0-9]', '', 'g');
    
    IF LENGTH(cnpj) != 14 THEN
        RETURN FALSE;
    END IF;

    -- Verifica se todos os dígitos são iguais
    IF cnpj ~ '^(\d)\1{13}$' THEN
        RETURN FALSE;
    END IF;

    -- Converte string para array de inteiros
    digitos := ARRAY(
        SELECT CAST(SUBSTRING(cnpj FROM s.n FOR 1) AS INTEGER)
        FROM generate_series(1, LENGTH(cnpj)) AS s(n)
    );

    -- Calcula primeiro dígito verificador
    soma := 0;
    FOR i IN 1..12 LOOP
        soma := soma + (digitos[i] * multiplicadores1[i]);
    END LOOP;
    
    resto := soma % 11;
    IF resto < 2 THEN
        primeiro_digito := 0;
    ELSE
        primeiro_digito := 11 - resto;
    END IF;

    -- Valida primeiro dígito
    IF primeiro_digito != digitos[13] THEN
        RETURN FALSE;
    END IF;

    -- Calcula segundo dígito verificador
    soma := 0;
    FOR i IN 1..13 LOOP
        soma := soma + (digitos[i] * multiplicadores2[i]);
    END LOOP;

    resto := soma % 11;
    IF resto < 2 THEN
        segundo_digito := 0;
    ELSE
        segundo_digito := 11 - resto;
    END IF;

    -- Valida segundo dígito
    RETURN segundo_digito = digitos[14];
END;
$_$;


ALTER FUNCTION guio.validar_cnpj(cnpj text) OWNER TO usuario_teste;

--
-- Name: validar_cpf(text); Type: FUNCTION; Schema: guio; Owner: usuario_teste
--

CREATE FUNCTION guio.validar_cpf(cpf text) RETURNS boolean
    LANGUAGE plpgsql IMMUTABLE
    AS $_$
DECLARE
    digitos INTEGER[];
    soma INTEGER;
    resto INTEGER;
    primeiro_digito INTEGER;
    segundo_digito INTEGER;
    i INTEGER;
BEGIN
    -- Remove caracteres não numéricos e valida o tamanho
    cpf := REGEXP_REPLACE(cpf, '[^0-9]', '', 'g');
    
    IF LENGTH(cpf) != 11 THEN
        RETURN FALSE;
    END IF;

    -- Verifica se todos os dígitos são iguais (CPF inválido)
    IF cpf ~ '^(\d)\1{10}$' THEN
        RETURN FALSE;
    END IF;

    -- Converte string para array de inteiros
    digitos := ARRAY(
        SELECT CAST(SUBSTRING(cpf FROM pos FOR 1) AS INTEGER)
        FROM generate_series(1, LENGTH(cpf)) AS pos
    );

    -- Calcula primeiro dígito verificador
    soma := 0;
    FOR i IN 1..9 LOOP
        soma := soma + (digitos[i] * (11 - i));
    END LOOP;
    
    resto := soma % 11;
    IF resto < 2 THEN
        primeiro_digito := 0;
    ELSE
        primeiro_digito := 11 - resto;
    END IF;

    -- Valida primeiro dígito
    IF primeiro_digito != digitos[10] THEN
        RETURN FALSE;
    END IF;

    -- Calcula segundo dígito verificador
    soma := 0;
    FOR i IN 1..10 LOOP
        soma := soma + (digitos[i] * (12 - i));
    END LOOP;

    resto := soma % 11;
    IF resto < 2 THEN
        segundo_digito := 0;
    ELSE
        segundo_digito := 11 - resto;
    END IF;

    -- Valida segundo dígito
    RETURN segundo_digito = digitos[11];
END;
$_$;


ALTER FUNCTION guio.validar_cpf(cpf text) OWNER TO usuario_teste;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: boletobancario; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.boletobancario (
    idboletobancario integer NOT NULL,
    idconfiguracaocobrancacontrato integer NOT NULL,
    codigoboletosantander character(15) NOT NULL,
    codigoboletosantandernumerico character varying(13) NOT NULL,
    codigonsu bigint NOT NULL,
    datansu date DEFAULT CURRENT_DATE NOT NULL,
    dataemissao date,
    datavencimento date NOT NULL,
    mesanoreferencia date NOT NULL,
    valor numeric(19,4) NOT NULL,
    tipoestadoboleto guio.tipoestadoboleto NOT NULL,
    tipoperiodo guio.tipoperiodo NOT NULL,
    tamanhoperiodo integer NOT NULL,
    codigobarras character(44),
    linhadigitavel character(47),
    emailenviado boolean DEFAULT false NOT NULL,
    dataenvio date,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    CONSTRAINT chk_boleto_emissao CHECK (((tipoestadoboleto = 'AGUARDANDO_EMISSAO'::guio.tipoestadoboleto) OR (tipoestadoboleto = 'FALHA_EMISSAO'::guio.tipoestadoboleto) OR ((tipoestadoboleto <> ALL (ARRAY['AGUARDANDO_EMISSAO'::guio.tipoestadoboleto, 'FALHA_EMISSAO'::guio.tipoestadoboleto])) AND (dataemissao IS NOT NULL)))),
    CONSTRAINT chk_codigobarras_formato CHECK (((codigobarras IS NULL) OR ((length(codigobarras) = 44) AND (codigobarras ~ '^[0-9]+$'::text)))),
    CONSTRAINT chk_codigoboletosantandernumerico_formato CHECK (((length((codigoboletosantandernumerico)::text) = 13) AND ((codigoboletosantandernumerico)::text ~ '^[0-9]+$'::text))),
    CONSTRAINT chk_codigonsu_formato CHECK (((codigonsu > 0) AND ((codigonsu)::numeric <= '99999999999999999999'::numeric))),
    CONSTRAINT chk_envio_boleto CHECK (((emailenviado IS FALSE) OR (tipoestadoboleto <> 'AGUARDANDO_EMISSAO'::guio.tipoestadoboleto))),
    CONSTRAINT chk_linhadigitavel_formato CHECK (((linhadigitavel IS NULL) OR ((length(linhadigitavel) = 47) AND (linhadigitavel ~ '^[0-9]+$'::text))))
);


ALTER TABLE guio.boletobancario OWNER TO usuario_teste;

--
-- Name: COLUMN boletobancario.codigobarras; Type: COMMENT; Schema: guio; Owner: usuario_teste
--

COMMENT ON COLUMN guio.boletobancario.codigobarras IS 'Código de barras completo com 44 dígitos numéricos';


--
-- Name: COLUMN boletobancario.linhadigitavel; Type: COMMENT; Schema: guio; Owner: usuario_teste
--

COMMENT ON COLUMN guio.boletobancario.linhadigitavel IS 'Linha digitável completa com 47 dígitos numéricos';


--
-- Name: boletobancario_idboletobancario_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.boletobancario_idboletobancario_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.boletobancario_idboletobancario_seq OWNER TO usuario_teste;

--
-- Name: boletobancario_idboletobancario_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.boletobancario_idboletobancario_seq OWNED BY guio.boletobancario.idboletobancario;


--
-- Name: cidade; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.cidade (
    idcidade integer NOT NULL,
    nome character varying(50) NOT NULL,
    uf guio.uf NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.cidade OWNER TO usuario_teste;

--
-- Name: cidade_idcidade_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.cidade_idcidade_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.cidade_idcidade_seq OWNER TO usuario_teste;

--
-- Name: cidade_idcidade_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.cidade_idcidade_seq OWNED BY guio.cidade.idcidade;


--
-- Name: configuracaocobrancabase; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.configuracaocobrancabase (
    idconfiguracaocobrancabase integer NOT NULL,
    tipoperiodo guio.tipoperiodo NOT NULL,
    tamanhoperiodo integer DEFAULT 0 NOT NULL,
    tipocalculodatavencimento guio.tipocalculodatavencimento DEFAULT 'DATA_INICIO_MAIS_PERIODO'::guio.tipocalculodatavencimento NOT NULL,
    idconfiguracaoprotesto integer NOT NULL,
    idconfiguracaomulta integer NOT NULL,
    idconfiguracaojuros integer NOT NULL,
    tiposvalorobrigatorios guio.tipovalorcobranca[],
    ativo boolean DEFAULT true NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.configuracaocobrancabase OWNER TO usuario_teste;

--
-- Name: configuracaocobrancabase_idconfiguracaocobrancabase_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.configuracaocobrancabase_idconfiguracaocobrancabase_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.configuracaocobrancabase_idconfiguracaocobrancabase_seq OWNER TO usuario_teste;

--
-- Name: configuracaocobrancabase_idconfiguracaocobrancabase_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.configuracaocobrancabase_idconfiguracaocobrancabase_seq OWNED BY guio.configuracaocobrancabase.idconfiguracaocobrancabase;


--
-- Name: configuracaocobrancacontrato; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.configuracaocobrancacontrato (
    idconfiguracaocobrancacontrato integer NOT NULL,
    idconfiguracaocobrancabase integer NOT NULL,
    idpessoapagadora integer NOT NULL,
    idpessoabeneficiada integer NOT NULL,
    idendereco integer NOT NULL,
    datainicio date NOT NULL,
    datafim date,
    ativo boolean DEFAULT true NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    parsercondominio character varying(255) DEFAULT NULL::character varying,
    CONSTRAINT configuracaocobrancacontrato_check CHECK (((datafim IS NULL) OR (datafim > datainicio))),
    CONSTRAINT configuracaocobrancacontrato_check1 CHECK ((idpessoapagadora <> idpessoabeneficiada))
);


ALTER TABLE guio.configuracaocobrancacontrato OWNER TO usuario_teste;

--
-- Name: configuracaocobrancacontrato_idconfiguracaocobrancacontrato_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.configuracaocobrancacontrato_idconfiguracaocobrancacontrato_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.configuracaocobrancacontrato_idconfiguracaocobrancacontrato_seq OWNER TO usuario_teste;

--
-- Name: configuracaocobrancacontrato_idconfiguracaocobrancacontrato_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.configuracaocobrancacontrato_idconfiguracaocobrancacontrato_seq OWNED BY guio.configuracaocobrancacontrato.idconfiguracaocobrancacontrato;


--
-- Name: configuracaojuros; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.configuracaojuros (
    idconfiguracaojuros integer NOT NULL,
    percentualjurosmensais numeric(5,2) NOT NULL,
    ativo boolean DEFAULT true NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    CONSTRAINT configuracaojuros_percentualjurosmensais_check CHECK ((percentualjurosmensais >= (0)::numeric))
);


ALTER TABLE guio.configuracaojuros OWNER TO usuario_teste;

--
-- Name: configuracaojuros_idconfiguracaojuros_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.configuracaojuros_idconfiguracaojuros_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.configuracaojuros_idconfiguracaojuros_seq OWNER TO usuario_teste;

--
-- Name: configuracaojuros_idconfiguracaojuros_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.configuracaojuros_idconfiguracaojuros_seq OWNED BY guio.configuracaojuros.idconfiguracaojuros;


--
-- Name: configuracaomulta; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.configuracaomulta (
    idconfiguracaomulta integer NOT NULL,
    percentualmulta numeric(5,2) NOT NULL,
    quantidadediasaposvencimento integer NOT NULL,
    ativo boolean DEFAULT true NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    CONSTRAINT configuracaomulta_percentualmulta_check CHECK ((percentualmulta >= (0)::numeric)),
    CONSTRAINT configuracaomulta_quantidadediasaposvencimento_check CHECK ((quantidadediasaposvencimento > 0))
);


ALTER TABLE guio.configuracaomulta OWNER TO usuario_teste;

--
-- Name: configuracaomulta_idconfiguracaomulta_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.configuracaomulta_idconfiguracaomulta_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.configuracaomulta_idconfiguracaomulta_seq OWNER TO usuario_teste;

--
-- Name: configuracaomulta_idconfiguracaomulta_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.configuracaomulta_idconfiguracaomulta_seq OWNED BY guio.configuracaomulta.idconfiguracaomulta;


--
-- Name: configuracaoprotesto; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.configuracaoprotesto (
    idconfiguracaoprotesto integer NOT NULL,
    tipoprotesto guio.tipoprotesto NOT NULL,
    quantidadediasaposvencimento integer NOT NULL,
    ativo boolean DEFAULT true NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    CONSTRAINT configuracaoprotesto_quantidadediasaposvencimento_check CHECK ((quantidadediasaposvencimento > 0))
);


ALTER TABLE guio.configuracaoprotesto OWNER TO usuario_teste;

--
-- Name: configuracaoprotesto_idconfiguracaoprotesto_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.configuracaoprotesto_idconfiguracaoprotesto_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.configuracaoprotesto_idconfiguracaoprotesto_seq OWNER TO usuario_teste;

--
-- Name: configuracaoprotesto_idconfiguracaoprotesto_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.configuracaoprotesto_idconfiguracaoprotesto_seq OWNED BY guio.configuracaoprotesto.idconfiguracaoprotesto;


--
-- Name: controleboletonumericosantander; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.controleboletonumericosantander (
    id integer NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    ultimocodigoboletonumerico bigint DEFAULT 0 NOT NULL,
    CONSTRAINT chk_apenas_um_registro_boleto CHECK ((id = 1)),
    CONSTRAINT chk_limite_13_digitos CHECK ((ultimocodigoboletonumerico <= '9999999999999'::bigint))
);


ALTER TABLE guio.controleboletonumericosantander OWNER TO usuario_teste;

--
-- Name: controleboletonumericosantander_id_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.controleboletonumericosantander_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.controleboletonumericosantander_id_seq OWNER TO usuario_teste;

--
-- Name: controleboletonumericosantander_id_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.controleboletonumericosantander_id_seq OWNED BY guio.controleboletonumericosantander.id;


--
-- Name: controlensu; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.controlensu (
    id integer NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    dataultimonsu date NOT NULL,
    ultimonsu bigint DEFAULT 0 NOT NULL,
    CONSTRAINT chk_apenas_um_registro CHECK ((id = 1))
);


ALTER TABLE guio.controlensu OWNER TO usuario_teste;

--
-- Name: controlensu_id_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.controlensu_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.controlensu_id_seq OWNER TO usuario_teste;

--
-- Name: controlensu_id_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.controlensu_id_seq OWNED BY guio.controlensu.id;


--
-- Name: email; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.email (
    idemail integer NOT NULL,
    idpessoa integer NOT NULL,
    email character varying(255) NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    CONSTRAINT chk_email_format CHECK (((email)::text ~ '^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$'::text)),
    CONSTRAINT chk_email_min_length CHECK ((length((email)::text) >= 8)),
    CONSTRAINT chk_email_not_empty CHECK (((email)::text <> ''::text))
);


ALTER TABLE guio.email OWNER TO usuario_teste;

--
-- Name: email_idemail_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.email_idemail_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.email_idemail_seq OWNER TO usuario_teste;

--
-- Name: email_idemail_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.email_idemail_seq OWNED BY guio.email.idemail;


--
-- Name: endereco; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.endereco (
    idendereco integer NOT NULL,
    logradouro character varying(255) NOT NULL,
    numero integer,
    complemento character varying(255),
    bairro character varying(50) NOT NULL,
    idcidade integer NOT NULL,
    cep character(8) NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    idpessoa integer NOT NULL,
    CONSTRAINT endereco_cep_check CHECK ((cep ~ '^[0-9]{8}$'::text))
);


ALTER TABLE guio.endereco OWNER TO usuario_teste;

--
-- Name: COLUMN endereco.idpessoa; Type: COMMENT; Schema: guio; Owner: usuario_teste
--

COMMENT ON COLUMN guio.endereco.idpessoa IS 'Identificador do proprietário, ou stakeholder, do imóvel';


--
-- Name: endereco_idendereco_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.endereco_idendereco_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.endereco_idendereco_seq OWNER TO usuario_teste;

--
-- Name: endereco_idendereco_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.endereco_idendereco_seq OWNED BY guio.endereco.idendereco;


--
-- Name: objetoimovel; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.objetoimovel (
    idobjetoimovel integer NOT NULL,
    idendereco integer NOT NULL,
    areautil numeric(10,2),
    areatotal numeric(10,2),
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    CONSTRAINT objetoimovel_areautil_check CHECK ((areautil > (0)::numeric)),
    CONSTRAINT objetoimovel_check CHECK ((areatotal >= areautil))
);


ALTER TABLE guio.objetoimovel OWNER TO usuario_teste;

--
-- Name: objetoimovel_idobjetoimovel_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.objetoimovel_idobjetoimovel_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.objetoimovel_idobjetoimovel_seq OWNER TO usuario_teste;

--
-- Name: objetoimovel_idobjetoimovel_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.objetoimovel_idobjetoimovel_seq OWNED BY guio.objetoimovel.idobjetoimovel;


--
-- Name: pessoa; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.pessoa (
    idpessoa integer NOT NULL,
    ativo boolean DEFAULT true NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.pessoa OWNER TO usuario_teste;

--
-- Name: pessoa_idpessoa_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.pessoa_idpessoa_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.pessoa_idpessoa_seq OWNER TO usuario_teste;

--
-- Name: pessoa_idpessoa_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.pessoa_idpessoa_seq OWNED BY guio.pessoa.idpessoa;


--
-- Name: pessoafisica; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.pessoafisica (
    idpessoa integer NOT NULL,
    nome character varying(255) NOT NULL,
    sobrenome character varying(255) NOT NULL,
    cpf character varying(11) NOT NULL,
    datanascimento date NOT NULL,
    tipogenero guio.tipogenero NOT NULL,
    CONSTRAINT pessoafisica_cpf_check CHECK (((cpf)::text ~ '^[0-9]{11}$'::text)),
    CONSTRAINT pessoafisica_cpf_check1 CHECK (guio.validar_cpf((cpf)::text)),
    CONSTRAINT pessoafisica_datanascimento_check CHECK ((datanascimento <= CURRENT_DATE)),
    CONSTRAINT pessoafisica_nome_check CHECK ((length((nome)::text) >= 2)),
    CONSTRAINT pessoafisica_sobrenome_check CHECK ((length((sobrenome)::text) >= 2))
);


ALTER TABLE guio.pessoafisica OWNER TO usuario_teste;

--
-- Name: pessoajuridica; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.pessoajuridica (
    idpessoa integer NOT NULL,
    razaosocial character varying(255) NOT NULL,
    nomefantasia character varying(255),
    cnpj character varying(14) NOT NULL,
    CONSTRAINT pessoajuridica_cnpj_check CHECK (((cnpj)::text ~ '^[0-9]{14}$'::text)),
    CONSTRAINT pessoajuridica_cnpj_check1 CHECK (guio.validar_cnpj((cnpj)::text)),
    CONSTRAINT pessoajuridica_razaosocial_check CHECK ((length((razaosocial)::text) >= 2))
);


ALTER TABLE guio.pessoajuridica OWNER TO usuario_teste;

--
-- Name: relacionamentoboletovalorcobranca; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.relacionamentoboletovalorcobranca (
    idrelacionamento integer NOT NULL,
    idboletobancario integer NOT NULL,
    idvalorcobranca integer NOT NULL,
    mesanoreferenciaitem date NOT NULL,
    valoritem numeric(19,4) NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.relacionamentoboletovalorcobranca OWNER TO usuario_teste;

--
-- Name: relacionamentoboletovalorcobranca_idrelacionamento_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.relacionamentoboletovalorcobranca_idrelacionamento_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.relacionamentoboletovalorcobranca_idrelacionamento_seq OWNER TO usuario_teste;

--
-- Name: relacionamentoboletovalorcobranca_idrelacionamento_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.relacionamentoboletovalorcobranca_idrelacionamento_seq OWNED BY guio.relacionamentoboletovalorcobranca.idrelacionamento;


--
-- Name: relacionamentovalorcobrancaobjetoimovel; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.relacionamentovalorcobrancaobjetoimovel (
    idrelacionamento integer NOT NULL,
    idvalorcobranca integer NOT NULL,
    idobjetoimovel integer NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.relacionamentovalorcobrancaobjetoimovel OWNER TO usuario_teste;

--
-- Name: relacionamentovalorcobrancaobjetoimovel_idrelacionamento_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.relacionamentovalorcobrancaobjetoimovel_idrelacionamento_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.relacionamentovalorcobrancaobjetoimovel_idrelacionamento_seq OWNER TO usuario_teste;

--
-- Name: relacionamentovalorcobrancaobjetoimovel_idrelacionamento_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.relacionamentovalorcobrancaobjetoimovel_idrelacionamento_seq OWNED BY guio.relacionamentovalorcobrancaobjetoimovel.idrelacionamento;


--
-- Name: relacionamentovalorconfiguracaocobrancacontrato; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.relacionamentovalorconfiguracaocobrancacontrato (
    idrelacionamento integer NOT NULL,
    idconfiguracaocobrancacontrato integer NOT NULL,
    idvalorcobranca integer NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.relacionamentovalorconfiguracaocobrancacontrato OWNER TO usuario_teste;

--
-- Name: relacionamentovalorconfiguracaocobrancacon_idrelacionamento_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.relacionamentovalorconfiguracaocobrancacon_idrelacionamento_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.relacionamentovalorconfiguracaocobrancacon_idrelacionamento_seq OWNER TO usuario_teste;

--
-- Name: relacionamentovalorconfiguracaocobrancacon_idrelacionamento_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.relacionamentovalorconfiguracaocobrancacon_idrelacionamento_seq OWNED BY guio.relacionamentovalorconfiguracaocobrancacontrato.idrelacionamento;


--
-- Name: relacionamentovalorpessoa; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.relacionamentovalorpessoa (
    idrelacionamento integer NOT NULL,
    idvalorcobranca integer NOT NULL,
    idpessoa integer NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.relacionamentovalorpessoa OWNER TO usuario_teste;

--
-- Name: relacionamentovalorpessoa_idrelacionamento_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.relacionamentovalorpessoa_idrelacionamento_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.relacionamentovalorpessoa_idrelacionamento_seq OWNER TO usuario_teste;

--
-- Name: relacionamentovalorpessoa_idrelacionamento_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.relacionamentovalorpessoa_idrelacionamento_seq OWNED BY guio.relacionamentovalorpessoa.idrelacionamento;


--
-- Name: telefone; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.telefone (
    idtelefone integer NOT NULL,
    idpessoa integer NOT NULL,
    codigopais character varying(3) DEFAULT '55'::character varying,
    codigoarea character varying(3),
    numero character varying(20) NOT NULL,
    tipotelefone guio.tipotelefone NOT NULL,
    ativo boolean DEFAULT true NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.telefone OWNER TO usuario_teste;

--
-- Name: telefone_idtelefone_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.telefone_idtelefone_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.telefone_idtelefone_seq OWNER TO usuario_teste;

--
-- Name: telefone_idtelefone_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.telefone_idtelefone_seq OWNED BY guio.telefone.idtelefone;


--
-- Name: usuario; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.usuario (
    idusuario integer NOT NULL,
    idpessoa integer NOT NULL,
    codigonumerico character varying(8),
    ultimoacesso date,
    ativo boolean DEFAULT false,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL
);


ALTER TABLE guio.usuario OWNER TO usuario_teste;

--
-- Name: usuario_idusuario_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.usuario_idusuario_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.usuario_idusuario_seq OWNER TO usuario_teste;

--
-- Name: usuario_idusuario_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.usuario_idusuario_seq OWNED BY guio.usuario.idusuario;


--
-- Name: valorcobranca; Type: TABLE; Schema: guio; Owner: usuario_teste
--

CREATE TABLE guio.valorcobranca (
    idvalorcobranca integer NOT NULL,
    tipovalorcobranca guio.tipovalorcobranca NOT NULL,
    datainiciocobranca date NOT NULL,
    datafimcobranca date,
    datainiciocompetencia date,
    datafimcompetencia date,
    valor numeric(19,4) NOT NULL,
    ativo boolean DEFAULT true NOT NULL,
    uuid uuid DEFAULT guio.uuid_generate_v4() NOT NULL,
    CONSTRAINT check_competencia CHECK ((datainiciocompetencia <= datafimcompetencia)),
    CONSTRAINT check_valor_negativo_desconto CHECK (((tipovalorcobranca <> 'DESCONTO'::guio.tipovalorcobranca) OR (valor < (0)::numeric))),
    CONSTRAINT check_valor_positivo_nao_desconto CHECK (((tipovalorcobranca = 'DESCONTO'::guio.tipovalorcobranca) OR (valor >= (0)::numeric)))
);


ALTER TABLE guio.valorcobranca OWNER TO usuario_teste;

--
-- Name: valorcobranca_idvalorcobranca_seq; Type: SEQUENCE; Schema: guio; Owner: usuario_teste
--

CREATE SEQUENCE guio.valorcobranca_idvalorcobranca_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE guio.valorcobranca_idvalorcobranca_seq OWNER TO usuario_teste;

--
-- Name: valorcobranca_idvalorcobranca_seq; Type: SEQUENCE OWNED BY; Schema: guio; Owner: usuario_teste
--

ALTER SEQUENCE guio.valorcobranca_idvalorcobranca_seq OWNED BY guio.valorcobranca.idvalorcobranca;


--
-- Name: viewapisantander; Type: VIEW; Schema: guio; Owner: usuario_teste
--

CREATE VIEW guio.viewapisantander AS
 SELECT 7801530 AS "covenantCode",
    bb.codigonsu AS "nsuCode",
    bb.datansu AS "nsuDate",
    bb.dataemissao AS "issueDate",
    bb.datavencimento AS "dueDate",
    to_char(bb.valor, 'FM999999999D00'::text) AS "nominalValue",
        CASE
            WHEN (cm.percentualmulta IS NOT NULL) THEN to_char(cm.percentualmulta, 'FM999999999D00'::text)
            ELSE '0.00'::text
        END AS "finePercentage",
    cm.quantidadediasaposvencimento AS "fineQuantityDays",
        CASE
            WHEN (cj.percentualjurosmensais IS NOT NULL) THEN to_char(cj.percentualjurosmensais, 'FM999999999D00'::text)
            ELSE '0.00'::text
        END AS "interestPercentage",
    cp.tipoprotesto AS "protestType",
    cp.quantidadediasaposvencimento AS "protestQuantityDays",
    bb.codigoboletosantandernumerico AS "bankNumber",
    bb.codigoboletosantander AS "clientNumber",
    jsonb_build_object('name',
        CASE
            WHEN (pag_pf.idpessoa IS NOT NULL) THEN ((((pag_pf.nome)::text || ' '::text) || (pag_pf.sobrenome)::text))::character varying
            ELSE pag_pj.razaosocial
        END, 'documentType',
        CASE
            WHEN (pag_pf.idpessoa IS NOT NULL) THEN 'CPF'::text
            ELSE 'CNPJ'::text
        END, 'documentNumber',
        CASE
            WHEN (pag_pf.idpessoa IS NOT NULL) THEN pag_pf.cpf
            ELSE pag_pj.cnpj
        END, 'address', (((e.logradouro)::text || COALESCE((' '::text || e.numero), ''::text)) || COALESCE((' '::text || (e.complemento)::text), ''::text)), 'neighborhood', e.bairro, 'city', c.nome, 'state', c.uf, 'zipCode',
        CASE
            WHEN (length(regexp_replace((e.cep)::text, '[^0-9]'::text, ''::text, 'g'::text)) = 8) THEN ((("substring"(regexp_replace((e.cep)::text, '[^0-9]'::text, ''::text, 'g'::text), 1, 5) || '-'::text) || "substring"(regexp_replace((e.cep)::text, '[^0-9]'::text, ''::text, 'g'::text), 6, 3)))::bpchar
            ELSE e.cep
        END) AS payer,
    jsonb_build_object('name',
        CASE
            WHEN (ben_pf.idpessoa IS NOT NULL) THEN "left"((((ben_pf.nome)::text || ' '::text) || (ben_pf.sobrenome)::text), 40)
            ELSE "left"((ben_pj.razaosocial)::text, 40)
        END, 'documentType',
        CASE
            WHEN (ben_pf.idpessoa IS NOT NULL) THEN 'CPF'::text
            ELSE 'CNPJ'::text
        END, 'documentNumber',
        CASE
            WHEN (ben_pf.idpessoa IS NOT NULL) THEN ben_pf.cpf
            ELSE ben_pj.cnpj
        END) AS beneficiary,
    'DUPLICATA_MERCANTIL'::text AS "documentKind",
    'REGISTRO'::text AS "paymentType",
    COALESCE(( SELECT jsonb_agg((((vc.tipovalorcobranca || ': '::text) || to_char(rbvc.valoritem, 'FM999999999D00'::text)) || ' reais.'::text)) AS jsonb_agg
           FROM (guio.relacionamentoboletovalorcobranca rbvc
             JOIN guio.valorcobranca vc ON ((rbvc.idvalorcobranca = vc.idvalorcobranca)))
          WHERE (rbvc.idboletobancario = bb.idboletobancario)), '[]'::jsonb) AS messages,
    bb.uuid AS uuidboleto,
    bb.mesanoreferencia AS datareferencia,
    bb.tipoestadoboleto,
    bb.linhadigitavel AS "digitableLine",
    bb.emailenviado,
    bb.dataenvio,
    COALESCE(( SELECT jsonb_agg(em.email) AS jsonb_agg
           FROM guio.email em
          WHERE (em.idpessoa = pag.idpessoa)), '[]'::jsonb) AS "payerEmails"
   FROM (((((((((((((guio.boletobancario bb
     JOIN guio.configuracaocobrancacontrato ccc ON ((bb.idconfiguracaocobrancacontrato = ccc.idconfiguracaocobrancacontrato)))
     JOIN guio.configuracaocobrancabase ccb ON ((ccc.idconfiguracaocobrancabase = ccb.idconfiguracaocobrancabase)))
     JOIN guio.configuracaoprotesto cp ON ((ccb.idconfiguracaoprotesto = cp.idconfiguracaoprotesto)))
     JOIN guio.configuracaomulta cm ON ((ccb.idconfiguracaomulta = cm.idconfiguracaomulta)))
     JOIN guio.configuracaojuros cj ON ((ccb.idconfiguracaojuros = cj.idconfiguracaojuros)))
     JOIN guio.pessoa pag ON ((ccc.idpessoapagadora = pag.idpessoa)))
     LEFT JOIN guio.pessoafisica pag_pf ON ((pag.idpessoa = pag_pf.idpessoa)))
     LEFT JOIN guio.pessoajuridica pag_pj ON ((pag.idpessoa = pag_pj.idpessoa)))
     JOIN guio.pessoa ben ON ((ccc.idpessoabeneficiada = ben.idpessoa)))
     LEFT JOIN guio.pessoafisica ben_pf ON ((ben.idpessoa = ben_pf.idpessoa)))
     LEFT JOIN guio.pessoajuridica ben_pj ON ((ben.idpessoa = ben_pj.idpessoa)))
     JOIN guio.endereco e ON ((ccc.idendereco = e.idendereco)))
     JOIN guio.cidade c ON ((e.idcidade = c.idcidade)));


ALTER VIEW guio.viewapisantander OWNER TO usuario_teste;

--
-- Name: viewpessoaeusuario; Type: VIEW; Schema: guio; Owner: usuario_teste
--

CREATE VIEW guio.viewpessoaeusuario AS
 SELECT p.idpessoa AS idpessoa_numerico,
    p.uuid AS idpessoa,
    p.ativo,
    pf.nome,
    pf.sobrenome,
    pf.cpf AS documento,
    pf.datanascimento,
    pf.tipogenero,
    'PF'::guio.tipopessoa AS tipopessoa,
    NULL::character varying AS razaosocial,
    NULL::character varying AS nomefantasia,
    u.uuid AS idusuario,
    u.codigonumerico,
    u.ultimoacesso,
    u.ativo AS usuario_ativo
   FROM ((guio.pessoa p
     LEFT JOIN guio.pessoafisica pf ON ((p.idpessoa = pf.idpessoa)))
     LEFT JOIN guio.usuario u ON ((p.idpessoa = u.idpessoa)))
  WHERE (pf.idpessoa IS NOT NULL)
UNION ALL
 SELECT p.idpessoa AS idpessoa_numerico,
    p.uuid AS idpessoa,
    p.ativo,
    NULL::character varying AS nome,
    NULL::character varying AS sobrenome,
    pj.cnpj AS documento,
    NULL::date AS datanascimento,
    NULL::guio.tipogenero AS tipogenero,
    'PJ'::guio.tipopessoa AS tipopessoa,
    pj.razaosocial,
    pj.nomefantasia,
    u.uuid AS idusuario,
    u.codigonumerico,
    u.ultimoacesso,
    u.ativo AS usuario_ativo
   FROM ((guio.pessoa p
     LEFT JOIN guio.pessoajuridica pj ON ((p.idpessoa = pj.idpessoa)))
     LEFT JOIN guio.usuario u ON ((p.idpessoa = u.idpessoa)))
  WHERE (pj.idpessoa IS NOT NULL);


ALTER VIEW guio.viewpessoaeusuario OWNER TO usuario_teste;

--
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: usuario_teste
--

CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


ALTER TABLE public.flyway_schema_history OWNER TO usuario_teste;

--
-- Name: boletobancario idboletobancario; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.boletobancario ALTER COLUMN idboletobancario SET DEFAULT nextval('guio.boletobancario_idboletobancario_seq'::regclass);


--
-- Name: cidade idcidade; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.cidade ALTER COLUMN idcidade SET DEFAULT nextval('guio.cidade_idcidade_seq'::regclass);


--
-- Name: configuracaocobrancabase idconfiguracaocobrancabase; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancabase ALTER COLUMN idconfiguracaocobrancabase SET DEFAULT nextval('guio.configuracaocobrancabase_idconfiguracaocobrancabase_seq'::regclass);


--
-- Name: configuracaocobrancacontrato idconfiguracaocobrancacontrato; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancacontrato ALTER COLUMN idconfiguracaocobrancacontrato SET DEFAULT nextval('guio.configuracaocobrancacontrato_idconfiguracaocobrancacontrato_seq'::regclass);


--
-- Name: configuracaojuros idconfiguracaojuros; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaojuros ALTER COLUMN idconfiguracaojuros SET DEFAULT nextval('guio.configuracaojuros_idconfiguracaojuros_seq'::regclass);


--
-- Name: configuracaomulta idconfiguracaomulta; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaomulta ALTER COLUMN idconfiguracaomulta SET DEFAULT nextval('guio.configuracaomulta_idconfiguracaomulta_seq'::regclass);


--
-- Name: configuracaoprotesto idconfiguracaoprotesto; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaoprotesto ALTER COLUMN idconfiguracaoprotesto SET DEFAULT nextval('guio.configuracaoprotesto_idconfiguracaoprotesto_seq'::regclass);


--
-- Name: controleboletonumericosantander id; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.controleboletonumericosantander ALTER COLUMN id SET DEFAULT nextval('guio.controleboletonumericosantander_id_seq'::regclass);


--
-- Name: controlensu id; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.controlensu ALTER COLUMN id SET DEFAULT nextval('guio.controlensu_id_seq'::regclass);


--
-- Name: email idemail; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.email ALTER COLUMN idemail SET DEFAULT nextval('guio.email_idemail_seq'::regclass);


--
-- Name: endereco idendereco; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.endereco ALTER COLUMN idendereco SET DEFAULT nextval('guio.endereco_idendereco_seq'::regclass);


--
-- Name: objetoimovel idobjetoimovel; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.objetoimovel ALTER COLUMN idobjetoimovel SET DEFAULT nextval('guio.objetoimovel_idobjetoimovel_seq'::regclass);


--
-- Name: pessoa idpessoa; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.pessoa ALTER COLUMN idpessoa SET DEFAULT nextval('guio.pessoa_idpessoa_seq'::regclass);


--
-- Name: relacionamentoboletovalorcobranca idrelacionamento; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentoboletovalorcobranca ALTER COLUMN idrelacionamento SET DEFAULT nextval('guio.relacionamentoboletovalorcobranca_idrelacionamento_seq'::regclass);


--
-- Name: relacionamentovalorcobrancaobjetoimovel idrelacionamento; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorcobrancaobjetoimovel ALTER COLUMN idrelacionamento SET DEFAULT nextval('guio.relacionamentovalorcobrancaobjetoimovel_idrelacionamento_seq'::regclass);


--
-- Name: relacionamentovalorconfiguracaocobrancacontrato idrelacionamento; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorconfiguracaocobrancacontrato ALTER COLUMN idrelacionamento SET DEFAULT nextval('guio.relacionamentovalorconfiguracaocobrancacon_idrelacionamento_seq'::regclass);


--
-- Name: relacionamentovalorpessoa idrelacionamento; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorpessoa ALTER COLUMN idrelacionamento SET DEFAULT nextval('guio.relacionamentovalorpessoa_idrelacionamento_seq'::regclass);


--
-- Name: telefone idtelefone; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.telefone ALTER COLUMN idtelefone SET DEFAULT nextval('guio.telefone_idtelefone_seq'::regclass);


--
-- Name: usuario idusuario; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.usuario ALTER COLUMN idusuario SET DEFAULT nextval('guio.usuario_idusuario_seq'::regclass);


--
-- Name: valorcobranca idvalorcobranca; Type: DEFAULT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.valorcobranca ALTER COLUMN idvalorcobranca SET DEFAULT nextval('guio.valorcobranca_idvalorcobranca_seq'::regclass);


--
-- Name: boletobancario boletobancario_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.boletobancario
    ADD CONSTRAINT boletobancario_pkey PRIMARY KEY (idboletobancario);


--
-- Name: cidade cidade_nome_uf_key; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.cidade
    ADD CONSTRAINT cidade_nome_uf_key UNIQUE (nome, uf);


--
-- Name: cidade cidade_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.cidade
    ADD CONSTRAINT cidade_pkey PRIMARY KEY (idcidade);


--
-- Name: configuracaocobrancabase configuracaocobrancabase_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancabase
    ADD CONSTRAINT configuracaocobrancabase_pkey PRIMARY KEY (idconfiguracaocobrancabase);


--
-- Name: configuracaocobrancacontrato configuracaocobrancacontrato_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancacontrato
    ADD CONSTRAINT configuracaocobrancacontrato_pkey PRIMARY KEY (idconfiguracaocobrancacontrato);


--
-- Name: configuracaojuros configuracaojuros_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaojuros
    ADD CONSTRAINT configuracaojuros_pkey PRIMARY KEY (idconfiguracaojuros);


--
-- Name: configuracaomulta configuracaomulta_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaomulta
    ADD CONSTRAINT configuracaomulta_pkey PRIMARY KEY (idconfiguracaomulta);


--
-- Name: configuracaoprotesto configuracaoprotesto_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaoprotesto
    ADD CONSTRAINT configuracaoprotesto_pkey PRIMARY KEY (idconfiguracaoprotesto);


--
-- Name: email email_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.email
    ADD CONSTRAINT email_pkey PRIMARY KEY (idemail);


--
-- Name: endereco endereco_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.endereco
    ADD CONSTRAINT endereco_pkey PRIMARY KEY (idendereco);


--
-- Name: objetoimovel objetoimovel_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.objetoimovel
    ADD CONSTRAINT objetoimovel_pkey PRIMARY KEY (idobjetoimovel);


--
-- Name: pessoa pessoa_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.pessoa
    ADD CONSTRAINT pessoa_pkey PRIMARY KEY (idpessoa);


--
-- Name: pessoafisica pessoafisica_cpf_key; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.pessoafisica
    ADD CONSTRAINT pessoafisica_cpf_key UNIQUE (cpf);


--
-- Name: pessoafisica pessoafisica_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.pessoafisica
    ADD CONSTRAINT pessoafisica_pkey PRIMARY KEY (idpessoa);


--
-- Name: pessoajuridica pessoajuridica_cnpj_key; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.pessoajuridica
    ADD CONSTRAINT pessoajuridica_cnpj_key UNIQUE (cnpj);


--
-- Name: pessoajuridica pessoajuridica_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.pessoajuridica
    ADD CONSTRAINT pessoajuridica_pkey PRIMARY KEY (idpessoa);


--
-- Name: relacionamentoboletovalorcobranca relacionamentoboletovalorcobr_idboletobancario_idvalorcobra_key; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentoboletovalorcobranca
    ADD CONSTRAINT relacionamentoboletovalorcobr_idboletobancario_idvalorcobra_key UNIQUE (idboletobancario, idvalorcobranca, mesanoreferenciaitem);


--
-- Name: relacionamentoboletovalorcobranca relacionamentoboletovalorcobranca_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentoboletovalorcobranca
    ADD CONSTRAINT relacionamentoboletovalorcobranca_pkey PRIMARY KEY (idrelacionamento);


--
-- Name: relacionamentovalorcobrancaobjetoimovel relacionamentovalorcobrancaobjetoimovel_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorcobrancaobjetoimovel
    ADD CONSTRAINT relacionamentovalorcobrancaobjetoimovel_pkey PRIMARY KEY (idrelacionamento);


--
-- Name: relacionamentovalorconfiguracaocobrancacontrato relacionamentovalorconfiguracaocobrancacontrato_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorconfiguracaocobrancacontrato
    ADD CONSTRAINT relacionamentovalorconfiguracaocobrancacontrato_pkey PRIMARY KEY (idrelacionamento);


--
-- Name: relacionamentovalorpessoa relacionamentovalorpessoa_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorpessoa
    ADD CONSTRAINT relacionamentovalorpessoa_pkey PRIMARY KEY (idrelacionamento);


--
-- Name: telefone telefone_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.telefone
    ADD CONSTRAINT telefone_pkey PRIMARY KEY (idtelefone);


--
-- Name: boletobancario unq_nsu_por_data; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.boletobancario
    ADD CONSTRAINT unq_nsu_por_data UNIQUE (datansu, codigonsu);


--
-- Name: controleboletonumericosantander uq_controle_boleto_unico; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.controleboletonumericosantander
    ADD CONSTRAINT uq_controle_boleto_unico PRIMARY KEY (id);


--
-- Name: controlensu uq_controle_unico; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.controlensu
    ADD CONSTRAINT uq_controle_unico PRIMARY KEY (id);


--
-- Name: usuario usuario_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.usuario
    ADD CONSTRAINT usuario_pkey PRIMARY KEY (idusuario);


--
-- Name: valorcobranca valorcobranca_pkey; Type: CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.valorcobranca
    ADD CONSTRAINT valorcobranca_pkey PRIMARY KEY (idvalorcobranca);


--
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: usuario_teste
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- Name: idx_boleto_data_nsu; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_boleto_data_nsu ON guio.boletobancario USING btree (datansu);


--
-- Name: idx_boleto_referencia; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_boleto_referencia ON guio.boletobancario USING btree (idconfiguracaocobrancacontrato, mesanoreferencia);


--
-- Name: idx_boletobancario_codigobarras; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_boletobancario_codigobarras ON guio.boletobancario USING btree (codigobarras) WHERE (codigobarras IS NOT NULL);


--
-- Name: idx_boletobancario_linhadigitavel; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_boletobancario_linhadigitavel ON guio.boletobancario USING btree (linhadigitavel) WHERE (linhadigitavel IS NOT NULL);


--
-- Name: idx_boletobancario_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_boletobancario_uuid ON guio.boletobancario USING btree (uuid);


--
-- Name: idx_cidade_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_cidade_uuid ON guio.cidade USING btree (uuid);


--
-- Name: idx_configuracaocobrancabase_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_configuracaocobrancabase_uuid ON guio.configuracaocobrancabase USING btree (uuid);


--
-- Name: idx_configuracaocobrancacontrato_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_configuracaocobrancacontrato_uuid ON guio.configuracaocobrancacontrato USING btree (uuid);


--
-- Name: idx_configuracaojuros_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_configuracaojuros_uuid ON guio.configuracaojuros USING btree (uuid);


--
-- Name: idx_configuracaomulta_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_configuracaomulta_uuid ON guio.configuracaomulta USING btree (uuid);


--
-- Name: idx_configuracaoprotesto_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_configuracaoprotesto_uuid ON guio.configuracaoprotesto USING btree (uuid);


--
-- Name: idx_email_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_email_uuid ON guio.email USING btree (uuid);


--
-- Name: idx_endereco_idpessoa; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_endereco_idpessoa ON guio.endereco USING btree (idpessoa);


--
-- Name: idx_endereco_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_endereco_uuid ON guio.endereco USING btree (uuid);


--
-- Name: idx_objetoimovel_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_objetoimovel_uuid ON guio.objetoimovel USING btree (uuid);


--
-- Name: idx_pessoa_ativa; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_pessoa_ativa ON guio.pessoa USING btree (idpessoa) WHERE (ativo = true);


--
-- Name: idx_pessoa_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_pessoa_uuid ON guio.pessoa USING btree (uuid);


--
-- Name: idx_pessoafisica_cpf; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_pessoafisica_cpf ON guio.pessoafisica USING btree (cpf);


--
-- Name: idx_pessoafisica_nome; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_pessoafisica_nome ON guio.pessoafisica USING btree (nome, sobrenome);


--
-- Name: idx_pessoajuridica_cnpj; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_pessoajuridica_cnpj ON guio.pessoajuridica USING btree (cnpj);


--
-- Name: idx_pessoajuridica_razao; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_pessoajuridica_razao ON guio.pessoajuridica USING btree (razaosocial);


--
-- Name: idx_rel_boleto_valor_boleto; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_rel_boleto_valor_boleto ON guio.relacionamentoboletovalorcobranca USING btree (idboletobancario);


--
-- Name: idx_rel_boleto_valor_item_referencia; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_rel_boleto_valor_item_referencia ON guio.relacionamentoboletovalorcobranca USING btree (idvalorcobranca, mesanoreferenciaitem);


--
-- Name: idx_rel_boleto_valor_valor; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_rel_boleto_valor_valor ON guio.relacionamentoboletovalorcobranca USING btree (idvalorcobranca);


--
-- Name: idx_relacionamento_boleto_valor_cobranca_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_relacionamento_boleto_valor_cobranca_uuid ON guio.relacionamentoboletovalorcobranca USING btree (uuid);


--
-- Name: idx_relacionamentovalorcobrancaobjetoimovel_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_relacionamentovalorcobrancaobjetoimovel_uuid ON guio.relacionamentovalorcobrancaobjetoimovel USING btree (uuid);


--
-- Name: idx_relacionamentovalorconfiguracaocobrancacontrato_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_relacionamentovalorconfiguracaocobrancacontrato_uuid ON guio.relacionamentovalorconfiguracaocobrancacontrato USING btree (uuid);


--
-- Name: idx_relacionamentovalorpessoa_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_relacionamentovalorpessoa_uuid ON guio.relacionamentovalorpessoa USING btree (uuid);


--
-- Name: idx_telefone_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_telefone_uuid ON guio.telefone USING btree (uuid);


--
-- Name: idx_usuario_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_usuario_uuid ON guio.usuario USING btree (uuid);


--
-- Name: idx_valor_cobranca_ativa; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_valor_cobranca_ativa ON guio.valorcobranca USING btree (idvalorcobranca) WHERE (ativo = true);


--
-- Name: idx_valor_cobranca_tipo_data; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_valor_cobranca_tipo_data ON guio.valorcobranca USING btree (tipovalorcobranca, datainiciocobranca);


--
-- Name: idx_valorcobranca_uuid; Type: INDEX; Schema: guio; Owner: usuario_teste
--

CREATE INDEX idx_valorcobranca_uuid ON guio.valorcobranca USING btree (uuid);


--
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: usuario_teste
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- Name: boletobancario tr_gerar_codigo_boleto_santander; Type: TRIGGER; Schema: guio; Owner: usuario_teste
--

CREATE TRIGGER tr_gerar_codigo_boleto_santander BEFORE INSERT OR UPDATE ON guio.boletobancario FOR EACH ROW EXECUTE FUNCTION guio.trigger_gerar_codigo_boleto_santander();


--
-- Name: boletobancario tr_gerar_nsu_boleto; Type: TRIGGER; Schema: guio; Owner: usuario_teste
--

CREATE TRIGGER tr_gerar_nsu_boleto BEFORE INSERT OR UPDATE ON guio.boletobancario FOR EACH ROW EXECUTE FUNCTION guio.trigger_gerar_nsu_boleto();


--
-- Name: pessoajuridica trigger_format_cnpj; Type: TRIGGER; Schema: guio; Owner: usuario_teste
--

CREATE TRIGGER trigger_format_cnpj BEFORE INSERT OR UPDATE ON guio.pessoajuridica FOR EACH ROW EXECUTE FUNCTION guio.formatar_documento('cnpj');


--
-- Name: pessoafisica trigger_format_cpf; Type: TRIGGER; Schema: guio; Owner: usuario_teste
--

CREATE TRIGGER trigger_format_cpf BEFORE INSERT OR UPDATE ON guio.pessoafisica FOR EACH ROW EXECUTE FUNCTION guio.formatar_documento('cpf');


--
-- Name: boletobancario boletobancario_idconfiguracaocobrancacontrato_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.boletobancario
    ADD CONSTRAINT boletobancario_idconfiguracaocobrancacontrato_fkey FOREIGN KEY (idconfiguracaocobrancacontrato) REFERENCES guio.configuracaocobrancacontrato(idconfiguracaocobrancacontrato);


--
-- Name: configuracaocobrancabase configuracaocobrancabase_idconfiguracaojuros_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancabase
    ADD CONSTRAINT configuracaocobrancabase_idconfiguracaojuros_fkey FOREIGN KEY (idconfiguracaojuros) REFERENCES guio.configuracaojuros(idconfiguracaojuros);


--
-- Name: configuracaocobrancabase configuracaocobrancabase_idconfiguracaomulta_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancabase
    ADD CONSTRAINT configuracaocobrancabase_idconfiguracaomulta_fkey FOREIGN KEY (idconfiguracaomulta) REFERENCES guio.configuracaomulta(idconfiguracaomulta);


--
-- Name: configuracaocobrancabase configuracaocobrancabase_idconfiguracaoprotesto_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancabase
    ADD CONSTRAINT configuracaocobrancabase_idconfiguracaoprotesto_fkey FOREIGN KEY (idconfiguracaoprotesto) REFERENCES guio.configuracaoprotesto(idconfiguracaoprotesto);


--
-- Name: configuracaocobrancacontrato configuracaocobrancacontrato_idconfiguracaocobrancabase_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancacontrato
    ADD CONSTRAINT configuracaocobrancacontrato_idconfiguracaocobrancabase_fkey FOREIGN KEY (idconfiguracaocobrancabase) REFERENCES guio.configuracaocobrancabase(idconfiguracaocobrancabase);


--
-- Name: configuracaocobrancacontrato configuracaocobrancacontrato_idendereco_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancacontrato
    ADD CONSTRAINT configuracaocobrancacontrato_idendereco_fkey FOREIGN KEY (idendereco) REFERENCES guio.endereco(idendereco);


--
-- Name: configuracaocobrancacontrato configuracaocobrancacontrato_idpessoabeneficiada_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancacontrato
    ADD CONSTRAINT configuracaocobrancacontrato_idpessoabeneficiada_fkey FOREIGN KEY (idpessoabeneficiada) REFERENCES guio.pessoa(idpessoa);


--
-- Name: configuracaocobrancacontrato configuracaocobrancacontrato_idpessoapagadora_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.configuracaocobrancacontrato
    ADD CONSTRAINT configuracaocobrancacontrato_idpessoapagadora_fkey FOREIGN KEY (idpessoapagadora) REFERENCES guio.pessoa(idpessoa);


--
-- Name: email email_idpessoa_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.email
    ADD CONSTRAINT email_idpessoa_fkey FOREIGN KEY (idpessoa) REFERENCES guio.pessoa(idpessoa);


--
-- Name: endereco endereco_idcidade_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.endereco
    ADD CONSTRAINT endereco_idcidade_fkey FOREIGN KEY (idcidade) REFERENCES guio.cidade(idcidade);


--
-- Name: endereco endereco_idpessoa_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.endereco
    ADD CONSTRAINT endereco_idpessoa_fkey FOREIGN KEY (idpessoa) REFERENCES guio.pessoa(idpessoa);


--
-- Name: objetoimovel objetoimovel_idendereco_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.objetoimovel
    ADD CONSTRAINT objetoimovel_idendereco_fkey FOREIGN KEY (idendereco) REFERENCES guio.endereco(idendereco);


--
-- Name: pessoafisica pessoafisica_idpessoa_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.pessoafisica
    ADD CONSTRAINT pessoafisica_idpessoa_fkey FOREIGN KEY (idpessoa) REFERENCES guio.pessoa(idpessoa) ON DELETE CASCADE;


--
-- Name: pessoajuridica pessoajuridica_idpessoa_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.pessoajuridica
    ADD CONSTRAINT pessoajuridica_idpessoa_fkey FOREIGN KEY (idpessoa) REFERENCES guio.pessoa(idpessoa) ON DELETE CASCADE;


--
-- Name: relacionamentoboletovalorcobranca relacionamentoboletovalorcobranca_idboletobancario_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentoboletovalorcobranca
    ADD CONSTRAINT relacionamentoboletovalorcobranca_idboletobancario_fkey FOREIGN KEY (idboletobancario) REFERENCES guio.boletobancario(idboletobancario);


--
-- Name: relacionamentoboletovalorcobranca relacionamentoboletovalorcobranca_idvalorcobranca_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentoboletovalorcobranca
    ADD CONSTRAINT relacionamentoboletovalorcobranca_idvalorcobranca_fkey FOREIGN KEY (idvalorcobranca) REFERENCES guio.valorcobranca(idvalorcobranca);


--
-- Name: relacionamentovalorcobrancaobjetoimovel relacionamentovalorcobrancaobjetoimovel_idobjetoimovel_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorcobrancaobjetoimovel
    ADD CONSTRAINT relacionamentovalorcobrancaobjetoimovel_idobjetoimovel_fkey FOREIGN KEY (idobjetoimovel) REFERENCES guio.objetoimovel(idobjetoimovel);


--
-- Name: relacionamentovalorcobrancaobjetoimovel relacionamentovalorcobrancaobjetoimovel_idvalorcobranca_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorcobrancaobjetoimovel
    ADD CONSTRAINT relacionamentovalorcobrancaobjetoimovel_idvalorcobranca_fkey FOREIGN KEY (idvalorcobranca) REFERENCES guio.valorcobranca(idvalorcobranca);


--
-- Name: relacionamentovalorconfiguracaocobrancacontrato relacionamentovalorconfigurac_idconfiguracaocobrancacontra_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorconfiguracaocobrancacontrato
    ADD CONSTRAINT relacionamentovalorconfigurac_idconfiguracaocobrancacontra_fkey FOREIGN KEY (idconfiguracaocobrancacontrato) REFERENCES guio.configuracaocobrancacontrato(idconfiguracaocobrancacontrato);


--
-- Name: relacionamentovalorconfiguracaocobrancacontrato relacionamentovalorconfiguracaocobrancacon_idvalorcobranca_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorconfiguracaocobrancacontrato
    ADD CONSTRAINT relacionamentovalorconfiguracaocobrancacon_idvalorcobranca_fkey FOREIGN KEY (idvalorcobranca) REFERENCES guio.valorcobranca(idvalorcobranca);


--
-- Name: relacionamentovalorpessoa relacionamentovalorpessoa_idpessoa_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorpessoa
    ADD CONSTRAINT relacionamentovalorpessoa_idpessoa_fkey FOREIGN KEY (idpessoa) REFERENCES guio.pessoa(idpessoa);


--
-- Name: relacionamentovalorpessoa relacionamentovalorpessoa_idvalorcobranca_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.relacionamentovalorpessoa
    ADD CONSTRAINT relacionamentovalorpessoa_idvalorcobranca_fkey FOREIGN KEY (idvalorcobranca) REFERENCES guio.valorcobranca(idvalorcobranca);


--
-- Name: telefone telefone_idpessoa_fkey; Type: FK CONSTRAINT; Schema: guio; Owner: usuario_teste
--

ALTER TABLE ONLY guio.telefone
    ADD CONSTRAINT telefone_idpessoa_fkey FOREIGN KEY (idpessoa) REFERENCES guio.pessoa(idpessoa);


--
-- PostgreSQL database dump complete
--

INSERT INTO guio.controleBoletoNumericoSantander (id, ultimoCodigoBoletoNumerico)
VALUES (1, 1);

INSERT INTO guio.Cidade (nome, UF) VALUES
    ('São Paulo', 'SP');
