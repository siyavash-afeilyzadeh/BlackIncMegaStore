package com.black.blackincmegastore.financials.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.financials.entity.enums.PaymentDirection;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

/**
 * Stores the common invoice payment details and posting status.
 */


@Entity
@Table(name = "payments")
@Inheritance(strategy = InheritanceType.JOINED)
@SQLDelete(sql = "update payments set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Payment extends BaseEntity {

    @Column(name = "amount",nullable = false)
    @Positive
    // The monetary amount of this payment or transaction.
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",nullable = false, length = 20)
    // The current payment lifecycle status.
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "type",nullable = false, length = 20)
    // The selected payment method or transaction category.
    private PaymentType type;


    @Column(name = "order_id", nullable = false)
    // The identifier of the associated invoice/order.
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "direction", length = 20)
    // Whether this payment is a receipt or payout.
    private PaymentDirection direction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id")
    // The bank account used to settle this payment or transaction.
    private BankAccount bankAccount;

    @Builder.Default
    @Column(name = "posted", nullable = false)
    // Whether this payment has changed a balance and ledger.
    private boolean posted = false;
}
