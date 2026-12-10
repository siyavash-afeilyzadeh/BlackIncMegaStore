package com.black.blackincmegastore.organization.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.organization.entity.Organization;
import com.black.blackincmegastore.organization.entity.enums.BranchStatus;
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
 * Represents a branch that belongs to an organization.
 */

@Entity
@Table(name = "branches")
@SQLDelete(sql = "update branches set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Branch extends BaseEntity {

    // Organization that owns this branch.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // Branch name.
    @Column(nullable = false, length = 150)
    private String name;

    // Unique code identifying this branch.
    @Column(name = "branch_code", nullable = false, length = 50)
    private String branchCode;

    // Branch contact phone number.
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    // Branch contact email address.
    @Column(length = 100)
    private String email;

    // Branch website address.
    @Column(length = 100)
    private String website;

    // Date the branch opened.
    @Column(name = "opening_date")
    private LocalDate openingDate;

    // Current branch lifecycle status.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private BranchStatus status = BranchStatus.ACTIVE;

    // Branch address.
    @Column(length = 150)
    private String address;

    // Marks the resource as active.
    public void activate() {
        this.status = BranchStatus.ACTIVE;
    }

    // Marks the resource as inactive.
    public void deactivate() {
        this.status = BranchStatus.INACTIVE;
    }
}
