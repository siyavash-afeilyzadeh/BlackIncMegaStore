package com.black.blackincmegastore.tickets.service.impl;

import com.black.blackincmegastore.tickets.dto.TicketMessageDto;
import com.black.blackincmegastore.tickets.dto.TicketMessageRequest;
import com.black.blackincmegastore.tickets.entity.Ticket;
import com.black.blackincmegastore.tickets.entity.TicketMessage;
import com.black.blackincmegastore.tickets.entity.enums.TicketStatus;
import com.black.blackincmegastore.tickets.exception.TicketClosedException;
import com.black.blackincmegastore.tickets.exception.UserNotFoundException;
import com.black.blackincmegastore.tickets.mapper.TicketMessageMapper;
import com.black.blackincmegastore.tickets.repository.TicketMessageRepository;
import com.black.blackincmegastore.tickets.repository.TicketRepository;
import com.black.blackincmegastore.tickets.service.TicketMessageService;
import com.black.blackincmegastore.users.entity.User;
import com.black.blackincmegastore.users.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
/**
 * Implements ticket message operations and sender validation.
 */

@ApplicationScoped
public class TicketMessageServiceImpl implements TicketMessageService {

    // Repository used to persist and query ticket messages.
    @Inject
    private TicketMessageRepository repository;

    // Mapper used to convert ticket messages to and from DTOs.
    @Inject
    private TicketMessageMapper mapper;

    // Repository used to persist and query tickets.
    @Inject
    private TicketRepository ticketRepository;

    // Repository used to resolve ticket users and message senders.
    @Inject
    private UserRepository userRepository;

    @Override
    @Transactional
    // Returns messages belonging to the specified ticket in ID order.
    public List<TicketMessageDto> findByTicket(Long ticketId) {
        return mapper.toDtoList(repository.findByTicket(ticketId));
    }

    @Override
    @Transactional
    // Adds a message to the specified ticket.
    public Optional<TicketMessageDto> addMessage(
            Long ticketId,
            TicketMessageRequest request
    ) {
        return ticketRepository.findById(ticketId)
                .map(ticket -> {
                    checkNotClosed(ticket);

                    User sender = loadUser(request.senderId());

                    if (!Objects.equals(sender.getId(), ticket.getUser().getId())) {
                        ticket.setStatus(TicketStatus.IN_PROGRESS);
                    }

                    TicketMessage message = mapper.toEntity(request);
                    message.setTicket(ticket);
                    message.setSender(sender);

                    return mapper.toDto(repository.save(message));
                });
    }

    // Loads an active user by identifier or raises a business error.
    private User loadUser(Long senderId) {
        return userRepository.findById(senderId)
                .orElseThrow(() -> new UserNotFoundException(senderId, "Sender"));
    }

    // Rejects ticket operations when the ticket is closed.
    private void checkNotClosed(Ticket ticket) {
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new TicketClosedException(ticket.getId());
        }
    }
}
