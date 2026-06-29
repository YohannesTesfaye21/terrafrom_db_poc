package com.jopro.gateway.tenant;

public class TenantConflictException extends RuntimeException {

    public TenantConflictException(String message) {
        super(message);
    }
}
