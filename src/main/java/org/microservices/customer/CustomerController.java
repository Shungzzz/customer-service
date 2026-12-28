package org.microservices.customer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.microservices.customer.model.Customer;
import org.microservices.customer.model.CustomerStatusSummary;
import org.microservices.customer.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@Tag(
        name = "Customers",
        description = "Customer retrieval and data quality operations"
)
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(
            summary = "Retrieve a customer by ID",
            operationId = "getCustomerById"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Customer found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = Customer.class
                    )
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "ID cannot be converted to a numeric value",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(type = "object")
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Customer not found; empty response body",
            content = @Content
    )

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomer(
            @Parameter(
                    description = "Unique customer ID",
                    example = "3",
                    required = true
            )
            @PathVariable("id") Long id){

        return customerService.getCustomerById(id).map(ResponseEntity::ok)
                .orElseGet(()-> ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Search or list customers",
            operationId = "searchCustomers",
            description = """
                        Returns up to 50 customers ordered by customer ID.
                        Status and partial email filters are optional.
                        When both filters are supplied, both must match.
                        No matching records produces an empty array.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Matching customer records",
            content = @Content(
                    mediaType = "application/json",
                    array = @ArraySchema(
                            schema = @Schema(
                                    implementation = Customer.class
                            )
                    )
            )
    )

    @GetMapping
    public ResponseEntity<List<Customer>> searchCustomers(
            @Parameter(
                    description = "Optional stored customer status",
                    example = "ACTIVE"
            )
            @RequestParam(name = "status", required = false)
            String status,

            @Parameter(
                    description = "Optional partial email or domain",
                    example = "example.com"
            )
            @RequestParam(name = "email", required = false)
            String email){

        List<Customer> customers= customerService.searchCustomers(status, email);

        return ResponseEntity.ok(customers);
    }

    @Operation(
            summary = "Retrieve customer status counts",
            operationId = "getCustomerStatusSummary",
            description = "Groups customer records by their stored status."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Customer counts grouped by status",
            content = @Content(
                    mediaType = "application/json",
                    array = @ArraySchema(
                            schema = @Schema(
                                    implementation = CustomerStatusSummary.class
                            )
                    )
            )
    )
    @GetMapping("/status-summary")
    public List<CustomerStatusSummary> getCustomerStatusSummary(){
        return customerService.getCustomerStatusSummary();
    }

    @Operation(
            summary = "Retrieve customers requiring attention",
            operationId = "getAttentionCandidates",
            description = """
                        Returns customers with missing or blank email,
                        missing or blank status, missing updated timestamp, or
                        an updated timestamp older than the specified number of days.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Customer attention candidates",
            content = @Content(
                    mediaType = "application/json",
                    array = @ArraySchema(
                            schema = @Schema(
                                    implementation = Customer.class
                            )
                    )
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = """
                        Missing or invalid staleAfterDays parameter.
                        Non positive values return an empty response body.
                        Other parameter errors are handled by Spring.
                    """,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(type = "object")
            )
    )
    @GetMapping("/attention-candidates")
    public ResponseEntity<List<Customer>> getAttentionCandidates(
            @Parameter(
                    description = "Number of days used to determine stale data",
                    name = "staleAfterDays",
                    required = true,
                    schema = @Schema(
                            type = "integer",
                            minimum = "1",
                            example = "90"
                    )
            )
            @RequestParam(name = "staleAfterDays")
            int staleAfterDays){
        if (staleAfterDays <= 0){
            return ResponseEntity.badRequest().build();
        }

        List<Customer> customers= customerService.getAttentionCandidates(staleAfterDays);

        return  ResponseEntity.ok(customers);
    }
}
