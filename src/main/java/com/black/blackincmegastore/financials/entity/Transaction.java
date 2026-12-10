package com.black.blackincmegastore.financials.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.financials.entity.BankAccount;
import com.black.blackincmegastore.financials.entity.enums.TransactionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

/**
 * Records a deposit or withdrawal affecting a bank account or cashier cashbox.
 */

@Entity
@Table(name = "transactions")
@SQLDelete(sql = "update transactions set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Transaction extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type",nullable = false, length = 20)
    // Whether this transaction deposits or withdraws funds.
    private TransactionType transactionType;

    @Column(name = "amount",nullable = false, precision = 19, scale = 2)
    @Positive
    // The monetary amount of this payment or transaction.
    private BigDecimal amount;

    @Column(name = "description",length = 500)
    // The explanation recorded for this transaction.
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id")
    // The bank account used to settle this payment or transaction.
    private BankAccount bankAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id")
    // The cashbox used to settle this payment or transaction.
    private Cashier cashier;

    @Column(name = "payment_id")
    // The related payment identifier when the transaction was payment-generated.
    private Long paymentId;
}
