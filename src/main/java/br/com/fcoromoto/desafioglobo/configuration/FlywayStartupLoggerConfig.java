package br.com.fcoromoto.desafioglobo.configuration;

import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Slf4j
//@Configuration
public class FlywayStartupLoggerConfig {

//    @Bean
    public ApplicationRunner flywayStartupLogger(Flyway flyway) {
        return args -> {
            MigrationInfoService info = flyway.info();

            MigrationInfo[] applied = info.applied();
            MigrationInfo[] pending = info.pending();
            MigrationInfo current = info.current();

            log.info("==============================================");
            log.info("Flyway - Status de Migrações");
            log.info("Schema(s): {}", Arrays.toString(flyway.getConfiguration().getSchemas()));
            log.info("Localização(ões): {}", Arrays.toString(flyway.getConfiguration().getLocations()));
            log.info("Versão atual: {}", (current != null ? current.getVersion() : "NENHUMA (schema vazio)"));
            log.info("Aplicadas: {}", applied != null ? applied.length : 0);
            log.info("Pendentes: {}", pending != null ? pending.length : 0);

            if (pending != null && pending.length > 0) {
                log.warn("⚠️ Existem migrações pendentes. As pendentes são:");
                for (MigrationInfo m : pending) {
                    log.warn(" - {} : {}", m.getVersion(), m.getDescription());
                }
            } else {
                log.info("✅ Nenhuma migração pendente.");
            }

            log.info("==============================================");
        };
    }
}
