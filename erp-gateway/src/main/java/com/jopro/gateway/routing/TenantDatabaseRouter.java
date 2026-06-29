package com.jopro.gateway.routing;

import com.jopro.gateway.tenant.IsolationMode;
import com.jopro.gateway.tenant.Tenant;
import com.jopro.gateway.tenant.TenantNotFoundException;
import com.jopro.gateway.tenant.TenantRepository;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TenantDatabaseRouter {

    private final TenantRepository tenantRepository;
    private final String jdbcUsername;
    private final String jdbcPassword;

    public TenantDatabaseRouter(
            TenantRepository tenantRepository,
            @Value("${spring.datasource.username}") String jdbcUsername,
            @Value("${spring.datasource.password}") String jdbcPassword
    ) {
        this.tenantRepository = tenantRepository;
        this.jdbcUsername = jdbcUsername;
        this.jdbcPassword = jdbcPassword;
    }

    public Map<String, Object> probeModuleDatabase(String tenantKey, String module) {
        Tenant tenant = tenantRepository.findByTenantKey(tenantKey.toLowerCase())
                .orElseThrow(() -> new TenantNotFoundException(tenantKey));

        String databaseName = resolveDatabaseName(tenant, module.toLowerCase());
        String jdbcUrl = "jdbc:postgresql://%s:%d/%s".formatted(
                tenant.getDbHost(),
                tenant.getDbPort(),
                databaseName
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenantKey", tenant.getTenantKey());
        result.put("module", module.toLowerCase());
        result.put("isolationMode", tenant.getIsolationMode().name());
        result.put("database", databaseName);
        result.put("jdbcUrl", jdbcUrl);

        try (Connection connection = DriverManager.getConnection(jdbcUrl, jdbcUsername, jdbcPassword);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT current_database()")) {
            resultSet.next();
            result.put("currentDatabase", resultSet.getString(1));
            result.put("reachable", true);
        } catch (Exception ex) {
            result.put("reachable", false);
            result.put("error", ex.getMessage());
        }

        return result;
    }

    public Map<String, Object> probeTenantSharedDatabase(String tenantKey) {
        Tenant tenant = tenantRepository.findByTenantKey(tenantKey.toLowerCase())
                .orElseThrow(() -> new TenantNotFoundException(tenantKey));

        if (tenant.getIsolationMode() != IsolationMode.dedicated || tenant.getTenantSharedDb() == null) {
            throw new IllegalArgumentException("Tenant has no dedicated shared database: " + tenantKey);
        }

        return probeDatabase(tenant, tenant.getTenantSharedDb(), "tenantShared");
    }

    private String resolveDatabaseName(Tenant tenant, String module) {
        if (tenant.getModuleDatabases() == null || !tenant.getModuleDatabases().containsKey(module)) {
            throw new IllegalArgumentException("Module not registered for tenant: " + module);
        }
        return tenant.getModuleDatabases().get(module);
    }

    private Map<String, Object> probeDatabase(Tenant tenant, String databaseName, String label) {
        String jdbcUrl = "jdbc:postgresql://%s:%d/%s".formatted(
                tenant.getDbHost(),
                tenant.getDbPort(),
                databaseName
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenantKey", tenant.getTenantKey());
        result.put("label", label);
        result.put("database", databaseName);
        result.put("jdbcUrl", jdbcUrl);

        try (Connection connection = DriverManager.getConnection(jdbcUrl, jdbcUsername, jdbcPassword);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT current_database()")) {
            resultSet.next();
            result.put("currentDatabase", resultSet.getString(1));
            result.put("reachable", true);
        } catch (Exception ex) {
            result.put("reachable", false);
            result.put("error", ex.getMessage());
        }

        return result;
    }
}
