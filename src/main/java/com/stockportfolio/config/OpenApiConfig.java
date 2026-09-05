package com.stockportfolio.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3.0 documentation configuration.
 * <p>
 * Configures the interactive API explorer at {@code /swagger-ui.html} with:
 * <ul>
 *   <li>API metadata (title, description, version, license).</li>
 *   <li>Global JWT Bearer Authentication scheme (Authorize button in UI).</li>
 * </ul>
 * </p>
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    /**
     * Builds and registers the OpenAPI definition bean.
     *
     * @return {@link OpenAPI} specification bean
     */
    @Bean
    public OpenAPI stockPortfolioOpenAPI() {
        /*
         * Defines OpenAPI spec with Bearer JWT security scheme in the components section
         */
        return new OpenAPI()
                .info(new Info()
                        .title("Stock Portfolio Alerts and Monitoring System API")
                        .description("REST API documentation for Real-Time Stock Portfolio Alerts & Monitoring System with JWT Auth, WebSockets, and Master Stock Ticker.")
                        .version("v1.0.0")
                        .contact(new Contact().name("Support Team").email("support@stockportfolio.com"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                         .name(SECURITY_SCHEME_NAME)
                                         .type(SecurityScheme.Type.HTTP)
                                         .scheme("bearer")
                                         .bearerFormat("JWT")
                                         .description("Enter your JWT Bearer token")));
    }
}
