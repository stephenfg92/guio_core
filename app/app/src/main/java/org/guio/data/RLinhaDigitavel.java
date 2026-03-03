package org.guio.data;

import java.util.Objects;
import java.util.regex.Pattern;

public record RLinhaDigitavel(String linha) {
    private static final int TAMANHO_LINHA_DIGITAVEL = 47;
    private static final Pattern PATTERN_NUMERICO = Pattern.compile("^\\d+$");
    
    public RLinhaDigitavel {
        Objects.requireNonNull(linha, "A linha digitável não pode ser nula");
        
        String linhaLimpa = linha.replaceAll("\\s+", "").replaceAll("[.-]", "");
        
        if (linhaLimpa.isEmpty()) {
            throw new IllegalArgumentException("A linha digitável não pode ser vazia");
        }
        
        if (linhaLimpa.length() != TAMANHO_LINHA_DIGITAVEL) {
            throw new IllegalArgumentException(
                "A linha digitável deve ter exatamente " + TAMANHO_LINHA_DIGITAVEL + 
                " dígitos (valor atual tem " + linhaLimpa.length() + " dígitos)"
            );
        }
        
        if (!PATTERN_NUMERICO.matcher(linhaLimpa).matches()) {
            throw new IllegalArgumentException(
                "A linha digitável deve conter apenas dígitos numéricos"
            );
        }
        
        // Validação dos dígitos verificadores dos campos
        if (!saoDigitosVerificadoresValidos(linhaLimpa)) {
            throw new IllegalArgumentException(
                "Linha digitável com dígitos verificadores inválidos"
            );
        }
        
        linha = linhaLimpa;
    }
    
    public RLinhaDigitavel(String linha, boolean permitirFormatacao) {
        this(permitirFormatacao ? linha : linha.replaceAll("[\\s.-]", ""));
    }
    
    private static boolean saoDigitosVerificadoresValidos(String linha) {
        try {
            // Valida DV do Campo 1 (posição 9)
            String campo1 = linha.substring(0, 9);
            int dv1Informado = Integer.parseInt(linha.substring(9, 10));
            if (calcularDVModulo10(campo1) != dv1Informado) return false;
            
            // Valida DV do Campo 2 (posição 20)
            String campo2 = linha.substring(10, 20);
            int dv2Informado = Integer.parseInt(linha.substring(20, 21));
            if (calcularDVModulo10(campo2) != dv2Informado) return false;
            
            // Valida DV do Campo 3 (posição 31)
            String campo3 = linha.substring(21, 31);
            int dv3Informado = Integer.parseInt(linha.substring(31, 32));
            if (calcularDVModulo10(campo3) != dv3Informado) return false;
            
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private static int calcularDVModulo10(String campo) {
        int soma = 0;
        boolean multiplicarPor2 = true;
        
        for (int i = campo.length() - 1; i >= 0; i--) {
            int digito = Integer.parseInt(String.valueOf(campo.charAt(i)));
            
            if (multiplicarPor2) {
                digito *= 2;
                if (digito > 9) {
                    digito = digito / 10 + digito % 10;
                }
            }
            
            soma += digito;
            multiplicarPor2 = !multiplicarPor2;
        }
        
        int resto = soma % 10;
        return resto == 0 ? 0 : 10 - resto;
    }
    
    /**
     * Retorna a linha digitável formatada com espaços
     * Formato: XXXXX.XXXXX XXXXX.XXXXXX XXXXX.XXXXXX X XXXXXXXXXXXXXX
     */
    public String formatada() {
        return String.format("%s.%s %s.%s %s.%s %s %s",
            linha.substring(0, 5),
            linha.substring(5, 10),
            linha.substring(10, 15),
            linha.substring(15, 21),
            linha.substring(21, 26),
            linha.substring(26, 32),
            linha.substring(32, 33),
            linha.substring(33, 47)
        );
    }
    
    /**
     * Retorna o Campo 1 (10 dígitos)
     * Código do banco + moeda + primeiros 5 dígitos do campo livre + DV
     */
    public String campo1() {
        return linha.substring(0, 10);
    }
    
    /**
     * Retorna o Campo 2 (10 dígitos)
     * Próximos 10 dígitos do campo livre + DV
     */
    public String campo2() {
        return linha.substring(10, 21);
    }
    
    /**
     * Retorna o Campo 3 (10 dígitos)
     * Últimos 10 dígitos do campo livre + DV
     */
    public String campo3() {
        return linha.substring(21, 32);
    }
    
    /**
     * Retorna o Campo 4 (1 dígito)
     * Dígito verificador geral do código de barras
     */
    public String campo4() {
        return linha.substring(32, 33);
    }
    
    /**
     * Retorna o Campo 5 (14 dígitos)
     * Fator de vencimento (4 dígitos) + valor do documento (10 dígitos)
     */
    public String campo5() {
        return linha.substring(33, 47);
    }
    
    /**
     * Converte a linha digitável para código de barras
     */
    public RCodigoDeBarras paraCodigoDeBarras() {
        String codigoBanco = linha.substring(0, 3);
        String codigoMoeda = linha.substring(3, 4);
        String digitoVerificador = campo4();
        String fatorVencimento = linha.substring(33, 37);
        String valor = linha.substring(37, 47);
        
        // Reconstrói o campo livre a partir dos campos 1, 2 e 3 (removendo os DVs)
        String campoLivre = linha.substring(4, 9) +   // Campo 1 sem DV
                           linha.substring(10, 20) +  // Campo 2 sem DV
                           linha.substring(21, 31);   // Campo 3 sem DV
        
        String codigoBarras = codigoBanco + codigoMoeda + digitoVerificador + 
                             fatorVencimento + valor + campoLivre;
        
        return new RCodigoDeBarras(codigoBarras);
    }
}