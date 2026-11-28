package org.microservices.customer.service;

import org.microservices.customer.model.Customer;
import org.microservices.customer.model.CustomerStatusSummary;
import org.microservices.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Optional<Customer> getCustomerById(Long id){
        return customerRepository.findById(id);
    }

    public List<Customer> searchCustomers(String status, String email){
        return customerRepository.search(status,email);
    }

    public List<CustomerStatusSummary> getCustomerStatusSummary(){
        return customerRepository.getSummaryStatus();
    }

    public List<Customer> getAttentionCandidates(int staleAfterDays) {
        return customerRepository.findAttentionCandidates(staleAfterDays);
    }
}
