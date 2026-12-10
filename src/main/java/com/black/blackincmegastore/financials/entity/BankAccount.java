package com.black.blackincmegastore.financials.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.financials.entity.Bank;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

/**
 * Represents a bank account and its current balance.
 */

@Entity
@Table(name = "bank_accounts")
@SQLDelete(sql = "update bank_accounts set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class BankAccount extends BaseEntity {

    @Column(name = "account_number", nullable = false, length = 30, unique = true)
    // The unique account number.
    private String accountNumber;

    @Column(name = "owner_name", nullable = false, length = 100)
    // The name of the account owner.
    private String ownerName;


    @Builder.Default
    @Column(name = "balance",nullable = false, precision = 19, scale = 2)
    @PositiveOrZero
    // The current nonnegative account balance.
    private BigDecimal balance = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_id", nullable = false)
    // The bank that owns this account or cheque.
    private Bank bank;
}
