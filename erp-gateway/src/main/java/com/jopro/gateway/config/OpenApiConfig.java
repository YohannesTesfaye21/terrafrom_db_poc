package com.jopro.gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI erpGatewayOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ERP Gateway API")
                        .description("Tenant onboarding API. POST /tenants triggers Terraform for dedicated databases.")
                        .version("v1"));
    }
}
