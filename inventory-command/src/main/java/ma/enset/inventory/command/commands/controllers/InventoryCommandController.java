package ma.enset.inventory.command.commands.controllers;

import ma.enset.commonapi.commands.inventory.ChangeProductStatusCommand;
import ma.enset.commonapi.commands.inventory.CreateCategoryCommand;
import ma.enset.commonapi.commands.inventory.CreateProductCommand;
import ma.enset.commonapi.commands.inventory.ReleaseStockCommand;
import ma.enset.commonapi.commands.inventory.ReserveStockCommand;
import ma.enset.inventory.command.commands.dtos.ChangeProductStatusRequest;
import ma.enset.inventory.command.commands.dtos.CreateCategoryRequest;
import ma.enset.inventory.command.commands.dtos.CreateProductRequest;
import ma.enset.inventory.command.commands.dtos.StockRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory/commands")
public class InventoryCommandController {
    private final CommandGateway commandGateway;

    public InventoryCommandController(CommandGateway commandGateway) { this.commandGateway = commandGateway; }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        return commandGateway.send(new CreateCategoryCommand(UUID.randomUUID().toString(), request.name(), request.description()));
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> createProduct(@Valid @RequestBody CreateProductRequest request) {
        return commandGateway.send(new CreateProductCommand(UUID.randomUUID().toString(), request.name(), request.price(), request.stock(), request.categoryId()));
    }

    @PostMapping("/products/{productId}/reservations")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> reserve(@PathVariable String productId, @Valid @RequestBody StockRequest request) {
        return commandGateway.send(new ReserveStockCommand(productId, request.orderId(), request.quantity()));
    }

    @PostMapping("/products/{productId}/releases")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> release(@PathVariable String productId, @Valid @RequestBody StockRequest request) {
        return commandGateway.send(new ReleaseStockCommand(productId, request.orderId(), request.quantity()));
    }

    @PutMapping("/products/{productId}/status")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> changeStatus(@PathVariable String productId, @Valid @RequestBody ChangeProductStatusRequest request) {
        return commandGateway.send(new ChangeProductStatusCommand(productId, request.status()));
    }
}
