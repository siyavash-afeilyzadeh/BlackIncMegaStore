package com.black.blackincmegastore.delivery.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.delivery.entity.enums.DeliveryStatus;
import com.black.blackincmegastore.delivery.exception.InvalidDeliveryStatusTransitionException;
import com.black.blackincmegastore.orders.entity.Order;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import java.time.LocalDateTime;

/**
 * Represents a delivery associated with an order.
 */
@Entity
@Table(name = "deliveries")
@SQLDelete(sql = "update deliveries set deleted=true,deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@ToString(exclude = "courier")
public class Delivery extends BaseEntity {

    // Destination address for the shipment.
    @Column(nullable = false, length = 300)
    private String address;

    // Current lifecycle state; defaults to PREPARING for new deliveries.
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DeliveryStatus status = DeliveryStatus.PREPARING;

    // Public tracking identifier assigned to the delivery.
    @Column(name = "tracking_number", nullable = false, length = 60)
    private String trackingNumber;

    // Server-assigned time when the delivery was dispatched.
    @Column(name = "send_date")
    private LocalDateTime sendDate;

    // Server-assigned time when delivery was confirmed.
    @Column(name = "receive_date")
    private LocalDateTime receiveDate;

    // Optional instructions or notes associated with the delivery.
    @Column(name = "delivery_notes", length = 500)
    private String deliveryNote;

    // Courier assigned to carry the delivery; may be absent for pickup.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courier_id")
    private Courier courier;

    // Order associated with this delivery, when created through order processing.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", unique = true)
    private Order order;

    /**
     * Marks the delivery as sent and records its dispatch time.
     *
     * @throws InvalidDeliveryStatusTransitionException if the delivery is not in PREPARING status
     */
    // Marks the delivery as sent and records its dispatch time.
    public void send() {
        if (status != DeliveryStatus.PREPARING) {
            throw new InvalidDeliveryStatusTransitionException(
                    "Only a PREPARING delivery can be sent; current status is " + status);
        }
        this.status = DeliveryStatus.SENT;
        this.sendDate = LocalDateTime.now();
    }

    /**
     * Confirms delivery completion and records its receipt time.
     *
     * @throws InvalidDeliveryStatusTransitionException if the delivery is not in SENT status
     */
    // Confirms delivery completion and records its receipt time.
    public void confirmDelivery() {
        if (status != DeliveryStatus.SENT) {
            throw new InvalidDeliveryStatusTransitionException(
                    "Only a SENT delivery can be confirmed; current status is " + status);
        }
        this.status = DeliveryStatus.DELIVERED;
        this.receiveDate = LocalDateTime.now();
    }
}
