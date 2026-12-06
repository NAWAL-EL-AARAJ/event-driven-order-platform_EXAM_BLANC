package nawal.enset.ma.customer.query.controller;

import nawal.enset.ma.customer.query.dtos.CustomerResponse;
import nawal.enset.ma.customer.query.dtos.PageResponse;
import nawal.enset.ma.customer.query.querys.CountCustomersQuery;
import nawal.enset.ma.customer.query.querys.GetAllCustomersQuery;
import nawal.enset.ma.customer.query.querys.GetCustomerByIdQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/customers/queries")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<PageResponse<CustomerResponse>> getAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        CompletableFuture<List<CustomerResponse>> customers = queryGateway.query(
                new GetAllCustomersQuery(page, size),
                ResponseTypes.multipleInstancesOf(CustomerResponse.class));
        CompletableFuture<Long> total = queryGateway.query(
                new CountCustomersQuery(),
                ResponseTypes.instanceOf(Long.class));
        return customers.thenCombine(total, (content, totalElements) -> {
            int totalPages = totalElements == 0 ? 0 : Math.toIntExact((totalElements + size - 1) / size);
            return new PageResponse<>(content, page, size, totalElements, totalPages, page + 1 >= totalPages);
        });
    }

    @GetMapping("/{customerId}")
    public CompletableFuture<CustomerResponse> getById(@PathVariable String customerId) {
        return queryGateway.query(
                new GetCustomerByIdQuery(customerId),
                ResponseTypes.instanceOf(CustomerResponse.class));
    }
}
