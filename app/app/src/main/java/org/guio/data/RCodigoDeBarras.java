package org.guio.data;

import java.util.Objects;
import java.util.regex.Pattern;

public record RCodigoDeBarras(String codigo) {
    private static final int TAMANHO_CODIGO_BARRAS = 44;
    private static final Pattern PATTERN_NUMERICO = Pattern.compile("^\\d+$");
    
    public RCodigoDeBarras {
        Objects.requireNonNull(codigo, "O código de barras não pode ser nulo");
        
        String codigoLimpo = codigo.trim();
        
        if (codigoLimpo.isEmpty()) {
            throw new IllegalArgumentException("O código de barras não pode ser vazio");
        }
        
        if (codigoLimpo.length() != TAMANHO_CODIGO_BARRAS) {
            throw new IllegalArgumentException(
                "O código de barras deve ter exatamente " + TAMANHO_CODIGO_BARRAS + 
                " dígitos (valor atual tem " + codigoLimpo.length() + " dígitos)"
            );
        }
        
        if (!PATTERN_NUMERICO.matcher(codigoLimpo).matches()) {
            throw new IllegalArgumentException(
                "O código de barras deve conter apenas dígitos numéricos"
            );
        }
        
        // Validação básica do dígito verificador (posição 4)
        if (!isDigitoVerificadorValido(codigoLimpo)) {
            throw new IllegalArgumentException(
                "Código de barras com dígito verificador inválido"
            );
        }
        
        codigo = codigoLimpo;
    }
    
    private static boolean isDigitoVerificadorValido(String codigo) {
        try {
            String codigoSemDV = codigo.substring(0, 4) + codigo.substring(5);
            int digitoVerificador = Integer.parseInt(codigo.substring(4, 5));
            
            int soma = 0;
            int multiplicador = 2;
            
            // CORREÇÃO: iterar da DIREITA para ESQUERDA
            for (int i = codigoSemDV.length() - 1; i >= 0; i--) {
                soma += Character.getNumericValue(codigoSemDV.charAt(i)) * multiplicador;
                multiplicador = multiplicador == 9 ? 2 : multiplicador + 1;
            }
            
            int resto = soma % 11;
            
            int dvCalculado;
            if (resto == 0 || resto == 1 || resto == 10) {
                dvCalculado = 1;
            } else {
                dvCalculado = 11 - resto;
            }
            
            return dvCalculado == digitoVerificador;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Retorna o código do banco (primeiros 3 dígitos)
     */
    public String codigoBanco() {
        return codigo.substring(0, 3);
    }
    
    /**
     * Retorna o código da moeda (4º dígito)
     */
    public String codigoMoeda() {
        return codigo.substring(3, 4);
    }
    
    /**
     * Retorna o dígito verificador (5º dígito)
     */
    public String digitoVerificador() {
        return codigo.substring(4, 5);
    }
    
    /**
     * Retorna o fator de vencimento (6º ao 9º dígito)
     */
    public String fatorVencimento() {
        return codigo.substring(5, 9);
    }
    
    /**
     * Retorna o valor do documento (10º ao 19º dígito)
     */
    public String valorDocumento() {
        return codigo.substring(9, 19);
    }
    
    /**
     * Retorna o campo livre (20º ao 44º dígito)
     */
    public String campoLivre() {
        return codigo.substring(19);
    }
}