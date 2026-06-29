package com.jopro.gateway.tenant;

import com.jopro.gateway.provisioning.RegistryHint;
import com.jopro.gateway.provisioning.TerraformProvisioner;
import com.jopro.gateway.tenant.dto.CreateTenantRequest;
import com.jopro.gateway.tenant.dto.TenantResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final TerraformProvisioner terraformProvisioner;
    private final String defaultDbHost;
    private final int defaultDbPort;

    public TenantService(
            TenantRepository tenantRepository,
            TerraformProvisioner terraformProvisioner,
            @Value("${app.database.host}") String defaultDbHost,
            @Value("${app.database.port}") int defaultDbPort
    ) {
        this.tenantRepository = tenantRepository;
        this.terraformProvisioner = terraformProvisioner;
        this.defaultDbHost = defaultDbHost;
        this.defaultDbPort = defaultDbPort;
    }

    @Transactional
    public TenantResponse createTenant(CreateTenantRequest request) {
        String tenantKey = request.tenantKey().toLowerCase();
        List<String> modules = request.modules();

        ModuleCatalog.validateModules(request.isolationMode(), modules);

        if (tenantRepository.existsByTenantKey(tenantKey)) {
            throw new TenantConflictException("Tenant key already exists: " + tenantKey);
        }
        if (tenantRepository.existsByCode(request.code())) {
            throw new TenantConflictException("Tenant code already exists: " + request.code());
        }
        if (tenantRepository.existsByDomain(request.domain())) {
            throw new TenantConflictException("Tenant domain already exists: " + request.domain());
        }

        Tenant tenant = new Tenant();
        tenant.setTenantKey(tenantKey);
        tenant.setCode(request.code());
        tenant.setDomain(request.domain());
        tenant.setIsolationMode(request.isolationMode());
        tenant.setStatus(TenantStatus.provisioning);
        tenant.setModules(modules);
        tenant.setDbHost(defaultDbHost);
        tenant.setDbPort(defaultDbPort);
        tenantRepository.save(tenant);

        try {
            RegistryHint hint = terraformProvisioner.provisionTenant(
                    tenantKey,
                    request.code(),
                    request.domain(),
                    request.isolationMode(),
                    modules
            );

            tenant.setModules(hint.modules());
            tenant.setModuleDatabases(hint.moduleDatabases());
            tenant.setTenantSharedDb(hint.tenantSharedDb());
            tenant.setMultitenantDb(hint.multitenantDb());
            tenant.setSchemaName(hint.schemaName());
            tenant.setDbHost(hint.dbHost());
            tenant.setDbPort(hint.dbPort());
            tenant.setStorageBucket(hint.storageBucket());
            tenant.setStoragePrefix(hint.storagePrefix());
            tenant.setStorageRegion(hint.storageRegion());
            tenant.setStorageEndpoint(hint.storageEndpoint());

            tenant.setStatus(TenantStatus.active);
            tenantRepository.save(tenant);
            return TenantResponse.from(tenant);
        } catch (Exception ex) {
            tenant.setStatus(TenantStatus.suspended);
            tenantRepository.save(tenant);
            throw new TenantProvisioningException("Terraform provisioning failed for " + tenantKey, ex);
        }
    }

    @Transactional(readOnly = true)
    public TenantResponse getTenant(String tenantKey) {
        Tenant tenant = tenantRepository.findByTenantKey(tenantKey.toLowerCase())
                .orElseThrow(() -> new TenantNotFoundException(tenantKey));
        return TenantResponse.from(tenant);
    }

    @Transactional(readOnly = true)
    public List<TenantResponse> listTenants(Optional<IsolationMode> isolationMode) {
        List<Tenant> tenants = isolationMode
                .map(tenantRepository::findByIsolationMode)
                .orElseGet(tenantRepository::findAll);
        return tenants.stream().map(TenantResponse::from).toList();
    }
}
