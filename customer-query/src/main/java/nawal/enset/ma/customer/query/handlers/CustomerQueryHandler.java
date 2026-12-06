package nawal.enset.ma.customer.query.handlers;

import nawal.enset.ma.customer.query.dtos.CustomerResponse;
import nawal.enset.ma.customer.query.entity.Customer;
import nawal.enset.ma.customer.query.querys.CountCustomersQuery;
import nawal.enset.ma.customer.query.querys.GetAllCustomersQuery;
import nawal.enset.ma.customer.query.querys.GetCustomerByIdQuery;
import nawal.enset.ma.customer.query.repository.CustomerRepository;
import nawal.enset.ma.commonapi.queries.customer.CustomerExistsQuery;
import java.util.List;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class CustomerQueryHandler {

    private final CustomerRepository repository;

    public CustomerQueryHandler(CustomerRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<CustomerResponse> handle(GetAllCustomersQuery query) {
        return repository.findAll(PageRequest.of(
                        query.page(),
                        query.size(),
                        Sort.by(Sort.Direction.ASC, "name")))
                .map(this::toResponse)
                .getContent();
    }

    @QueryHandler
    public Long handle(CountCustomersQuery query) {
        return repository.count();
    }

    @QueryHandler
    public Boolean handle(CustomerExistsQuery query) {
        return repository.existsById(query.customerId());
    }

    @QueryHandler
    public CustomerResponse handle(GetCustomerByIdQuery query) {
        return repository.findById(query.customerId())
                .map(this::toResponse)
                .orElseThrow(() -> new CustomerNotFoundException(query.customerId()));
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getAddress(),
                customer.getEmail(),
                customer.getPhone());
    }
}
