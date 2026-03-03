package org.guio.data;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.guio.jooq.enums.Tipogenero;

public sealed interface IPessoa permits IPessoa.RPessoaFisica, IPessoa.RPessoaJuridica {
	
	List<REmailAddress> emails();
	
	UUID uuid();
	

    record RPessoaFisica(
        UUID uuid,
        boolean ativo,
        String nome,
        String sobrenome,
        String cpf,
        LocalDate dataNascimento,
        Tipogenero tipoGenero,
        List<REmailAddress> emails
    ) implements IPessoa {
        public RPessoaFisica {
            Objects.requireNonNull(uuid, "uuid não pode ser nulo");
            Objects.requireNonNull(nome, "nome não pode ser nulo");
            Objects.requireNonNull(sobrenome, "sobrenome não pode ser nulo");
            Objects.requireNonNull(cpf, "cpf não pode ser nulo");
            Objects.requireNonNull(dataNascimento, "dataNascimento não pode ser nulo");
            Objects.requireNonNull(tipoGenero, "tipoGenero não pode ser nulo");

            if (nome.length() < 2) {
                throw new IllegalArgumentException("nome deve ter pelo menos 2 caracteres");
            }

            if (sobrenome.length() < 2) {
                throw new IllegalArgumentException("sobrenome deve ter pelo menos 2 caracteres");
            }

            if (!cpf.matches("^\\d{11}$")) {
                throw new IllegalArgumentException("cpf deve conter exatamente 11 dígitos");
            }

            if (dataNascimento.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("dataNascimento não pode ser uma data futura");
            }
            
            emails = List.copyOf(emails);
        }
        
    }

    record RPessoaJuridica(
        UUID uuid,
        boolean ativo,
        String razaoSocial,
        String nomeFantasia,
        String cnpj,
        List<REmailAddress> emails
    ) implements IPessoa {
        public RPessoaJuridica {
            Objects.requireNonNull(uuid, "uuidPessoa não pode ser nulo");
            Objects.requireNonNull(razaoSocial, "razaoSocial não pode ser nulo");
            Objects.requireNonNull(cnpj, "cnpj não pode ser nulo");

            if (razaoSocial.length() < 2) {
                throw new IllegalArgumentException("razaoSocial deve ter pelo menos 2 caracteres");
            }

            if (!cnpj.matches("^\\d{14}$")) {
                throw new IllegalArgumentException("cnpj deve conter exatamente 14 dígitos");
            }
            
            emails = List.copyOf(emails);
        }
        
    }
}