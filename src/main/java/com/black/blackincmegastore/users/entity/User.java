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
 * Represents an account with credentials, status, roles, and profile.
 */
@Entity
@Table(name = "users")
@SQLDelete(sql = "update users set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class User extends BaseEntity {

    // Unique login name for the account.
    @Column(nullable = false, length = 60)
    private String username;

    // BCrypt-hashed account password.
    @Column(nullable = false, length = 100)
    private String password;

    // Whether the account is allowed to sign in.
    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = true;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    // Roles granted to this account.
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    // Profile associated with this account.
    @OneToOne(mappedBy = "user")
    private Profile profile;
}
