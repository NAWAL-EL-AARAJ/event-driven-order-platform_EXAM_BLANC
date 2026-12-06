package nawal.enset.ma.customer.command.commands.controllers;

import nawal.enset.ma.commonapi.commands.customer.CreateCustomerCommand;
import nawal.enset.ma.commonapi.commands.customer.UpdateCustomerCommand;
import nawal.enset.ma.customer.command.commands.dtos.CreateCustomerRequest;
import nawal.enset.ma.customer.command.commands.dtos.UpdateCustomerRequest;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/customers/commands")
public class CustomerCommandController {

    private final CommandGateway commandGateway;

    public CustomerCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public CompletableFuture<String> create(@Valid @RequestBody CreateCustomerRequest request) {
        String customerId = UUID.randomUUID().toString();
        CreateCustomerCommand command = new CreateCustomerCommand(
                customerId,
                request.name(),
                request.address(),
                request.email(),
                request.phone());
        return commandGateway.<Void>send(command).thenApply(ignored -> customerId);
    }

    @PutMapping("/{customerId}")
    public CompletableFuture<String> update(
            @PathVariable String customerId,
            @Valid @RequestBody UpdateCustomerRequest request) {
        UpdateCustomerCommand command = new UpdateCustomerCommand(
                customerId,
                request.name(),
                request.address(),
                request.email(),
                request.phone());
        return commandGateway.<Void>send(command).thenApply(ignored -> customerId);
    }
}
