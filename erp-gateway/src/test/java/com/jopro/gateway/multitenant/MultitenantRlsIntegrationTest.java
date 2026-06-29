package com.jopro.gateway.multitenant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jopro.gateway.tenant.TenantContext;
import com.zaxxer.hikari.HikariDataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker = true)
class MultitenantRlsIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("postgres")
            .withUsername("postgres")
            .withPassword("test");

    private static String multitenantJdbcUrl;
    private static MultitenantOrderService orderService;

    @BeforeAll
    static void setUpSchema() throws Exception {
        multitenantJdbcUrl = postgres.getJdbcUrl().replace("/postgres", "/multitenant_shared");

        try (Connection connection = DriverManager.getConnection(postgres.getJdbcUrl(), "postgres", "test");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE multitenant_shared");
        }

        Flyway.configure()
                .dataSource(multitenantJdbcUrl, "postgres", "test")
                .locations("classpath:db/migration/multitenant")
                .load()
                .migrate();

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(multitenantJdbcUrl);
        dataSource.setUsername("postgres");
        dataSource.setPassword("test");
        orderService = new MultitenantOrderService(dataSource);
    }

    @AfterEach
    void clearContext() {
        TenantContext.clear();
    }

    @Test
    void tenantCannotReadAnotherTenantsOrders() throws Exception {
        UUID tenantA = UUID.randomUUID();
        UUID tenantB = UUID.randomUUID();

        TenantContext.setTenantId(tenantA);
        UUID orderA = orderService.createOrder(new BigDecimal("25.00"));

        TenantContext.setTenantId(tenantB);
        UUID orderB = orderService.createOrder(new BigDecimal("50.00"));
        List<UUID> visibleForB = orderService.listOrderIds();

        assertEquals(1, visibleForB.size());
        assertEquals(orderB, visibleForB.get(0));
        assertTrue(!visibleForB.contains(orderA));
    }
}
