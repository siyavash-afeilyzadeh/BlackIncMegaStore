package com.black.blackincmegastore.products.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
/**
 * Represents a product category that may have a parent category.
 */


@Entity
@Table(name = "product_categories")
@SQLDelete(sql = "update product_categories set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@SuperBuilder
@NoArgsConstructor
@Getter
@Setter

public class ProductCategory extends BaseEntity{

    // Product category title.
    @Column(name = "productCategory_title", nullable = false, length = 30)
    private String title;


    // Optional category description.
    @Column(name = "productCategory_description", length = 200)
    private String description;

    // Whether the category is active.
    @Column(name = "is_active")
    private Boolean isActive;


    // Parent category in the category hierarchy.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    private ProductCategory parentCategory;

}
