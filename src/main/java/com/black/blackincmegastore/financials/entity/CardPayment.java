package com.black.blackincmegastore.financials.entity;

import com.black.blackincmegastore.financials.entity.Payment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Represents a card payment associated with an invoice.
 */


@Entity
@Table(name = "card_payments")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class CardPayment extends Payment {

    @Column(name = "card_last_digits", nullable = false, length = 4)
    // The final four digits of the payment card.
    private String cardLastDigits;

    @Column(name = "tracking_code", nullable = false, length = 50)
    // The payment gateway or terminal tracking code.
    private String trackingCode;
}
