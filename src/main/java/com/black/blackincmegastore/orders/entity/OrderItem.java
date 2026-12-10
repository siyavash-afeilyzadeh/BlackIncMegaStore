package com.black.blackincmegastore.orders.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.products.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
/**
 * Represents one product and quantity within an order.
 */

@Entity
@Table(name = "order_items")
@SQLDelete(sql = "update order_items set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class OrderItem extends BaseEntity {

    // Order containing this line item.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Product included in this line item.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Number of product units in the line.
    @Column(nullable = false)
    private Integer quantity;

    // Product price captured when the order was created.
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;
}
