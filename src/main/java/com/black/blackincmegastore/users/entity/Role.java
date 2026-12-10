package com.black.blackincmegastore.users.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a role and the permissions granted through it.
 */
@Entity
@Table(name = "roles")
@SQLDelete(sql = "update roles set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")


@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Role extends BaseEntity {

    // Unique role or permission name.
    @Column(nullable = false,unique = true,length = 50)
    private String name;

    @ManyToMany
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    // Permissions granted by this role.
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>();

}
