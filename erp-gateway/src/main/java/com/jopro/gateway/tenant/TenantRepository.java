package com.jopro.gateway.tenant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findByTenantKey(String tenantKey);

    Optional<Tenant> findByDomain(String domain);

    List<Tenant> findByIsolationMode(IsolationMode isolationMode);

    boolean existsByTenantKey(String tenantKey);

    boolean existsByCode(String code);

    boolean existsByDomain(String domain);
}
