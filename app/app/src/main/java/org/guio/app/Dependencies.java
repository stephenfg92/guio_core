package org.guio.app;

import org.guio.app.persistence.dao.DaoBoletoBancario;
import org.guio.app.persistence.dao.DaoConfiguracaoCobranca;
import org.guio.app.persistence.dao.DaoPessoa;
import org.guio.app.persistence.dao.DaoValorCobranca;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

public final class Dependencies {
    private static RDependencies instance;
    private Dependencies() {}

    public static synchronized RDependencies get() {
        if (instance == null) {
            initializeDefaultDependencies();
        }
        return instance;
    }
    
    public static synchronized RDependencies initializeCustom(RDependencies customDependencies) {    	
    	if (instance == null) {
    		instance = customDependencies;
    	}
    	
    	return instance;
    }

    private static void initializeDefaultDependencies() {
        var ds = Database.getDataSource(RDatabaseConfig.fromEnvironment());
        var dsl = DSL.using(ds, SQLDialect.POSTGRES);

        instance = new RDependencies(
            new DaoPessoa(dsl),
            new DaoConfiguracaoCobranca(dsl),
            new DaoValorCobranca(dsl),
            new DaoBoletoBancario(dsl)
        );
    }

    public static synchronized void close() {
        if (instance != null) {
            Database.closeDataSource();
            instance = null;
        }
    }
}