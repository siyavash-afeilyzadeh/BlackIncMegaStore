package com.black.blackincmegastore.financials.entity;

import com.black.blackincmegastore.financials.entity.Payment;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Represents a cash payment received or paid through a cashier cashbox.
 */

@Entity
@Table(name = "cash_payments")
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class CashPayment extends Payment {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id", nullable = false)
    // The cashbox used to settle this payment or transaction.
    private Cashier cashier;
}
