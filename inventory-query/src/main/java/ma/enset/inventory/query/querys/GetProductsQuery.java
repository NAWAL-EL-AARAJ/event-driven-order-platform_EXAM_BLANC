package ma.enset.inventory.query.querys;

import ma.enset.commonapi.enumirations.ProductStatus;

public record GetProductsQuery(String categoryId, ProductStatus status, int page, int size) { }
