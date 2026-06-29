package com.jopro.gateway.tenant;

import com.jopro.gateway.tenant.dto.CreateTenantRequest;
import com.jopro.gateway.tenant.dto.TenantResponse;
import com.jopro.gateway.tenant.IsolationMode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tenants")
@Tag(name = "Tenants", description = "Create and query tenants (Terraform runs on create for dedicated mode)")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create tenant", description = "Registers tenant in erp_gateway and runs Terraform to provision databases.")
    public TenantResponse createTenant(@Valid @RequestBody CreateTenantRequest request) {
        return tenantService.createTenant(request);
    }

    @GetMapping
    @Operation(summary = "List tenants", description = "Optional filter by isolationMode (dedicated or shared).")
    public List<TenantResponse> listTenants(@RequestParam Optional<IsolationMode> isolationMode) {
        return tenantService.listTenants(isolationMode);
    }

    @GetMapping("/{tenantKey}")
    @Operation(summary = "Get tenant by key")
    public TenantResponse getTenant(@PathVariable String tenantKey) {
        return tenantService.getTenant(tenantKey);
    }
}
