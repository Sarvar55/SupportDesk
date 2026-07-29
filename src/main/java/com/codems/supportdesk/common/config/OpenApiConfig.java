package com.codems.supportdesk.common.config;

import com.codems.supportdesk.common.constants.ApplicationConstants;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI supportDeskOpenApi() {
        return new OpenAPI()
                .info(new Info().title("SupportDesk API").version(ApplicationConstants.DEFAULT_API_VERSION)
                        .description("Hexagonal architecture ticket management API"))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }

    @Bean
    OperationCustomizer apiVersionHeader() {
        return (operation, handlerMethod) -> {
            operation.addParametersItem(new HeaderParameter()
                    .name(ApplicationConstants.API_VERSION_HEADER)
                    .required(false)
                    .description("Semantic API version; defaults to " + ApplicationConstants.DEFAULT_API_VERSION)
                    .example(ApplicationConstants.DEFAULT_API_VERSION));
            return operation;
        };
    }
}
