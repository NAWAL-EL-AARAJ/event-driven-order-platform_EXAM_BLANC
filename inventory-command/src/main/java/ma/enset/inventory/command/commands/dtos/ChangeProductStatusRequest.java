package ma.enset.inventory.command.commands.dtos;

import ma.enset.commonapi.enumirations.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeProductStatusRequest(@NotNull ProductStatus status) { }
