package org.guio.app;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import org.guio.app.service.SBoletos;
import org.guio.data.RDataReferencia;
import org.apache.logging.log4j.LogManager;

public class MainCLI {
	
	@SuppressWarnings("java:S106")
    public static void main(String[] args) {
        if (args.length == 0) {
            mostrarUso();
            return;
        }
        
        var logger = LogManager.getLogger(MainCLI.class);
        logger.info("Data/Hora de execução: {} {}", LocalDate.now(), java.time.LocalTime.now());
        logger.info("Argumentos: {}", () -> String.join(" ", args));
        
        try {
            RDataReferencia dataReferencia = parseDataReferencia(args);
            
            if (contemArgumento("--todaspessoas", args)) {
                var result = SBoletos.incluirRascunhosDeValoresEmAberto(dataReferencia);
                System.out.println("Processamento concluído para " + result.size() + " pessoas");
                
            } else {
                UUID uuidPessoa = parseUUID(args);
                var result = SBoletos.incluirRascunhosDeValoresEmAberto(uuidPessoa, dataReferencia);
                
                if (result.isPresent()) {
                    System.out.println("Boletos gerados para a pessoa " + uuidPessoa + ": " + result.get().size());
                } else {
                    System.out.println("Pessoa não encontrada para o UUID: " + uuidPessoa);
                }
            }
            
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
            mostrarUso();
        }
    }
    
    private static RDataReferencia parseDataReferencia(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("--data".equals(args[i])) {
                try {
                    LocalDate data = LocalDate.parse(args[i + 1], DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    return new RDataReferencia(data);
                } catch (DateTimeParseException _) {
                    throw new IllegalArgumentException("Data inválida: " + args[i + 1] + ". Use o formato: yyyy-MM-dd");
                }
            }
        }
        
        throw new IllegalArgumentException("Argumento --data não informado");
    }
    
    private static UUID parseUUID(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("--uuidpagador".equals(args[i])) {
                try {
                    return UUID.fromString(args[i + 1]);
                } catch (IllegalArgumentException _) {
                    throw new IllegalArgumentException("UUID inválido: " + args[i + 1] + ". Use o formato: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx");
                }
            }
        }
        throw new IllegalArgumentException("Argumento --uuidpagador não encontrado ou UUID não informado");
    }
    
    private static boolean contemArgumento(String argumento, String[] args) {
        for (String arg : args) {
            if (argumento.equals(arg)) {
                return true;
            }
        }
        return false;
    }
    
    @SuppressWarnings("java:S106")
    private static void mostrarUso() {
        System.out.println("Uso:");
        System.out.println("  Para todas as pessoas:");
        System.out.println("    java MainTest --todaspessoas [--data yyyy-MM-dd]");
        System.out.println();
        System.out.println("  Para pessoa específica:");
        System.out.println("    java MainTest --uuidpagador <UUID> [--data yyyy-MM-dd]");
        System.out.println();
        System.out.println("Exemplos:");
        System.out.println("    java MainTest --todaspessoas --data 2025-09-01");
        System.out.println("    java MainTest --uuidpagador 550e8400-e29b-41d4-a716-446655440000 --data 2025-09-01");
        System.out.println("    java MainTest --todaspessoas");
        System.out.println("    java MainTest --uuidpagador 550e8400-e29b-41d4-a716-446655440000");
    }
}