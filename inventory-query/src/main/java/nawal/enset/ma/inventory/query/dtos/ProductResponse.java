package nawal.enset.ma.inventory.query.dtos;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import java.math.BigDecimal;

public record ProductResponse(String id, String name, BigDecimal price, int stock, ProductStatus status, String categoryId) { }
