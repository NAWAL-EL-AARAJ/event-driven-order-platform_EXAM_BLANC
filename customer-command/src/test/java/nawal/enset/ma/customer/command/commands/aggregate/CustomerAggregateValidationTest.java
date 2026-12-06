package nawal.enset.ma.customer.command.commands.aggregate;

import nawal.enset.ma.commonapi.commands.customer.CreateCustomerCommand;
import nawal.enset.ma.commonapi.commands.customer.UpdateCustomerCommand;
import nawal.enset.ma.commonapi.events.customer.CustomerCreatedEvent;
import nawal.enset.ma.commonapi.events.customer.CustomerUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CustomerAggregateValidationTest {

    private static final CustomerCreatedEvent CREATED =
            new CustomerCreatedEvent("customer-1", "Ada", "1 Main St", "ada@example.com", "555-0100");

    private AggregateTestFixture<CustomerAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(CustomerAggregate.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingNameOnCreate(String name) {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("customer-1", name, "1 Main St", "ada@example.com", "555-0100"))
                .expectException(InvalidCustomerException.class)
                .expectNoEvents();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingAddressOnCreate(String address) {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("customer-1", "Ada", address, "ada@example.com", "555-0100"))
                .expectException(InvalidCustomerException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingPhoneOnCreate(String phone) {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("customer-1", "Ada", "1 Main St", "ada@example.com", phone))
                .expectException(InvalidCustomerException.class);
    }

    @Test
    void rejectsInvalidEmailOnUpdate() {
        fixture.given(CREATED)
                .when(new UpdateCustomerCommand("customer-1", "Ada", "1 Main St", "not-an-email", "555-0100"))
                .expectException(InvalidCustomerException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsBlankNameOnUpdate() {
        fixture.given(CREATED)
                .when(new UpdateCustomerCommand("customer-1", " ", "1 Main St", "ada@example.com", "555-0100"))
                .expectException(InvalidCustomerException.class);
    }

    @Test
    void normalizesFieldsOnUpdate() {
        fixture.given(CREATED)
                .when(new UpdateCustomerCommand("customer-1", "  Ada L ", " 3 Main St ", " Ada.L@Example.COM ", " 555-0199 "))
                .expectEvents(new CustomerUpdatedEvent(
                        "customer-1", "Ada L", "3 Main St", "ada.l@example.com", "555-0199"))
                .expectSuccessfulHandlerExecution();
    }
}
