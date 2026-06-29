package com.jopro.gateway.tenant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ModuleCatalogTest {

    @Test
    void acceptsKnownModulesForDedicatedTenant() {
        assertDoesNotThrow(() -> ModuleCatalog.validateModules(
                IsolationMode.dedicated,
                List.of("erp", "hr", "inventory")
        ));
    }

    @Test
    void rejectsUnknownModule() {
        assertThrows(IllegalArgumentException.class, () -> ModuleCatalog.validateModules(
                IsolationMode.dedicated,
                List.of("erp", "billing")
        ));
    }

    @Test
    void rejectsEmptyModulesForDedicatedTenant() {
        assertThrows(IllegalArgumentException.class, () -> ModuleCatalog.validateModules(
                IsolationMode.dedicated,
                List.of()
        ));
    }
}
