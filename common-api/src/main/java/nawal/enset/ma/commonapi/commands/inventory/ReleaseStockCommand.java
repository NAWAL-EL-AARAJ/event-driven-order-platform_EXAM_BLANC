package nawal.enset.ma.commonapi.commands.inventory;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ReleaseStockCommand {
    @TargetAggregateIdentifier
    private String productId;
    private String orderId;
    private int quantity;
}
