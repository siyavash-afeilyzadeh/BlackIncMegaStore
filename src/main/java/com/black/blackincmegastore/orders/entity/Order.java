package com.black.blackincmegastore.orders.entity;


import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.delivery.entity.Delivery;
import com.black.blackincmegastore.financials.entity.Payment;
import com.black.blackincmegastore.inventories.entity.Inventory;
import com.black.blackincmegastore.orders.entity.OrderItem;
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

@Entity
@Table(name = "orders")
@SQLDelete(sql = "update orders set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder

public class Order extends BaseEntity {

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShippingMethod shippingMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShippingStatus shippingStatus;

    @OneToOne
    @JoinColumn
    private Payment paymentId;


    @Column(nullable = false)
    private BigDecimal total;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id")
    private Inventory inventory;

    @Builder.Default
    @Column(name = "stock_applied", nullable = false)
    private boolean stockApplied = false;

    @Builder.Default
    @Column(name = "paid_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "pending_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal pendingAmount = BigDecimal.ZERO;

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private Delivery delivery;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus;

    public boolean isEditable() {
        return orderStatus == OrderStatus.NEW && paidAmount.signum() == 0 && pendingAmount.signum() == 0
                && (shippingMethod == ShippingMethod.PICKUP || shippingStatus == ShippingStatus.PENDING);
    }

    public boolean isCancellable() {
        return orderStatus != OrderStatus.CANCELLED && shippingStatus != ShippingStatus.SHIPPED
                && (shippingMethod == ShippingMethod.PICKUP || shippingStatus != ShippingStatus.DELIVERED);
    }

}
