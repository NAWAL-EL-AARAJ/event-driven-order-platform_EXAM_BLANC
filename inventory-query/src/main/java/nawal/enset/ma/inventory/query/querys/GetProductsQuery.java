package nawal.enset.ma.inventory.query.querys;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;

public record GetProductsQuery(String categoryId, ProductStatus status, int page, int size) { }
