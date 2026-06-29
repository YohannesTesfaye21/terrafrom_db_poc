package com.jopro.gateway.provisioning;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jopro.gateway.config.TerraformProperties;
import com.jopro.gateway.tenant.IsolationMode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class TerraformProvisioner {

    private final TerraformProperties properties;
    private final ObjectMapper objectMapper;

    public TerraformProvisioner(TerraformProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public RegistryHint provisionTenant(
            String tenantKey,
            String code,
            String domain,
            IsolationMode isolationMode,
            List<String> modules
    ) throws IOException, InterruptedException {
        Path tenantsJson = Path.of(properties.tenantsJson());
        mergeTenant(tenantsJson, tenantKey, code, domain, isolationMode, modules);

        Path envDir = Path.of(properties.envDir());
        runTerraform(envDir, List.of("init", "-input=false"));
        runTerraform(envDir, List.of("apply", "-auto-approve", "-input=false"));

        return readRegistryHint(envDir, tenantKey);
    }

    private void mergeTenant(
            Path tenantsJson,
            String tenantKey,
            String code,
            String domain,
            IsolationMode isolationMode,
            List<String> modules
    ) throws IOException {
        ObjectNode root;
        if (Files.exists(tenantsJson)) {
            root = (ObjectNode) objectMapper.readTree(Files.readString(tenantsJson));
        } else {
            root = objectMapper.createObjectNode();
        }

        ObjectNode tenants = root.withObject("tenants");
        ObjectNode tenant = objectMapper.createObjectNode();
        tenant.put("code", code);
        tenant.put("domain", domain);
        tenant.put("isolation_mode", isolationMode.name());

        ArrayNode modulesNode = objectMapper.createArrayNode();
        for (String module : modules) {
            modulesNode.add(module.toLowerCase());
        }
        tenant.set("modules", modulesNode);

        tenants.set(tenantKey.toLowerCase(), tenant);
        Files.createDirectories(tenantsJson.getParent());
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(tenantsJson.toFile(), root);
    }

    private RegistryHint readRegistryHint(Path envDir, String tenantKey) throws IOException, InterruptedException {
        ProcessResult result = runTerraform(envDir, List.of("output", "-json", "tenant_registry_hints"));
        JsonNode hints = objectMapper.readTree(result.stdout());
        JsonNode tenantHint = hints.get(tenantKey.toLowerCase());
        if (tenantHint == null || tenantHint.isNull()) {
            throw new IllegalStateException("Terraform output missing tenant: " + tenantKey);
        }

        List<String> modules = new ArrayList<>();
        if (tenantHint.has("modules") && tenantHint.get("modules").isArray()) {
            tenantHint.get("modules").forEach(node -> modules.add(node.asText()));
        }

        Map<String, String> moduleDatabases = new HashMap<>();
        if (tenantHint.has("module_databases") && tenantHint.get("module_databases").isObject()) {
            tenantHint.get("module_databases").fields().forEachRemaining(entry ->
                    moduleDatabases.put(entry.getKey(), entry.getValue().asText()));
        }

        return new RegistryHint(
                tenantHint.path("tenant_key").asText(),
                tenantHint.path("code").asText(),
                tenantHint.path("domain").asText(),
                tenantHint.path("isolation_mode").asText(),
                modules,
                moduleDatabases,
                tenantHint.path("tenant_shared_db").isNull() ? null : tenantHint.path("tenant_shared_db").asText(),
                tenantHint.path("multitenant_db").isNull() ? null : tenantHint.path("multitenant_db").asText(),
                tenantHint.path("schema_name").isNull() ? null : tenantHint.path("schema_name").asText(),
                tenantHint.path("db_host").asText(),
                tenantHint.path("db_port").asInt(),
                tenantHint.path("storage_bucket").isNull() ? null : tenantHint.path("storage_bucket").asText(),
                tenantHint.path("storage_prefix").isNull() ? null : tenantHint.path("storage_prefix").asText(),
                tenantHint.path("storage_region").isNull() ? null : tenantHint.path("storage_region").asText(),
                tenantHint.path("storage_endpoint").isNull() ? null : tenantHint.path("storage_endpoint").asText()
        );
    }

    private ProcessResult runTerraform(Path envDir, List<String> args)
            throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add("terraform");
        command.addAll(args);

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(envDir.toFile());
        builder.environment().putAll(terraformEnvironment());

        Process process = builder.start();
        String stdout = new String(process.getInputStream().readAllBytes());
        String stderr = new String(process.getErrorStream().readAllBytes());
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new IllegalStateException(
                    "terraform " + String.join(" ", args) + " failed:\n" + stderr + stdout
            );
        }

        return new ProcessResult(stdout, stderr);
    }

    private Map<String, String> terraformEnvironment() {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("AWS_ACCESS_KEY_ID", properties.awsAccessKeyId());
        env.put("AWS_SECRET_ACCESS_KEY", properties.awsSecretAccessKey());
        env.put("AWS_DEFAULT_REGION", properties.awsRegion());
        env.put("AWS_ENDPOINT_URL", properties.awsEndpointUrl());
        return env;
    }

    private record ProcessResult(String stdout, String stderr) {
    }
}
