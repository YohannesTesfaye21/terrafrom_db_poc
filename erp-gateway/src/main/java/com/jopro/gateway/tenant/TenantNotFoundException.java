package com.jopro.gateway.tenant;

public class TenantNotFoundException extends RuntimeException {

    public TenantNotFoundException(String tenantKey) {
        super("Tenant not found: " + tenantKey);
    }
}
