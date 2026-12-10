package com.black.blackincmegastore.organization.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.organization.entity.Branch;
import com.black.blackincmegastore.organization.entity.enums.DepartmentStatus;
import com.black.blackincmegastore.users.entity.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;
/**
 * Represents a department that belongs to a branch.
 */

@Entity
@Table(name = "departments")
@SQLDelete(sql = "update departments set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Department extends BaseEntity {

    // Branch that owns this department.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    // Department name.
    @Column(nullable = false, length = 150)
    private String name;

    // Department code, unique within its branch.
    @Column(nullable = false, length = 50)
    private String code;

    // Optional department description.
    @Column(length = 500)
    private String description;

    // Current department lifecycle status.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private DepartmentStatus status = DepartmentStatus.ACTIVE;

    @ManyToMany
    @JoinTable(
            name = "department_employees",
            joinColumns = @JoinColumn(name = "department_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    // Users assigned to this department.
    @Builder.Default
    private List<User> employees = new ArrayList<>();

    // Marks the resource as active.
    public void activate() {
        this.status = DepartmentStatus.ACTIVE;
    }

    // Marks the resource as inactive.
    public void deactivate() {
        this.status = DepartmentStatus.INACTIVE;
    }
}
