package nawal.enset.ma.order.query.controller;

import nawal.enset.ma.order.query.dtos.OrderResponse;
import nawal.enset.ma.order.query.dtos.PageResponse;
import nawal.enset.ma.order.query.querys.CountOrdersQuery;
import nawal.enset.ma.order.query.querys.GetOrderByIdQuery;
import nawal.enset.ma.order.query.querys.GetOrdersQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/orders/queries")
public class OrderQueryController {
    private final QueryGateway queryGateway;
    public OrderQueryController(QueryGateway queryGateway) { this.queryGateway = queryGateway; }

    @GetMapping
    public CompletableFuture<PageResponse<OrderResponse>> all(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) { return list(null, page, size); }

    @GetMapping("/customer/{customerId}")
    public CompletableFuture<PageResponse<OrderResponse>> byCustomer(@PathVariable String customerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) { return list(customerId, page, size); }

    @GetMapping("/{orderId}")
    public CompletableFuture<OrderResponse> byId(@PathVariable String orderId) {
        return queryGateway.query(new GetOrderByIdQuery(orderId), ResponseTypes.instanceOf(OrderResponse.class));
    }

    private CompletableFuture<PageResponse<OrderResponse>> list(String customerId, int page, int size) {
        CompletableFuture<List<OrderResponse>> content = queryGateway.query(new GetOrdersQuery(customerId, page, size), ResponseTypes.multipleInstancesOf(OrderResponse.class));
        CompletableFuture<Long> total = queryGateway.query(new CountOrdersQuery(customerId), ResponseTypes.instanceOf(Long.class));
        return content.thenCombine(total, (items, count) -> {
            int totalPages = count == 0 ? 0 : Math.toIntExact((count + size - 1) / size);
            return new PageResponse<>(items, page, size, count, totalPages, page + 1 >= totalPages);
        });
    }
}
