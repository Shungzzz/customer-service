package org.microservices.customer;

import org.microservices.customer.model.Customer;
import org.microservices.customer.model.CustomerStatusSummary;
import org.microservices.customer.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable Long id){

        return customerService.getCustomerById(id).map(ResponseEntity::ok)
                .orElseGet(()-> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Customer>> searchCustomers(
            @RequestParam(name = "status", required = false)
            String status,

            @RequestParam(name = "email", required = false)
            String email){

        List<Customer> customers= customerService.searchCustomers(status, email);

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/status-summary")
    public List<CustomerStatusSummary> getCustomerStatusSummary(){
        return customerService.getCustomerStatusSummary();
    }

    @GetMapping("/attention-candidates")
    public ResponseEntity<List<Customer>> getAttentionCandidates(
            @RequestParam int staleAfterDays){
        if (staleAfterDays <= 0){
            return ResponseEntity.badRequest().build();
        }

        List<Customer> customers= customerService.getAttentionCandidates(staleAfterDays);

        return  ResponseEntity.ok(customers);
    }
}
