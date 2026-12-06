package nawal.enset.ma.order.command.commands.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record OrderLineRequest(@NotBlank String productId, @Positive int quantity,
                               @NotNull @DecimalMin(value = "0.01") BigDecimal unitPrice,
                               @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal discount) { }
