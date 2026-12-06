package nawal.enset.ma.inventory.query.handlers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.axonframework.eventhandling.GenericEventMessage.asEventMessage;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.commonapi.events.inventory.CategoryCreatedEvent;
import nawal.enset.ma.commonapi.events.inventory.ProductCreatedEvent;
import nawal.enset.ma.inventory.query.dtos.CategoryResponse;
import nawal.enset.ma.inventory.query.dtos.ProductResponse;
import nawal.enset.ma.inventory.query.querys.CountCategoriesQuery;
import nawal.enset.ma.inventory.query.querys.CountProductsQuery;
import nawal.enset.ma.inventory.query.querys.GetAllCategoriesQuery;
import nawal.enset.ma.inventory.query.querys.GetCategoryByIdQuery;
import nawal.enset.ma.inventory.query.querys.GetProductByIdQuery;
import nawal.enset.ma.inventory.query.querys.GetProductsQuery;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({InventoryProjection.class, InventoryQueryHandler.class})
class InventoryQueryHandlerTest {
    @Autowired private InventoryProjection projection;
    @Autowired private InventoryQueryHandler handler;

    @BeforeEach
    void seed() {
        projection.onCategoryCreated(asEventMessage(new CategoryCreatedEvent("c-1", "Tools", "Hand tools")));
        projection.onCategoryCreated(asEventMessage(new CategoryCreatedEvent("c-2", "Garden", "Outdoor")));
        projection.onProductCreated(asEventMessage(product("p-1", "Hammer", 5, ProductStatus.DISPONIBLE, "c-1")));
        projection.onProductCreated(asEventMessage(product("p-2", "Anvil", 0, ProductStatus.RUPTURE, "c-1")));
        projection.onProductCreated(asEventMessage(product("p-3", "Rake", 3, ProductStatus.DISPONIBLE, "c-2")));
    }

    @Test
    void listsAndCountsCategories() {
        assertThat(handler.handle(new GetAllCategoriesQuery(0, 10)))
                .extracting(CategoryResponse::name).containsExactly("Garden", "Tools");
        assertThat(handler.handle(new CountCategoriesQuery())).isEqualTo(2L);
    }

    @Test
    void findsCategoryOrThrows() {
        assertThat(handler.handle(new GetCategoryByIdQuery("c-1")))
                .isEqualTo(new CategoryResponse("c-1", "Tools", "Hand tools"));
        assertThatThrownBy(() -> handler.handle(new GetCategoryByIdQuery("missing")))
                .isInstanceOf(InventoryNotFoundException.class);
    }

    @Test
    void filtersProductsByCategoryAndStatus() {
        assertThat(handler.handle(new GetProductsQuery(null, null, 0, 10)))
                .extracting(ProductResponse::name).containsExactly("Anvil", "Hammer", "Rake");
        assertThat(handler.handle(new GetProductsQuery("c-1", null, 0, 10)))
                .extracting(ProductResponse::id).containsExactly("p-2", "p-1");
        assertThat(handler.handle(new GetProductsQuery(null, ProductStatus.DISPONIBLE, 0, 10)))
                .extracting(ProductResponse::id).containsExactly("p-1", "p-3");
        assertThat(handler.handle(new GetProductsQuery("c-1", ProductStatus.RUPTURE, 0, 10)))
                .extracting(ProductResponse::id).containsExactly("p-2");
    }

    @Test
    void countsProductsWithFilters() {
        assertThat(handler.handle(new CountProductsQuery(null, null))).isEqualTo(3L);
        assertThat(handler.handle(new CountProductsQuery("c-1", null))).isEqualTo(2L);
        assertThat(handler.handle(new CountProductsQuery(null, ProductStatus.DISPONIBLE))).isEqualTo(2L);
        assertThat(handler.handle(new CountProductsQuery("c-2", ProductStatus.RUPTURE))).isZero();
    }

    @Test
    void findsProductOrThrows() {
        ProductResponse hammer = handler.handle(new GetProductByIdQuery("p-1"));
        assertThat(hammer.stock()).isEqualTo(5);
        assertThat(hammer.price()).isEqualByComparingTo("12.50");
        assertThatThrownBy(() -> handler.handle(new GetProductByIdQuery("missing")))
                .isInstanceOf(InventoryNotFoundException.class);
    }

    private static ProductCreatedEvent product(String id, String name, int stock, ProductStatus status, String categoryId) {
        return new ProductCreatedEvent(id, name, new BigDecimal("12.50"), stock, status, categoryId);
    }
}
