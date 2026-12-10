package com.black.blackincmegastore.financials.entity;

import com.black.blackincmegastore.financials.entity.Payment;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * Represents a cheque payment with its issuing bank and due date.
 */

@Entity
@Table(name = "cheque_payments")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ChequePayment extends Payment {

    @Column(name = "cheque_number", nullable = false, length = 20)
    // The cheque number.
    private String chequeNumber;

    @Column(name = "due_date", nullable = false)
    // The date on which the cheque is due.
    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_id", nullable = false)
    // The bank that owns this account or cheque.
    private Bank bank;
}
