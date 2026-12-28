package org.microservices.customer.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Number of customers grouped by stored status")
public record CustomerStatusSummary(

        @Schema(
                example = "ACTIVE",
                nullable = true
        )
        String status,

        @Schema(
                description = "Number of customers in this group",
                example = "4",
                minimum = "0"
        )
        long customerCount
) {
}
