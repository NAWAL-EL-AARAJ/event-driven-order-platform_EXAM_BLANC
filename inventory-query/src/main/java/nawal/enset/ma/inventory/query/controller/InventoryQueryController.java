package nawal.enset.ma.inventory.query.controller;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.inventory.query.dtos.CategoryResponse;
import nawal.enset.ma.inventory.query.dtos.PageResponse;
import nawal.enset.ma.inventory.query.dtos.ProductResponse;
import nawal.enset.ma.inventory.query.querys.CountCategoriesQuery;
import nawal.enset.ma.inventory.query.querys.CountProductsQuery;
import nawal.enset.ma.inventory.query.querys.GetAllCategoriesQuery;
import nawal.enset.ma.inventory.query.querys.GetCategoryByIdQuery;
import nawal.enset.ma.inventory.query.querys.GetProductByIdQuery;
import nawal.enset.ma.inventory.query.querys.GetProductsQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/inventory/queries")
public class InventoryQueryController {
    private final QueryGateway queryGateway;
    public InventoryQueryController(QueryGateway queryGateway) { this.queryGateway = queryGateway; }

    @GetMapping("/categories")
    public CompletableFuture<PageResponse<CategoryResponse>> categories(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        CompletableFuture<List<CategoryResponse>> content = queryGateway.query(new GetAllCategoriesQuery(page, size), ResponseTypes.multipleInstancesOf(CategoryResponse.class));
        CompletableFuture<Long> total = queryGateway.query(new CountCategoriesQuery(), ResponseTypes.instanceOf(Long.class));
        return content.thenCombine(total, (items, count) -> page(items, page, size, count));
    }

    @GetMapping("/categories/{categoryId}")
    public CompletableFuture<CategoryResponse> category(@PathVariable String categoryId) {
        return queryGateway.query(new GetCategoryByIdQuery(categoryId), ResponseTypes.instanceOf(CategoryResponse.class));
    }

    @GetMapping("/products")
    public CompletableFuture<PageResponse<ProductResponse>> products(
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        CompletableFuture<List<ProductResponse>> content = queryGateway.query(new GetProductsQuery(categoryId, status, page, size), ResponseTypes.multipleInstancesOf(ProductResponse.class));
        CompletableFuture<Long> total = queryGateway.query(new CountProductsQuery(categoryId, status), ResponseTypes.instanceOf(Long.class));
        return content.thenCombine(total, (items, count) -> page(items, page, size, count));
    }

    @GetMapping("/products/{productId}")
    public CompletableFuture<ProductResponse> product(@PathVariable String productId) {
        return queryGateway.query(new GetProductByIdQuery(productId), ResponseTypes.instanceOf(ProductResponse.class));
    }

    private <T> PageResponse<T> page(List<T> content, int page, int size, long count) {
        int totalPages = count == 0 ? 0 : Math.toIntExact((count + size - 1) / size);
        return new PageResponse<>(content, page, size, count, totalPages, page + 1 >= totalPages);
    }
}
