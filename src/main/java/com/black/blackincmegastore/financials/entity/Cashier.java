package com.black.blackincmegastore.financials.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
 * Represents a cashier and the balance of the cashier cashbox.
 */

@Entity
@Table(name = "cashiers")
@SQLDelete(sql = "update cashiers set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Cashier extends BaseEntity {

    @Column(name = "cashier_name",nullable = false, length = 100)
    // The cashier display name.
    private String cashierName;

    @Column(name = "employee_code", nullable = false, length = 20, unique = true)
    // The unique employee identifier.
    private String employeeCode;

    @Builder.Default
    @PositiveOrZero
    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    // The current nonnegative account balance.
    private BigDecimal balance = BigDecimal.ZERO;
}
