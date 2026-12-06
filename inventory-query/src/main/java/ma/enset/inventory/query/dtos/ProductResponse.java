package ma.enset.inventory.query.dtos;

import ma.enset.commonapi.enumirations.ProductStatus;
import java.math.BigDecimal;

public record ProductResponse(String id, String name, BigDecimal price, int stock, ProductStatus status, String categoryId) { }
