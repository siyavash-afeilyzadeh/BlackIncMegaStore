package com.black.blackincmegastore.tickets.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.tickets.entity.TicketMessage;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
/**
 * Provides persistence queries for ticket messages.
 */

@ApplicationScoped
public class TicketMessageRepository extends BaseRepository<TicketMessage> {

    // Creates a repository for container-managed persistence.
    public TicketMessageRepository(){
    }

    // Creates a repository for container-managed persistence.
    public TicketMessageRepository(EntityManager entityManager){
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<TicketMessage> entityType() {
        return TicketMessage.class;
    }

    // Returns messages belonging to the specified ticket in ID order.
    public List<TicketMessage> findByTicket(Long ticketId){
        return entityManager
                .createQuery("select tm from TicketMessage tm"
                        + " where tm.ticket.id = :ticketId"
                        + " order by tm.id", TicketMessage.class)
                .setParameter("ticketId", ticketId)
                .getResultList();
    }
}
