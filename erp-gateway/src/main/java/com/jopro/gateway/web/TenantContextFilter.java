package com.jopro.gateway.web;

import com.jopro.gateway.tenant.Tenant;
import com.jopro.gateway.tenant.TenantContext;
import com.jopro.gateway.tenant.TenantNotFoundException;
import com.jopro.gateway.tenant.TenantRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class TenantContextFilter extends OncePerRequestFilter {

    public static final String TENANT_DOMAIN_HEADER = "X-Tenant-Domain";

    private final TenantRepository tenantRepository;

    public TenantContextFilter(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (isInfrastructureRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String headerDomain = request.getHeader(TENANT_DOMAIN_HEADER);
            if (headerDomain != null && !headerDomain.isBlank()) {
                Tenant tenant = tenantRepository.findByDomain(headerDomain)
                        .orElseThrow(() -> new TenantNotFoundException(headerDomain));
                TenantContext.setTenantId(tenant.getId());
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private boolean isInfrastructureRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/swagger-ui")
                || path.startsWith("/api-docs")
                || path.startsWith("/actuator")
                || path.startsWith("/api/v1/tenants");
    }
}
