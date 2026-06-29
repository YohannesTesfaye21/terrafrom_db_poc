package com.jopro.gateway.tenant;

import java.util.Set;

public final class ModuleCatalog {

    public static final Set<String> ALLOWED_MODULES = Set.of(
            "erp",
            "hr",
            "finance",
            "financial",
            "inventory"
    );

    private ModuleCatalog() {
    }

    public static void validateModules(IsolationMode isolationMode, java.util.List<String> modules) {
        if (isolationMode == IsolationMode.dedicated && (modules == null || modules.isEmpty())) {
            throw new IllegalArgumentException("Dedicated tenants require at least one module");
        }

        for (String module : modules) {
            if (!ALLOWED_MODULES.contains(module.toLowerCase())) {
                throw new IllegalArgumentException("Unknown module: " + module);
            }
        }
    }
}
