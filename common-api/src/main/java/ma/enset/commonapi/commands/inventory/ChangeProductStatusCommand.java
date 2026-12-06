package ma.enset.commonapi.commands.inventory;

import ma.enset.commonapi.enumirations.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ChangeProductStatusCommand {
    @TargetAggregateIdentifier
    private String productId;
    private ProductStatus status;
}
