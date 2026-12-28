package org.microservices.customer;

import org.junit.jupiter.api.Test;
import org.microservices.customer.model.Customer;
import org.microservices.customer.model.CustomerStatusSummary;
import org.microservices.customer.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        classes = CustomerServiceApplication.class,
        properties = {
                "spring.autoconfigure.exclude="
                + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",

                "spring.sql.init.mode=never"
        }
)
@AutoConfigureMockMvc
class CustomerApiContractTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CustomerRepository repository;

    private static final Customer CUSTOMER=
            new Customer(
                    3L,
                    "Avery",
                    "Morgan",
                    "avery@example.com",
                    "ACTIVE",
                    LocalDateTime.of(
                            2026,12, 15, 9, 30
                    )
            );

    @Test
    void shouldDocumentCustomerEndpointsAndSchemas() throws Exception{

        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.info.title").value("Customer Service API - INVALID")
                )
                .andExpect(
                        jsonPath("$.paths['/customers'].get").exists()
                )
                .andExpect(
                        jsonPath("$.paths['/customers/{id}'].get").exists()
                )
                .andExpect(
                        jsonPath("$.paths['/customers/status-summary'].get").exists()
                )
                .andExpect(
                        jsonPath("$.paths['/customers/attention-candidates'].get").exists()
                )
                .andExpect(
                        jsonPath("$.components.schemas.Customer.properties.customerId").exists()
                )
                .andExpect(
                        jsonPath("$.components.schemas.Customer.properties.email").exists()
                )
                .andExpect(
                        jsonPath("$.components.schemas.Customer.properties.updatedAt").exists()
                )
                .andExpect(
                        jsonPath("$.components.schemas.CustomerStatusSummary.properties.customerCount").exists()
                )
                .andExpect(
                        jsonPath("$.paths['/customers'].get.responses['200']"
                                        +".content['application/json'].schema.type").value("array")
                )
                .andExpect(
                        jsonPath("$.paths['/customers'].get.responses['200']"
                                +".content['application/json'].schema.items['$ref']")
                                .value("#/components/schemas/Customer")
                );
    }

    @Test
    void shouldDocumentParametersAndErrorResponses() throws Exception{

        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.paths['/customers/{id}'].get"
                                        + ".parameters[?(@.name == 'id'"
                                        + " && @.in == 'path'"
                                        + " && @.required == true)]")
                                .isNotEmpty()
                )
                .andExpect(
                        jsonPath("$.paths['/customers'].get"
                                +".parameters[?(@.name == 'status'" +
                                " && @.in == 'query')]")
                                .isNotEmpty()
                )
                .andExpect(
                        jsonPath("$.paths['/customers'].get"
                                +".parameters[?(@.name == 'email'" +
                                " && @.in == 'query')]")
                                .isNotEmpty()
                )
                .andExpect(
                        jsonPath("$.paths['/customers/{id}'].get.responses['400']").exists()
                )
                .andExpect(
                        jsonPath("$.paths['/customers/{id}'].get.responses['404']").exists()
                )
                .andExpect(
                        jsonPath("$.paths['/customers/attention-candidates'].get"
                                +".parameters[?(@.name == 'staleAfterDays'" +
                                " && @.required == true)]")
                                .isNotEmpty()
                )
                .andExpect(
                        jsonPath("$.paths['/customers/attention-candidates'].get.responses['400']").exists()
                );
    }

    @Test
    void shouldReturnCustomerOrNotFound() throws Exception{

        when(repository.findById(3L))
                .thenReturn(Optional.of(CUSTOMER));
        when(repository.findById(999999L))
                .thenReturn(Optional.empty());

        mvc.perform(get("/customers/3"))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.customerId").value(3)
                )
                .andExpect(
                        jsonPath("$.firstName").value("Avery")
                )
                .andExpect(
                        jsonPath("$.status").value("ACTIVE")
                );

        mvc.perform(get("/customers/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));

        mvc.perform(get("/customers/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnMatchingCustomersOrEmptyArray() throws Exception{

        when(repository.search(
                "ACTIVE", "example.com"
        )).thenReturn(List.of(CUSTOMER));

        when(repository.search(
                null, "missing.example"
        )).thenReturn(List.of());

        mvc.perform(
                get("/customers")
                        .param("status", "ACTIVE")
                        .param("email", "example.com")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].customerId").value(3)
                );

        mvc.perform(
                get("/customers")
                        .param("email", "missing.example")
        )
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(repository).search("ACTIVE", "example.com");
    }

    @Test
    void shouldReturnCustomerStatusSummary() throws Exception{

        when(repository.getSummaryStatus())
                .thenReturn(List.of(
                        new CustomerStatusSummary(
                                "ACTIVE", 4L
                        )
                ));

        mvc.perform(get("/customers/status-summary"))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$[0].status").value("ACTIVE")
                )
                .andExpect(
                        jsonPath("$[0].customerCount").value(4)
                );
    }

    @Test
    void shouldValidateAttentionCandidateParameters() throws Exception{

        when(repository.findAttentionCandidates(90))
                .thenReturn(List.of(CUSTOMER));

        mvc.perform(
                get("/customers/attention-candidates")
                        .param("staleAfterDays", "90")
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$[0].customerId").value(3)
                );

        mvc.perform(
                get("/customers/attention-candidates")
                        .param("staleAfterDays", "0")
        )
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        mvc.perform(get("/customers/attention-candidates"))
                .andExpect(status().isBadRequest());

        mvc.perform(
                get("/customers/attention-candidates")
                        .param("staleAfterDays", "abc")
        )
                .andExpect(status().isBadRequest());

        verify(repository, never()).findAttentionCandidates(0);
    }

    @Test
    void shouldExposeSwaggerUi() throws Exception{

        mvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk());
    }
}
