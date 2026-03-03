package org.guio.app;

import java.util.Objects;

public record RDatabaseConfig(
	    String host,
	    String port,
	    String name,
	    String user,
	    String password
	) {
	    public RDatabaseConfig {
	        Objects.requireNonNull(host, "DB_HOST não configurado");
	        Objects.requireNonNull(port, "DB_PORT não configurado");
	        Objects.requireNonNull(name, "DB_NAME não configurado");
	        Objects.requireNonNull(user, "DB_USER não configurado");
	        Objects.requireNonNull(password, "DB_PASSWORD não configurado");
	        
	        if (host.isBlank() || port.isBlank() || name.isBlank()) {
	            throw new IllegalArgumentException("Campos de configuração não podem estar vazios");
	        }
	    }

	    String jdbcUrl() {
	        return String.format("jdbc:postgresql://%s:%s/%s", host, port, name);
	    }
	    
	    public static RDatabaseConfig fromEnvironment() {
	        return new RDatabaseConfig(
	                System.getenv("DB_HOST"),
	                System.getenv("DB_PORT"),
	                System.getenv("DB_NAME"),
	                System.getenv("DB_USER"),
	                System.getenv("DB_PASSWORD")
	            );
	    }
	}
