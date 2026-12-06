package ma.enset.inventory.query.querys;

import ma.enset.commonapi.enumirations.ProductStatus;

public record CountProductsQuery(String categoryId, ProductStatus status) { }
