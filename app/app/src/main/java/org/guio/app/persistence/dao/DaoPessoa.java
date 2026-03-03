package org.guio.app.persistence.dao;

import org.guio.app.persistence.IOpPessoa;
import org.guio.data.IPessoa;
import org.guio.data.IPessoa.*;
import org.guio.data.REmailAddress;
import org.guio.data.RListaImutavel;
import org.jooq.DSLContext;
import org.jooq.Record;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.guio.jooq.tables.Email.EMAIL;
import static org.guio.jooq.tables.Viewpessoa.VIEWPESSOA;
import static org.guio.jooq.Tables.PERFILCOBRANCA;
import static org.jooq.impl.DSL.field;

public class DaoPessoa implements IOpPessoa {
    private final DSLContext dsl;
    private static final String ALIASDOCUMENTO = "documento";
    private static final String IDPESSOA_NUMERICO = "idpessoa_numerico";

    public DaoPessoa(DSLContext dsl) {
        this.dsl = dsl;
    }

    public RListaImutavel<IPessoa> obterPessoasPagadorasComConfiguracoesDeCobrancaAtivas() {
        var query = dsl
            .selectDistinct(
                VIEWPESSOA.IDPESSOA,
                VIEWPESSOA.IDPESSOA_NUMERICO,
                VIEWPESSOA.ATIVO,
                VIEWPESSOA.TIPOPESSOA,
                VIEWPESSOA.NOME,
                VIEWPESSOA.SOBRENOME,
                VIEWPESSOA.DOCUMENTO.as(ALIASDOCUMENTO),
                VIEWPESSOA.DATANASCIMENTO,
                VIEWPESSOA.TIPOGENERO,
                VIEWPESSOA.RAZAOSOCIAL,
                VIEWPESSOA.NOMEFANTASIA
            )
            .from(VIEWPESSOA)
            .innerJoin(PERFILCOBRANCA)
            .on(VIEWPESSOA.IDPESSOA_NUMERICO.eq(PERFILCOBRANCA.IDPESSOAPAGADORA))
            .and(PERFILCOBRANCA.ATIVO.eq(true));
        
        var pessoas = query.fetch();

        List<IPessoa> listaPessoas = new ArrayList<>();
        
        for (Record r : pessoas) {
            List<String> emailsString = dsl
                .select(EMAIL.EMAIL_)
                .from(EMAIL)
                .where(EMAIL.IDPESSOA.eq(r.get(VIEWPESSOA.IDPESSOA_NUMERICO)))
                .fetch(EMAIL.EMAIL_);
                
            List<REmailAddress> emails = new ArrayList<>();
            for (String email : emailsString) {
                if (email != null) {
                    emails.add(new REmailAddress(email));
                }
            }

            IPessoa pessoa = switch(r.get(VIEWPESSOA.TIPOPESSOA)) {
                case PF -> new RPessoaFisica(
                    r.get(VIEWPESSOA.IDPESSOA, UUID.class),
                    Boolean.TRUE.equals(r.get(VIEWPESSOA.ATIVO)),
                    r.get(VIEWPESSOA.NOME),
                    r.get(VIEWPESSOA.SOBRENOME),
                    r.get(field(ALIASDOCUMENTO, String.class)),
                    r.get(VIEWPESSOA.DATANASCIMENTO),
                    r.get(VIEWPESSOA.TIPOGENERO),
                    emails
                );
                case PJ -> new RPessoaJuridica(
                    r.get(VIEWPESSOA.IDPESSOA, UUID.class),
                    Boolean.TRUE.equals(r.get(VIEWPESSOA.ATIVO)),
                    r.get(VIEWPESSOA.RAZAOSOCIAL),
                    r.get(VIEWPESSOA.NOMEFANTASIA),
                    r.get(field(ALIASDOCUMENTO, String.class)),
                    emails
                );
            };
            
            listaPessoas.add(pessoa);
        }
        
        return new RListaImutavel<>(listaPessoas);
    }

	@Override
	public Optional<IPessoa> findByUUID(UUID uuidPessoa) {
	    Map<Record, List<String>> result = dsl
	        .select(
	            VIEWPESSOA.IDPESSOA,
	            field(IDPESSOA_NUMERICO, Integer.class),
	            VIEWPESSOA.ATIVO,
	            VIEWPESSOA.TIPOPESSOA,
	            VIEWPESSOA.NOME,
	            VIEWPESSOA.SOBRENOME,
	            VIEWPESSOA.DOCUMENTO.as(ALIASDOCUMENTO),
	            VIEWPESSOA.DATANASCIMENTO,
	            VIEWPESSOA.TIPOGENERO,
	            VIEWPESSOA.RAZAOSOCIAL,
	            VIEWPESSOA.NOMEFANTASIA,
	            EMAIL.EMAIL_
	        )
	        .from(VIEWPESSOA)
	        .leftJoin(EMAIL).on(EMAIL.IDPESSOA.eq(field(IDPESSOA_NUMERICO, Integer.class)))
	        .where(VIEWPESSOA.IDPESSOA.eq(uuidPessoa))
	        .fetchGroups(
	            r -> r,
	            r -> r.get(EMAIL.EMAIL_)
	        );

	    if (result.isEmpty()) {
	        return Optional.empty();
	    }

	    Record jooqRecord = result.keySet().iterator().next();
	    List<REmailAddress> emails = result.get(jooqRecord).stream()
	        .filter(Objects::nonNull)
	        .map(REmailAddress::new)
	        .toList();

	    IPessoa pessoa = switch(jooqRecord.get(VIEWPESSOA.TIPOPESSOA)) {
	        case PF -> new RPessoaFisica(
	            jooqRecord.get(VIEWPESSOA.IDPESSOA, UUID.class),
	            Boolean.TRUE.equals(jooqRecord.get(VIEWPESSOA.ATIVO)),
	            jooqRecord.get(VIEWPESSOA.NOME),
	            jooqRecord.get(VIEWPESSOA.SOBRENOME),
	            jooqRecord.get(ALIASDOCUMENTO, String.class),
	            jooqRecord.get(VIEWPESSOA.DATANASCIMENTO),
	            jooqRecord.get(VIEWPESSOA.TIPOGENERO),
	            emails
	        );
	        case PJ -> new RPessoaJuridica(
	            jooqRecord.get(VIEWPESSOA.IDPESSOA, UUID.class),
	            Boolean.TRUE.equals(jooqRecord.get(VIEWPESSOA.ATIVO)),
	            jooqRecord.get(VIEWPESSOA.RAZAOSOCIAL),
	            jooqRecord.get(VIEWPESSOA.NOMEFANTASIA),
	            jooqRecord.get(ALIASDOCUMENTO, String.class),
	            emails
	        );
	    };

	    return Optional.of(pessoa);
	}
}