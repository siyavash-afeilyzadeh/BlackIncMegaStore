package com.black.blackincmegastore.orders.service.impl;

import com.black.blackincmegastore.inventories.entity.InventoryItem;
import com.black.blackincmegastore.inventories.entity.InventoryTransaction;
import com.black.blackincmegastore.inventories.entity.enums.InventoryReferenceType;
import com.black.blackincmegastore.inventories.entity.enums.InventoryTransactionType;
import com.black.blackincmegastore.inventories.repository.InventoryItemRepository;
import com.black.blackincmegastore.inventories.repository.InventoryRepository;
import com.black.blackincmegastore.inventories.repository.InventoryTransactionRepository;
import com.black.blackincmegastore.orders.entity.Order;
import com.black.blackincmegastore.orders.entity.OrderItem;
import com.black.blackincmegastore.orders.entity.enums.OrderType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.util.Arrays;
import java.util.Objects;
/**
 * Applies and reverses order stock movements in inventories.
 */

@ApplicationScoped
public class OrderInventoryService {
    // Repository used to lock and resolve inventories.
    @Inject InventoryRepository inventories;
    // Repository used to lock and update inventory items.
    @Inject InventoryItemRepository items;
    // Repository used to record inventory movements.
    @Inject InventoryTransactionRepository transactions;

    // Locks each distinct inventory in ID order to avoid lock-order conflicts.
    public void lockInventories(Long... ids) {
        Arrays.stream(ids).filter(Objects::nonNull).distinct().sorted().forEach(id ->
                inventories.findByIdForUpdate(id).orElseThrow(() -> new NotFoundException("Inventory " + id + " not found")));
    }

    // Applies the order stock movement and records that stock was applied.
    public void apply(Order order) {
        change(order, false);
        order.setStockApplied(true);
    }

    // Reverses the order stock movement when it was previously applied.
    public void reverse(Order order) {
        if (!order.isStockApplied()) return;
        change(order, true);
        order.setStockApplied(false);
    }

    // Applies or reverses inventory quantities and records each movement.
    private void change(Order order, boolean reverse) {
        for (OrderItem line : order.getOrderItems()) {
            boolean incoming = (order.getOrderType() == OrderType.BUY) != reverse;
            InventoryItem item = items.findByInventoryAndProductForUpdate(order.getInventory().getId(), line.getProduct().getId())
                    .orElseGet(() -> {
                        if (!incoming) throw new BadRequestException("No stock for " + line.getProduct().getName());
                        return items.restoreEmptyItem(order.getInventory().getId(), line.getProduct().getId())
                                .orElseGet(() -> items.save(InventoryItem.builder().inventory(order.getInventory()).product(line.getProduct())
                                        .quantity(0).minimumQuantity(0).batchNumber("INV-" + order.getId()).build()));
                    });
            long quantity = (long) item.getQuantity() + (incoming ? line.getQuantity() : -line.getQuantity());
            if (quantity < 0) throw new BadRequestException("Insufficient stock for " + line.getProduct().getName()
                    + "; available: " + item.getQuantity());
            if (quantity > Integer.MAX_VALUE) throw new BadRequestException("Stock quantity is too large");
            item.setQuantity((int) quantity);
            transactions.save(InventoryTransaction.builder().inventoryItem(item).quantity(line.getQuantity())
                    .transactionType(incoming ? InventoryTransactionType.IN : InventoryTransactionType.OUT)
                    .referenceType(InventoryReferenceType.ORDER).referenceId(order.getId())
                    .reason((reverse ? "Reverse invoice " : "Invoice ") + order.getId()).build());
        }
    }
}
