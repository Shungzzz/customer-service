package org.microservices.customer.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Customer information returned by the Customer Service")
public record Customer(
        @Schema(
                description = "Unique customer identifier",
                example = "3"
        )
        Long customerId,

        @Schema(example = "Avery")
        String firstName,
        @Schema(example = "Morgan")
        String lastName,
        @Schema(
                description = "Email address, which may be missing",
                example = "avery@example.com",
                nullable = true
        )
        String email,
        @Schema(
                description = "Stored customer status, which may be missing",
                example = "ACTIVE",
                nullable = true
        )
        String status,
        @Schema(
                description = "Last update in local date-time format without an offset",
                type = "string",
                format = "local-date-time",
                example = "2026-12-15T09:30:00",
                nullable = true
        )
        LocalDateTime updatedAt
) {
}
