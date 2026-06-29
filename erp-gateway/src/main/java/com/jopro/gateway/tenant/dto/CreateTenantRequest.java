package com.jopro.gateway.tenant.dto;

import com.jopro.gateway.tenant.IsolationMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(description = "Request to onboard a new tenant")
public record CreateTenantRequest(
        @Schema(example = "cbe0001")
        @NotBlank
        @Size(min = 3, max = 64)
        @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "tenantKey must be alphanumeric")
        String tenantKey,

        @Schema(example = "CBE001")
        @NotBlank
        @Size(min = 2, max = 32)
        String code,

        @Schema(example = "cbe.erp.local")
        @NotBlank
        @Size(min = 3, max = 255)
        String domain,

        @Schema(example = "dedicated", allowableValues = {"dedicated", "shared"})
        IsolationMode isolationMode,

        @Schema(
                example = "[\"erp\", \"hr\", \"finance\", \"inventory\"]",
                description = "Required for dedicated tenants. Registered modules; shared tenants also use this list."
        )
        @NotEmpty(message = "At least one module is required")
        List<@NotBlank @Pattern(regexp = "^[a-z][a-z0-9_]*$") String> modules
) {
    public CreateTenantRequest {
        if (isolationMode == null) {
            isolationMode = IsolationMode.dedicated;
        }
        modules = modules.stream().map(String::toLowerCase).distinct().toList();
    }
}
