package com.jopro.gateway.tenant.dto;

import com.jopro.gateway.tenant.IsolationMode;
import com.jopro.gateway.tenant.Tenant;
import com.jopro.gateway.tenant.TenantStatus;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record TenantResponse(
        UUID id,
        String tenantKey,
        String code,
        String domain,
        IsolationMode isolationMode,
        TenantStatus status,
        List<String> modules,
        Map<String, String> moduleDatabases,
        String tenantSharedDb,
        String multitenantDb,
        String schemaName,
        String dbHost,
        int dbPort,
        String storageBucket,
        String storagePrefix,
        String storageRegion,
        String storageEndpoint
) {

    public static TenantResponse from(Tenant tenant) {
        return new TenantResponse(
                tenant.getId(),
                tenant.getTenantKey(),
                tenant.getCode(),
                tenant.getDomain(),
                tenant.getIsolationMode(),
                tenant.getStatus(),
                tenant.getModules(),
                tenant.getModuleDatabases(),
                tenant.getTenantSharedDb(),
                tenant.getMultitenantDb(),
                tenant.getSchemaName(),
                tenant.getDbHost(),
                tenant.getDbPort(),
                tenant.getStorageBucket(),
                tenant.getStoragePrefix(),
                tenant.getStorageRegion(),
                tenant.getStorageEndpoint()
        );
    }
}
