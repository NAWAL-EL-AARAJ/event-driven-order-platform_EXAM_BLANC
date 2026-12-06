package nawal.enset.ma.commonapi.commands.order;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AbandonOrderCommand {
    @TargetAggregateIdentifier
    private String orderId;
}
