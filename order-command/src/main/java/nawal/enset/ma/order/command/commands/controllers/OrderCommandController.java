package nawal.enset.ma.order.command.commands.controllers;

import nawal.enset.ma.commonapi.commands.order.AbandonOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ConfirmOrderCommand;
import nawal.enset.ma.commonapi.commands.order.CreateOrderCommand;
import nawal.enset.ma.commonapi.commands.order.DeliverOrderCommand;
import nawal.enset.ma.commonapi.commands.order.PrepareOrderCommand;
import nawal.enset.ma.commonapi.commands.order.ShipOrderCommand;
import nawal.enset.ma.commonapi.order.OrderLineData;
import nawal.enset.ma.commonapi.queries.customer.CustomerExistsQuery;
import nawal.enset.ma.order.command.commands.aggregate.OrderBusinessException;
import nawal.enset.ma.order.command.commands.dtos.CreateOrderRequest;
import nawal.enset.ma.order.command.commands.dtos.OrderLineRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders/commands")
public class OrderCommandController {
    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    public OrderCommandController(CommandGateway commandGateway, QueryGateway queryGateway) {
        this.commandGateway = commandGateway; this.queryGateway = queryGateway;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> create(@Valid @RequestBody CreateOrderRequest request) {
        return queryGateway.query(new CustomerExistsQuery(request.customerId()), ResponseTypes.instanceOf(Boolean.class))
                .thenCompose(exists -> {
                    if (!exists) throw new OrderBusinessException("Customer not found: " + request.customerId());
                    String orderId = UUID.randomUUID().toString();
                    return commandGateway.send(new CreateOrderCommand(orderId, request.customerId(), LocalDateTime.now(),
                            request.deliveryDate(), request.deliveryAddress(), request.lines().stream().map(this::toLine).toList()));
                });
    }

    @PutMapping("/{orderId}/confirm") @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> confirm(@PathVariable String orderId) { return commandGateway.send(new ConfirmOrderCommand(orderId)); }
    @PutMapping("/{orderId}/abandon") @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> abandon(@PathVariable String orderId) { return commandGateway.send(new AbandonOrderCommand(orderId)); }
    @PutMapping("/{orderId}/prepare") @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> prepare(@PathVariable String orderId) { return commandGateway.send(new PrepareOrderCommand(orderId)); }
    @PutMapping("/{orderId}/ship") @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> ship(@PathVariable String orderId) { return commandGateway.send(new ShipOrderCommand(orderId)); }
    @PutMapping("/{orderId}/deliver") @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> deliver(@PathVariable String orderId) { return commandGateway.send(new DeliverOrderCommand(orderId)); }

    private OrderLineData toLine(OrderLineRequest line) {
        return new OrderLineData(UUID.randomUUID().toString(), line.productId(), line.quantity(), line.unitPrice(), line.discount());
    }
}
