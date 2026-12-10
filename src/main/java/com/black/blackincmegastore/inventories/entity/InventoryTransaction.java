package com.black.blackincmegastore.inventories.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.inventories.entity.enums.InventoryReferenceType;
import com.black.blackincmegastore.inventories.entity.enums.InventoryTransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;


/**
 * Records a stock movement and its reference for the inventory ledger.
 */
@Entity
@Table(name = "inventory_transactions")
@SQLDelete(sql="update inventory_transactions set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class InventoryTransaction extends BaseEntity {

    @Column(name = "quantity", nullable = false)
    // The quantity added, removed, returned, or adjusted by this ledger entry.
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(name="inventory_transaction_type", nullable = false, length = 10)
    // The kind of stock movement recorded by this ledger entry.
    private InventoryTransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name="reference_type", length = 10)
    // The category of the external or manual reference for this movement.
    private InventoryReferenceType referenceType;

    @Column(name = "reference_id")
    // The identifier of the related order or other reference, when available.
    private Long referenceId;

    @Column(name = "reason", nullable = false, length = 150)
    // The human-readable explanation for this stock movement.
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    // The stock item affected by this transaction.
    private InventoryItem inventoryItem;
}
