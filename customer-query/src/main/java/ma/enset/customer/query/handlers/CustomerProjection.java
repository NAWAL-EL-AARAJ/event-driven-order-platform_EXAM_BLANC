package ma.enset.customer.query.handlers;

import ma.enset.commonapi.events.customer.CustomerCreatedEvent;
import ma.enset.commonapi.events.customer.CustomerUpdatedEvent;
import ma.enset.customer.query.entity.Customer;
import ma.enset.customer.query.repository.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class CustomerProjection {

    private final CustomerRepository repository;

    public CustomerProjection(CustomerRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        upsert(event.customerId(), event.name(), event.address(), event.email(), event.phone());
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        upsert(event.customerId(), event.name(), event.address(), event.email(), event.phone());
    }

    @ResetHandler
    public void reset() {
        repository.deleteAllInBatch();
    }

    private void upsert(String id, String name, String address, String email, String phone) {
        Customer customer = repository.findById(id)
                .orElseGet(() -> Customer.builder().id(id).build())
                .toBuilder()
                .id(id)
                .name(name)
                .address(address)
                .email(email)
                .phone(phone)
                .build();
        repository.save(customer);
    }
}
