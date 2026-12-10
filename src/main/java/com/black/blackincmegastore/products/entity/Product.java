package com.black.blackincmegastore.products.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
/**
 * Represents a catalog product and its category.
 */

@Entity
@Table(name = "products")
@SQLDelete(sql = "update products set deleted=true,deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@SuperBuilder
@NoArgsConstructor
@Getter
@Setter


public class Product extends BaseEntity {


    // Product display name.
    @Column(name = "product_name", nullable = false, length = 30)
    private String name;

    // Product price.
    @Column(name = "product_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal price;


    // Optional product description.
    @Column(name = "product_description", length = 200)
    private String description;

    // Whether the product is active.
    @Column(name = "is_active")
    private Boolean isActive;

    // Category assigned to this product.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_category_id")
    private ProductCategory productCategory;

}
