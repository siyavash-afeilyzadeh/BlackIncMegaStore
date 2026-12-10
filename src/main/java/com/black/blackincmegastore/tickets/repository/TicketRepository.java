package com.black.blackincmegastore.tickets.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.tickets.entity.Ticket;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
/**
 * Provides persistence queries for tickets.
 */

@ApplicationScoped
public class TicketRepository extends BaseRepository<Ticket> {

    // Creates a repository for container-managed persistence.
    public TicketRepository() {
    }

    // Creates a repository for container-managed persistence.
    public TicketRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Ticket> entityType() {
        return Ticket.class;
    }

    // Returns tickets opened by the specified user.
    public List<Ticket> findByUser(Long userId) {
        return entityManager
                .createQuery("select t from Ticket t"
                        + " where t.user.id = :userId"
                        + " order by t.id", Ticket.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    //  Sort by Last Updated Ticket
    public List<Ticket> findByUserLastUpdated(Long userId) {
        return entityManager
                .createQuery("select t from Ticket t"
                        + " where t.user.id = :userId"
                        + " order by t.updatedAt desc", Ticket.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
