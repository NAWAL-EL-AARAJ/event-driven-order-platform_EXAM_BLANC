package nawal.enset.ma.inventory.command.commands.dtos;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeProductStatusRequest(@NotNull ProductStatus status) { }
