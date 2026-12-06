package nawal.enset.ma.inventory.command.commands.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(@NotBlank @Size(max = 100) String name, @Size(max = 500) String description) { }
