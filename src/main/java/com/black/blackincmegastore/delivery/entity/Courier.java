package com.black.blackincmegastore.delivery.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/**
 * Represents a courier responsible for delivering orders.
 */
@Entity
@Table(name = "couriers")
@SQLDelete(sql = "update couriers set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@ToString
public class Courier extends BaseEntity {

    // Courier's display name.
    @Column(nullable = false, length = 50)
    private String name;

    // Courier's primary contact number.
    @Column(nullable = false, length = 15)
    private String phone;

    // Optional email address used for courier contact.
    @Email(message = "Invalid email")
    private String email;

    // Type or description of the courier's vehicle.
    @Column(name = "vehicle_type", nullable = false, length = 200)
    private String vehicleType;
}
