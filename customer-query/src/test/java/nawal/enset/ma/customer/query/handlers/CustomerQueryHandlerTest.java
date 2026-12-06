package nawal.enset.ma.customer.query.handlers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import nawal.enset.ma.commonapi.events.customer.CustomerCreatedEvent;
import nawal.enset.ma.commonapi.queries.customer.CustomerExistsQuery;
import nawal.enset.ma.customer.query.dtos.CustomerResponse;
import nawal.enset.ma.customer.query.querys.CountCustomersQuery;
import nawal.enset.ma.customer.query.querys.GetAllCustomersQuery;
import nawal.enset.ma.customer.query.querys.GetCustomerByIdQuery;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({CustomerProjection.class, CustomerQueryHandler.class})
class CustomerQueryHandlerTest {

    @Autowired private CustomerProjection projection;
    @Autowired private CustomerQueryHandler handler;

    @BeforeEach
    void seed() {
        projection.on(new CustomerCreatedEvent("c-2", "Grace", "2 Main St", "grace@example.com", "555-0102"));
        projection.on(new CustomerCreatedEvent("c-1", "Ada", "1 Main St", "ada@example.com", "555-0101"));
        projection.on(new CustomerCreatedEvent("c-3", "Linus", "3 Main St", "linus@example.com", "555-0103"));
    }

    @Test
    void listsCustomersSortedByNameWithPagination() {
        List<CustomerResponse> firstPage = handler.handle(new GetAllCustomersQuery(0, 2));
        List<CustomerResponse> secondPage = handler.handle(new GetAllCustomersQuery(1, 2));

        assertThat(firstPage).extracting(CustomerResponse::name).containsExactly("Ada", "Grace");
        assertThat(secondPage).extracting(CustomerResponse::name).containsExactly("Linus");
    }

    @Test
    void countsCustomers() {
        assertThat(handler.handle(new CountCustomersQuery())).isEqualTo(3L);
    }

    @Test
    void findsCustomerById() {
        CustomerResponse response = handler.handle(new GetCustomerByIdQuery("c-1"));

        assertThat(response).isEqualTo(new CustomerResponse("c-1", "Ada", "1 Main St", "ada@example.com", "555-0101"));
    }

    @Test
    void unknownCustomerThrowsNotFound() {
        assertThatThrownBy(() -> handler.handle(new GetCustomerByIdQuery("missing")))
                .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    void existsQueryReflectsTheReadModel() {
        assertThat(handler.handle(new CustomerExistsQuery("c-2"))).isTrue();
        assertThat(handler.handle(new CustomerExistsQuery("missing"))).isFalse();
    }
}
