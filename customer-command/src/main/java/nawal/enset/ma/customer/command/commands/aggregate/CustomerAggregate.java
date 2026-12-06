package nawal.enset.ma.customer.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.customer.CreateCustomerCommand;
import nawal.enset.ma.commonapi.commands.customer.UpdateCustomerCommand;
import nawal.enset.ma.commonapi.events.customer.CustomerCreatedEvent;
import nawal.enset.ma.commonapi.events.customer.CustomerUpdatedEvent;
import java.util.Locale;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CustomerAggregate {

    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    public CustomerAggregate() {
    }

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        validate(command.getName(), command.getAddress(), command.getEmail(), command.getPhone());
        AggregateLifecycle.apply(new CustomerCreatedEvent(
                command.getCustomerId(),
                command.getName().trim(),
                command.getAddress().trim(),
                command.getEmail().trim().toLowerCase(Locale.ROOT),
                command.getPhone().trim()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        validate(command.getName(), command.getAddress(), command.getEmail(), command.getPhone());
        AggregateLifecycle.apply(new CustomerUpdatedEvent(
                command.getCustomerId(),
                command.getName().trim(),
                command.getAddress().trim(),
                command.getEmail().trim().toLowerCase(Locale.ROOT),
                command.getPhone().trim()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        customerId = event.customerId();
        apply(event.name(), event.address(), event.email(), event.phone());
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        apply(event.name(), event.address(), event.email(), event.phone());
    }

    private void apply(String updatedName, String updatedAddress, String updatedEmail, String updatedPhone) {
        name = updatedName;
        address = updatedAddress;
        email = updatedEmail;
        phone = updatedPhone;
    }

    private void validate(String candidateName, String candidateAddress, String candidateEmail, String candidatePhone) {
        if (isBlank(candidateName) || isBlank(candidateAddress) || isBlank(candidateEmail) || isBlank(candidatePhone)) {
            throw new InvalidCustomerException("Name, address, email and phone are required.");
        }
        if (!candidateEmail.contains("@")) {
            throw new InvalidCustomerException("Email must be a valid email address.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
