package ma.enset.inventory.command.commands.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record StockRequest(@NotBlank String orderId, @Positive int quantity) { }
