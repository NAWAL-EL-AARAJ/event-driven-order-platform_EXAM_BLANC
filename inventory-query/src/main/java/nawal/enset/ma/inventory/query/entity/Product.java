package nawal.enset.ma.inventory.query.entity;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Getter @Builder(toBuilder = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product {
    @Id private String id;
    @Column(nullable = false, length = 120) private String name;
    @Column(nullable = false, precision = 19, scale = 4) private BigDecimal price;
    @Column(nullable = false) private int stock;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24) private ProductStatus status;
    @Column(nullable = false) private String categoryId;
}
