package com.black.blackincmegastore.organization.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.organization.entity.enums.OrganizationStatus;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
/**
 * Represents a registered organization and its lifecycle status.
 */

@Entity
@Table(name = "organizations")
@SQLDelete(sql = "update organizations set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Organization extends BaseEntity {

    // Registered organization name.
    @Column(nullable = false, length = 150)
    private String name;

    // Unique registration number for the organization.
    @Column(name = "registration_number", nullable = false, length = 50)
    private String registrationNumber;

    // Organization contact email address.
    @Column(length = 100)
    private String email;

    // Organization website address.
    @Column(length = 100)
    private String website;

    // Date the organization was established.
    @Column(name = "establishment_date")
    private LocalDate establishmentDate;

    // Current organization lifecycle status.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrganizationStatus status = OrganizationStatus.ACTIVE;

    // Marks the resource as active.
    public void activate() {
        this.status = OrganizationStatus.ACTIVE;
    }

    // Marks the resource as inactive.
    public void deactivate() {
        this.status = OrganizationStatus.INACTIVE;
    }
}
