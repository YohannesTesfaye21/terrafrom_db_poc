package com.jopro.gateway.config;

import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class MultitenantDataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(MultitenantDataSourceConfig.class);

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties gatewayDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource dataSource(DataSourceProperties gatewayDataSourceProperties) {
        return gatewayDataSourceProperties.initializeDataSourceBuilder().build();
    }

    @Bean
    @Primary
    public Flyway flyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();
    }

    @Bean
    @ConfigurationProperties("app.multitenant.datasource")
    public DataSourceProperties multitenantDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "multitenantDataSource")
    public DataSource multitenantDataSource(
            @Qualifier("multitenantDataSourceProperties") DataSourceProperties multitenantDataSourceProperties
    ) {
        HikariDataSource dataSource = multitenantDataSourceProperties
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
        dataSource.setMaximumPoolSize(3);
        dataSource.setInitializationFailTimeout(-1);
        return dataSource;
    }

    @Bean(name = "multitenantFlyway")
    public Flyway multitenantFlyway(
            @Value("${app.multitenant.migrate-on-startup:true}") boolean migrateOnStartup,
            @Qualifier("multitenantDataSource") DataSource multitenantDataSource
    ) {
        Flyway flyway = Flyway.configure()
                .dataSource(multitenantDataSource)
                .locations("classpath:db/migration/multitenant")
                .baselineOnMigrate(true)
                .load();

        if (migrateOnStartup) {
            try {
                flyway.migrate();
            } catch (Exception ex) {
                log.warn("Skipping multitenant Flyway migration: {}", ex.getMessage());
            }
        }

        return flyway;
    }
}
