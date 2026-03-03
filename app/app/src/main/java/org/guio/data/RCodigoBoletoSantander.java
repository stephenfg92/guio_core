package org.guio.data;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public record RCodigoBoletoSantander(
    IPessoa pessoa, 
    RConfiguracaoCobranca configuracao, 
    LocalDate dataVencimento
) {
    
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("ddMMyy");
    private static final int TAMANHO_MAXIMO = 15;
    
    public RCodigoBoletoSantander {
        Objects.requireNonNull(pessoa, "pessoa não pode ser nula");
        Objects.requireNonNull(configuracao, "configuracao não pode ser nula");
        Objects.requireNonNull(dataVencimento, "dataVencimento não pode ser nula");
    }
    
    /**
     * Gerado pelo Claude Sonnet 4.5
     * 
     * Gera o código único do boleto seguindo o padrão:
     * - Iniciais do nome da pessoa pagadora
     * - Data de vencimento no formato DDMMYY
     * - Parte do UUID da configuração de cobrança
     * 
     * Tudo truncado para não ultrapassar 15 caracteres alfanuméricos.
     * 
     * @return código único do boleto para o Santander
     */
    public String gerarCodigo() {
        String iniciais = extrairIniciais();
        String dataFormatada = dataVencimento.format(FORMATO_DATA);
        String uuidConfiguracaoCobranca = extrairUuidLimpo();
        
        String codigoCompleto = iniciais + dataFormatada + uuidConfiguracaoCobranca;
        
        // Trunca para o tamanho máximo se necessário
        if (codigoCompleto.length() > TAMANHO_MAXIMO) {
            return codigoCompleto.substring(0, TAMANHO_MAXIMO);
        }
        
        return codigoCompleto;
    }
    
    private String extrairIniciais() {
        return switch (pessoa) {
            case IPessoa.RPessoaFisica pf -> {
                String primeiraInicial = pf.nome().substring(0, 1).toUpperCase();
                String segundaInicial = pf.sobrenome().substring(0, 1).toUpperCase();
                yield primeiraInicial + segundaInicial;
            }
            case IPessoa.RPessoaJuridica pj -> {
                String[] palavras = pj.razaoSocial().trim().split("\\s+");
                if (palavras.length >= 2) {
                    yield palavras[0].substring(0, 1).toUpperCase() + 
                          palavras[1].substring(0, 1).toUpperCase();
                } else {
                    // Se houver apenas uma palavra, pega as duas primeiras letras
                    String razao = palavras[0];
                    if (razao.length() >= 2) {
                        yield razao.substring(0, 2).toUpperCase();
                    } else {
                        yield razao.toUpperCase();
                    }
                }
            }
        };
    }
    
    private String extrairUuidLimpo() {
        String uuidString = configuracao.uuidConfiguracaoCobrancaContrato().toString();
        // Remove hífens e mantém apenas caracteres alfanuméricos
        return uuidString.replace("-", "");
    }
}