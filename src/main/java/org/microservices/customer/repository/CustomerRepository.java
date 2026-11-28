package org.microservices.customer.repository;

import org.microservices.customer.model.Customer;
import org.microservices.customer.model.CustomerStatusSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Customer> findById(Long id){

        String sql= """
                    SELECT customer_id, first_name,
                            last_name, email, stats,
                            updated_at
                    FROM customers
                    WHERE customer_id= ?
                """;

        List<Customer> customers= jdbcTemplate.query(
                sql,
                this::mapCustomer,
                id
        );

        return customers.stream().findFirst();
    }

    public List<Customer> search(String status, String email){

        StringBuilder sql= new StringBuilder("""
                    SELECT customer_id, first_name, last_name,
                            email, stats, updated_at
                    FROM customers
                    WHERE 1=1
                """);

        List<Object> parameters= new ArrayList<>();

        if (status != null && !status.isBlank()){
            sql.append(" AND stats = ?");
            parameters.add(status.trim());
        }

        if (email != null && !email.isBlank()){
            sql.append(" AND email LIKE ?");
            parameters.add("%" + email.trim() + "%");
        }

        sql.append(" ORDER BY customer_id LIMIT 50");

        return jdbcTemplate.query(
                sql.toString(),
                this::mapCustomer,
                parameters.toArray()
        );
    }

    public List<Customer> findAttentionCandidates(int staleAfterDays) {

        LocalDateTime cutoff= LocalDateTime.now().minusDays(staleAfterDays);

        String sql= """
                    SELECT customer_id, first_name, last_name,
                            email, stats, updated_at
                    FROM customers
                    WHERE email IS NULL
                        OR TRIM(email)= ''
                        OR stats IS NULL
                        OR TRIM(stats)= ''
                        OR updated_at IS NULL
                        OR updated_at < ?
                    ORDER BY customer_id
                """;

        return jdbcTemplate.query(
                sql,
                this::mapCustomer,
                cutoff
        );
    }

    public List<CustomerStatusSummary> getSummaryStatus(){

        String sql= """
                SELECT
                    stats,
                    COUNT(*) AS customer_count
                FROM customers
                GROUP BY stats
                ORDER BY stats
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNum) ->
                        new CustomerStatusSummary(
                                resultSet.getString("stats"),
                                resultSet.getLong("customer_count")
                        )
        );
    }

    private Customer mapCustomer(ResultSet rs, int rowNum) throws SQLException {

        Timestamp updatedAt= rs.getTimestamp("updated_at");

                return new Customer(
                        rs.getLong("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("stats"),
                        updatedAt != null ? updatedAt.toLocalDateTime():null
                );
    }
}
