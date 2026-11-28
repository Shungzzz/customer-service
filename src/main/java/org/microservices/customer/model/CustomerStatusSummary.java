package org.microservices.customer.model;

public record CustomerStatusSummary(
        String status,
        long customerCount
) {
}
