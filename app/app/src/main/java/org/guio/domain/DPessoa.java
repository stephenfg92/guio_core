package org.guio.domain;

import org.guio.data.IPessoa;

public final class DPessoa {
    private DPessoa() {} // Construtor privado para classe utilitária
    
    public static boolean validarCPF(String cpf) {
        // Implementação da mesma lógica do validar_cpf do PostgreSQL
    	if (cpf == null || !cpf.matches("^\\d{11}$")) {
    	    return false;
    	}
        
        // Se todos os dígitos são iguais
        if (cpf.matches("^(\\d)\\1{10}$")) {
            return false;
        }
        
        // Calcula dígitos verificadores
        int[] numeros = cpf.chars().map(c -> c - '0').toArray();
        
        // Primeiro dígito
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += numeros[i] * (10 - i);
        }
        
        int primeiroDigito = 11 - (soma % 11);
        if (primeiroDigito > 9) {
            primeiroDigito = 0;
        }
        
        if (numeros[9] != primeiroDigito) {
            return false;
        }
        
        // Segundo dígito
        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += numeros[i] * (11 - i);
        }
        
        int segundoDigito = 11 - (soma % 11);
        if (segundoDigito > 9) {
            segundoDigito = 0;
        }
        
        return numeros[10] == segundoDigito;
    }
    
    public static boolean validarCNPJ(String cnpj) {
        // Implementação da mesma lógica do validar_cnpj do PostgreSQL
    	if (cnpj == null || !cnpj.matches("^\\d{14}$")) {
    	    return false;
    	}
        
        // Se todos os dígitos são iguais
        if (cnpj.matches("^(\\d)\\1{13}$")) {
            return false;
        }
        
        int[] multiplicadores1 = {5,4,3,2,9,8,7,6,5,4,3,2};
        int[] multiplicadores2 = {6,5,4,3,2,9,8,7,6,5,4,3,2};
        
        // Calcula dígitos verificadores
        int[] numeros = cnpj.chars().map(c -> c - '0').toArray();
        
        // Primeiro dígito
        int soma = 0;
        for (int i = 0; i < 12; i++) {
            soma += numeros[i] * multiplicadores1[i];
        }
        
        int primeiroDigito = 11 - (soma % 11);
        if (primeiroDigito > 9) {
            primeiroDigito = 0;
        }
        
        if (numeros[12] != primeiroDigito) {
            return false;
        }
        
        // Segundo dígito
        soma = 0;
        for (int i = 0; i < 13; i++) {
            soma += numeros[i] * multiplicadores2[i];
        }
        
        int segundoDigito = 11 - (soma % 11);
        if (segundoDigito > 9) {
            segundoDigito = 0;
        }
        
        return numeros[13] == segundoDigito;
    }

    public static String obterIdentificacaoPessoa(IPessoa pessoa) {
    	return switch (pessoa) {
    		case IPessoa.RPessoaFisica pf -> 
    			String.format("CPF: %s, Nome: %s %s", pf.cpf(), pf.nome(), pf.sobrenome());
    		case IPessoa.RPessoaJuridica pj -> 
    			String.format("CNPJ: %s, Razão Social: %s%s", 
    				pj.cnpj(), 
    				pj.razaoSocial(),
    				pj.nomeFantasia() != null ? ", Nome Fantasia: " + pj.nomeFantasia() : "");
    	};
    }
}