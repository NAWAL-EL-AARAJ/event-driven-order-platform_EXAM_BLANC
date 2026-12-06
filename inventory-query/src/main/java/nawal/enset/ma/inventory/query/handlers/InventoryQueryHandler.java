package nawal.enset.ma.inventory.query.handlers;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.inventory.query.dtos.CategoryResponse;
import nawal.enset.ma.inventory.query.dtos.ProductResponse;
import nawal.enset.ma.inventory.query.entity.Category;
import nawal.enset.ma.inventory.query.entity.Product;
import nawal.enset.ma.inventory.query.querys.CountCategoriesQuery;
import nawal.enset.ma.inventory.query.querys.CountProductsQuery;
import nawal.enset.ma.inventory.query.querys.GetAllCategoriesQuery;
import nawal.enset.ma.inventory.query.querys.GetCategoryByIdQuery;
import nawal.enset.ma.inventory.query.querys.GetProductByIdQuery;
import nawal.enset.ma.inventory.query.querys.GetProductsQuery;
import nawal.enset.ma.inventory.query.repository.CategoryRepository;
import nawal.enset.ma.inventory.query.repository.ProductRepository;
import java.util.List;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class InventoryQueryHandler {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryQueryHandler(CategoryRepository categories, ProductRepository products) {
        this.categories = categories; this.products = products;
    }

    @QueryHandler
    public List<CategoryResponse> handle(GetAllCategoriesQuery query) {
        return categories.findAll(PageRequest.of(query.page(), query.size(), Sort.by("name")))
                .map(this::toResponse).getContent();
    }

    @QueryHandler
    public Long handle(CountCategoriesQuery query) { return categories.count(); }

    @QueryHandler
    public CategoryResponse handle(GetCategoryByIdQuery query) {
        return categories.findById(query.categoryId()).map(this::toResponse)
                .orElseThrow(() -> new InventoryNotFoundException("Category", query.categoryId()));
    }

    @QueryHandler
    public List<ProductResponse> handle(GetProductsQuery query) {
        PageRequest page = PageRequest.of(query.page(), query.size(), Sort.by("name"));
        Page<Product> result;
        if (query.categoryId() != null && query.status() != null) result = products.findByCategoryIdAndStatus(query.categoryId(), query.status(), page);
        else if (query.categoryId() != null) result = products.findByCategoryId(query.categoryId(), page);
        else if (query.status() != null) result = products.findByStatus(query.status(), page);
        else result = products.findAll(page);
        return result.map(this::toResponse).getContent();
    }

    @QueryHandler
    public Long handle(CountProductsQuery query) {
        if (query.categoryId() != null && query.status() != null) return products.countByCategoryIdAndStatus(query.categoryId(), query.status());
        if (query.categoryId() != null) return products.countByCategoryId(query.categoryId());
        if (query.status() != null) return products.countByStatus(query.status());
        return products.count();
    }

    @QueryHandler
    public ProductResponse handle(GetProductByIdQuery query) {
        return products.findById(query.productId()).map(this::toResponse)
                .orElseThrow(() -> new InventoryNotFoundException("Product", query.productId()));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getStock(), product.getStatus(), product.getCategoryId());
    }
}
