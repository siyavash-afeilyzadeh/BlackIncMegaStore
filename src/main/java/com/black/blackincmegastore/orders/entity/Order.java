package com.black.blackincmegastore.orders.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.delivery.entity.Delivery;
import com.black.blackincmegastore.financials.entity.Payment;
import com.black.blackincmegastore.inventories.entity.Inventory;
import com.black.blackincmegastore.orders.entity.enums.OrderStatus;
import com.black.blackincmegastore.orders.entity.enums.OrderType;
import com.black.blackincmegastore.orders.entity.enums.ShippingMethod;
import com.black.blackincmegastore.orders.entity.enums.ShippingStatus;
import com.black.blackincmegastore.users.entity.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
/**
 * Represents a customer order with line items, payment, stock, and delivery state.
 */

@Entity
@Table(name = "orders")
@SQLDelete(sql = "update orders set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Order extends BaseEntity {

    // Product lines belonging to this order.
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    // Customer who placed the order.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    // Selected method for fulfilling the order.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShippingMethod shippingMethod;

    // Current delivery or pickup status.
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShippingStatus shippingStatus = ShippingStatus.PENDING;

    // Payment associated with this order.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Payment paymentId;

    // Order total after discount.
    @Column(nullable = false)
    private BigDecimal total;

    // Discount applied to the order.
    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    // Inventory associated with this order, if any.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id")
    private Inventory inventory;

    // Whether this order has already changed inventory quantities.
    @Builder.Default
    @Column(name = "stock_applied", nullable = false)
    private boolean stockApplied = false;

    // Amount already paid toward this order.
    @Builder.Default
    @Column(name = "paid_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    // Amount still pending for this order.
    @Builder.Default
    @Column(name = "pending_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal pendingAmount = BigDecimal.ZERO;

    // Delivery record associated with this order.
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Delivery delivery;

    // Whether the order buys or sells products.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType orderType;

    // Current business status of the order.
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus = OrderStatus.NEW;

    // Returns whether the order is still in the NEW state and can be edited.
    public boolean isEditable() {
        return orderStatus == OrderStatus.NEW;
    }

    // Returns whether the order is still in the NEW state and can be cancelled.
    public boolean isCancellable() {
        return orderStatus == OrderStatus.NEW;
    }
}
