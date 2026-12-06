package nawal.enset.ma.inventory.query.querys;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;

public record CountProductsQuery(String categoryId, ProductStatus status) { }
