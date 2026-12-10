package com.black.blackincmegastore.users.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;


/**
 * Stores personal and contact information associated with a user.
 */
@Table(name="profiles")
@Entity
@SQLDelete(sql = "update profiles set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder


public class Profile extends BaseEntity {
    // User first name.
    @Column(name="first_name",nullable = false,length = 30)
    private String firstName;

    // User last name.
    @Column(name="last_name",nullable = false,length = 30)
    private String lastName;

    // User contact phone number.
    @Column(name="phone_number",length = 12)
    private String phoneNumber;

    // User date of birth.
    @Column(name="birth_date")
    private LocalDate birthDate;

    // User address.
    @Column(name="address",length = 100)
    private String address;

    // User associated with this profile.
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

}
