package org.microservices.customer.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Customer Service API",
                version = "1.0.0",
                description = """
                            REST API for customer retrieval, customer searches,
                            status summaries and identification of customers requiring
                            attention.
                        """
        )
)

public class OpenApiConfig {
}
