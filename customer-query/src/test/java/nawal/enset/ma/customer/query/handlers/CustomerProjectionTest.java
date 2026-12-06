package nawal.enset.ma.customer.query.handlers;

import static org.assertj.core.api.Assertions.assertThat;

import nawal.enset.ma.commonapi.events.customer.CustomerCreatedEvent;
import nawal.enset.ma.commonapi.events.customer.CustomerUpdatedEvent;
import nawal.enset.ma.customer.query.entity.Customer;
import nawal.enset.ma.customer.query.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(CustomerProjection.class)
class CustomerProjectionTest {

    @Autowired
    private CustomerProjection projection;

    @Autowired
    private CustomerRepository repository;

    @Test
    void handlersAreIdempotentAndUpdateTheProjection() {
        CustomerCreatedEvent created = new CustomerCreatedEvent(
                "customer-1", "Ada", "1 Main St", "ada@example.com", "555-0100");
        CustomerUpdatedEvent updated = new CustomerUpdatedEvent(
                "customer-1", "Ada Lovelace", "2 Main St", "ada@example.com", "555-0101");

        projection.on(created);
        projection.on(created);
        projection.on(updated);
        projection.on(updated);

        assertThat(repository.count()).isEqualTo(1);
        Customer customer = repository.findById("customer-1").orElseThrow();
        assertThat(customer.getName()).isEqualTo("Ada Lovelace");
        assertThat(customer.getAddress()).isEqualTo("2 Main St");
        assertThat(customer.getPhone()).isEqualTo("555-0101");
    }

    @Test
    void resetClearsTheReadModelForReplay() {
        projection.on(new CustomerCreatedEvent(
                "customer-1", "Ada", "1 Main St", "ada@example.com", "555-0100"));

        projection.reset();

        assertThat(repository.findAll()).isEmpty();
    }
}
