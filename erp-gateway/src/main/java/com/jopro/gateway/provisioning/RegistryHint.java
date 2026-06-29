package com.jopro.gateway.provisioning;

import java.util.List;
import java.util.Map;

public record RegistryHint(
        String tenantKey,
        String code,
        String domain,
        String isolationMode,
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
}
