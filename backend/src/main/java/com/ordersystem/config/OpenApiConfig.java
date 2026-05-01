package com.ordersystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${app.public-base-url:http://127.0.0.1:8082}")
    private String publicBaseUrl;

    @Bean
    public OpenAPI orderSystemOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("OrderSystem API")
                        .description("Backend API documentation for source deployment")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("OrderSystem Team")
                                .email("support@ordersystem.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url(publicBaseUrl).description("Local API Server")
                ));
    }
}
