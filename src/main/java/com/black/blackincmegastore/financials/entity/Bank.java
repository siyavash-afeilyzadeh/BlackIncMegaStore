package com.black.blackincmegastore.financials.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.List;

/**
 * Represents a bank that owns one or more financial accounts.
 */

@Entity
@Table(name = "banks")
@SQLDelete(sql = "update banks set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Bank extends BaseEntity {

    @Column(name= "bank_name" ,nullable = false, length = 100)
    // The registered name of the bank.
    private String bankName;


    @Column(name = "bank_code",nullable = false, length = 20, unique = true)
    // The unique code identifying the bank.
    private String bankCode;

    @OneToMany
    @Column(name = "bank_account",length = 100)
    // The accounts associated with this bank.
    private List<BankAccount> bankAccounts;
}
