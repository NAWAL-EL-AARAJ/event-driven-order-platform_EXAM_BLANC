package nawal.enset.ma.customer.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.customer.CreateCustomerCommand;
import nawal.enset.ma.commonapi.commands.customer.UpdateCustomerCommand;
import nawal.enset.ma.commonapi.events.customer.CustomerCreatedEvent;
import nawal.enset.ma.commonapi.events.customer.CustomerUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerAggregateTest {

    private AggregateTestFixture<CustomerAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(CustomerAggregate.class);
    }

    @Test
    void createsCustomerAndNormalizesFields() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("customer-1", " Ada ", " 1 Main St ", " ADA@EXAMPLE.COM ", " 555-0100 "))
                .expectEvents(new CustomerCreatedEvent(
                        "customer-1", "Ada", "1 Main St", "ada@example.com", "555-0100"))
                .expectSuccessfulHandlerExecution();
    }

    @Test
    void updatesCustomer() {
        fixture.given(new CustomerCreatedEvent(
                        "customer-1", "Ada", "1 Main St", "ada@example.com", "555-0100"))
                .when(new UpdateCustomerCommand(
                        "customer-1", "Ada Lovelace", "2 Main St", "ada@example.com", "555-0101"))
                .expectEvents(new CustomerUpdatedEvent(
                        "customer-1", "Ada Lovelace", "2 Main St", "ada@example.com", "555-0101"))
                .expectSuccessfulHandlerExecution();
    }

    @Test
    void rejectsInvalidEmail() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("customer-1", "Ada", "1 Main St", "invalid-email", "555-0100"))
                .expectException(InvalidCustomerException.class);
    }
}
