package com.black.blackincmegastore.tickets.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.tickets.entity.enums.TicketStatus;
import com.black.blackincmegastore.users.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
/**
 * Represents a support ticket opened by a user.
 */

@Entity
@Table(name = "tickets")
@SQLDelete(sql="update tickets set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder

public class Ticket extends BaseEntity {

    // Subject describing the support request.
    @Column(name = "subject", nullable = false, length = 150)
    private String subject;

    // User who opened the ticket.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Current lifecycle status of the ticket.
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TicketStatus status;
}
