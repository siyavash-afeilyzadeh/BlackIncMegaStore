package com.black.blackincmegastore.tickets.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.tickets.dto.TicketDto;
import com.black.blackincmegastore.tickets.dto.TicketRequest;
import com.black.blackincmegastore.tickets.entity.Ticket;
import com.black.blackincmegastore.tickets.entity.enums.TicketStatus;
import com.black.blackincmegastore.tickets.exception.TicketClosedException;
import com.black.blackincmegastore.tickets.exception.UserNotFoundException;
import com.black.blackincmegastore.tickets.mapper.TicketMapper;
import com.black.blackincmegastore.tickets.repository.TicketRepository;
import com.black.blackincmegastore.tickets.service.TicketService;
import com.black.blackincmegastore.users.entity.User;
import com.black.blackincmegastore.users.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
/**
 * Implements ticket creation, updates, status changes, and queries.
 */

@ApplicationScoped
public class TicketServiceImpl implements TicketService {

    // Repository used to persist and query tickets.
    @Inject
    private TicketRepository repository;

    // Mapper used to convert tickets to and from DTOs.
    @Inject
    private TicketMapper mapper;

    // Repository used to resolve ticket owners.
    @Inject
    private UserRepository userRepository;

    @Transactional
    @Override
    // Creates a ticket, assigns its owner, and opens it.
    public TicketDto create(TicketRequest request) {
        Ticket ticket = mapper.toEntity(request);
        ticket.setUser(loadUser(request.userId()));
        ticket.setStatus(TicketStatus.OPEN);

        return mapper.toDto(repository.save(ticket));
    }

    @Transactional
    @Override
    // Looks up a ticket by its identifier.
    public Optional<TicketDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Returns all active tickets.
    public List<TicketDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    // Returns one page of active tickets.
    public PageResult<TicketDto> findAll(int page, int size) {
        List<Ticket> tickets = repository.findAll(page, size);
        List<TicketDto> dtos = mapper.toDtoList(tickets);
        long total = repository.count();

        return PageResult.of(dtos, page, size, total);
    }

    @Transactional
    @Override
    // Updates the subject of an open ticket.
    public Optional<TicketDto> update(Long id, TicketRequest request) {
        Optional<Ticket> ticketOpt = repository.findById(id);

        if (ticketOpt.isEmpty()) {
            return Optional.empty();
        }

        Ticket ticket = ticketOpt.get();
        checkNotClosed(ticket);

        ticket.setSubject(request.subject());

        return Optional.of(mapper.toDto(ticket));
    }

    @Transactional
    @Override
    // Soft-deletes the specified ticket.
    public Optional<TicketDto> deleteById(Long id) {
        return repository.findById(id)
                .map(ticket -> {
                    repository.delete(ticket);
                    return mapper.toDto(ticket);
                });
    }

    @Transactional
    @Override
    // Returns tickets opened by the specified user.
    public List<TicketDto> findByUser(Long userId) {
        return mapper.toDtoList(repository.findByUser(userId));
    }

    @Transactional
    @Override
    // Closes an open ticket.
    public Optional<TicketDto> close(Long id) {
        Optional<Ticket> ticketOpt = repository.findById(id);

        if (ticketOpt.isEmpty()) {
            return Optional.empty();
        }

        Ticket ticket = ticketOpt.get();
        checkNotClosed(ticket);

        ticket.setStatus(TicketStatus.CLOSED);

        return Optional.of(mapper.toDto(ticket));
    }

    // Loads an active user by identifier or raises a business error.
    private User loadUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId, "User"));
    }

    // Rejects ticket operations when the ticket is closed.
    private void checkNotClosed(Ticket ticket) {
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new TicketClosedException(ticket.getId());
        }
    }
}
