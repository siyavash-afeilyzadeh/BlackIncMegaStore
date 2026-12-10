package com.black.blackincmegastore.inventories.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.products.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;

@Entity
@Table(name = "inventory_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inventory_product",
                        columnNames = {"inventory_id", "product_id"}
                )
        }
)
@SQLDelete(sql = "update inventory_items set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder

/**
 * Represents the stock of one product in one inventory, including its quantity and replenishment details.
 */
public class InventoryItem extends BaseEntity {

    @Column(name = "quantity", nullable = false)
    // The quantity added, removed, returned, or adjusted by this ledger entry.
    private int quantity;

    @Column(name = "minimum_quantity", nullable = false)
    // The threshold below which this item is considered low in stock.
    private int minimumQuantity;


    @Column(name = "batch_number", nullable = false, length = 60)
    // The batch identifier associated with this stock item.
    private String batchNumber;

    @Column(name = "expiration_date")
    // The date on which this batch expires, when applicable.
    private LocalDate expirationDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    // The inventory location that owns this stock item.
    private Inventory inventory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    // The product tracked by this stock item.
    private Product product;
}
