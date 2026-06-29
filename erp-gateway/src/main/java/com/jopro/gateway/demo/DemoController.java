package com.jopro.gateway.demo;

import com.jopro.gateway.multitenant.MultitenantOrderService;
import com.jopro.gateway.routing.TenantDatabaseRouter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/demo")
@Tag(name = "Demo", description = "POC endpoints for DB routing and shared-mode RLS")
public class DemoController {

    private final TenantDatabaseRouter tenantDatabaseRouter;
    private final MultitenantOrderService multitenantOrderService;

    public DemoController(
            TenantDatabaseRouter tenantDatabaseRouter,
            MultitenantOrderService multitenantOrderService
    ) {
        this.tenantDatabaseRouter = tenantDatabaseRouter;
        this.multitenantOrderService = multitenantOrderService;
    }

    @GetMapping("/{tenantKey}/{module}/db-health")
    @Operation(summary = "Probe module database connectivity for a tenant")
    public Map<String, Object> moduleDbHealth(
            @PathVariable String tenantKey,
            @PathVariable String module
    ) {
        return tenantDatabaseRouter.probeModuleDatabase(tenantKey, module);
    }

    @GetMapping("/{tenantKey}/shared-db-health")
    @Operation(summary = "Probe intra-tenant shared database (dedicated mode only)")
    public Map<String, Object> sharedDbHealth(@PathVariable String tenantKey) {
        return tenantDatabaseRouter.probeTenantSharedDatabase(tenantKey);
    }

    @PostMapping("/orders")
    @Operation(summary = "Create order in multitenant_shared (requires X-Tenant-Domain header)")
    public Map<String, UUID> createOrder(@RequestParam(defaultValue = "10.00") BigDecimal amount) throws Exception {
        return Map.of("orderId", multitenantOrderService.createOrder(amount));
    }

    @GetMapping("/orders")
    @Operation(summary = "List visible orders for current tenant (RLS-enforced)")
    public List<UUID> listOrders() throws Exception {
        return multitenantOrderService.listOrderIds();
    }
}
