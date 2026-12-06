package nawal.enset.ma.commonapi.order;

import java.math.BigDecimal;

public record OrderLineData(
        String id,
        String productId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal discount) {
}
