package nawal.enset.ma.order.command.commands.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record CreateOrderRequest(@NotBlank String customerId, @NotNull @Future LocalDateTime deliveryDate,
                                 @NotBlank String deliveryAddress, @NotEmpty List<@Valid OrderLineRequest> lines) { }
