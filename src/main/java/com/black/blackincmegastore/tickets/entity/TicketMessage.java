package com.black.blackincmegastore.tickets.entity;

import com.black.blackincmegastore.core.entity.BaseEntity;
import com.black.blackincmegastore.users.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
/**
 * Represents a message sent within a support ticket.
 */

@Entity
@Table(name = "ticket_messages")
@SQLDelete(sql= "update ticket_messages set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder

public class TicketMessage extends BaseEntity{

    // Ticket that contains this message.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    // User who sent this message.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    // Text content of the ticket message.
    @Column(name = "content", nullable = false, length = 2000)
    private String content;
}
