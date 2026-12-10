package com.black.blackincmegastore.delivery.service.impl;


import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.delivery.dto.CourierDto;
import com.black.blackincmegastore.delivery.dto.CourierRequest;
import com.black.blackincmegastore.delivery.entity.Courier;
import com.black.blackincmegastore.delivery.exception.DuplicateCourierEmailException;
import com.black.blackincmegastore.delivery.exception.CourierInUseException;
import com.black.blackincmegastore.delivery.mapper.CourierMapper;
import com.black.blackincmegastore.delivery.repository.CourierRepository;
import com.black.blackincmegastore.delivery.repository.DeliveryRepository;
import com.black.blackincmegastore.delivery.service.CourierService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/** Implements courier CRUD operations, validation, and delivery-reference checks. */
@ApplicationScoped
public class CourierServiceImpl implements CourierService {
    // Repository for courier persistence and lookups.
    @Inject
    private CourierRepository courierRepository;
    // Repository used to prevent deleting couriers still referenced by deliveries.
    @Inject
    private DeliveryRepository deliveryRepository;
    // Mapper for courier entities and API DTOs.
    @Inject
    private CourierMapper courierMapper;

    /** Creates a courier after checking that its email is not already assigned. */
    @Transactional
    /** {@inheritDoc} */
    @Override
    // Creates a resource from the validated request.
    public CourierDto create(CourierRequest request) {
        checkEmailIsFree(request, null);
        Courier courier = courierMapper.toEntity(request);
        return courierMapper.toDto(courierRepository.save(courier));
    }

    /** {@inheritDoc} */
    @Override
    // Finds an entity by its identifier.
    public Optional<CourierDto> findById(Long id) {
        return courierRepository.findById(id).map(courierMapper::toDto);
    }

    /** {@inheritDoc} */
    @Override
    // Returns all entities in identifier order.
    public List<CourierDto> findAll() {
        return courierMapper.toDtoList(courierRepository.findAll());
    }

    /** {@inheritDoc} */
    @Override
    // Returns all entities in identifier order.
    public PageResult<CourierDto> findAll(int page, int size) {
        return courierRepository.findPage(page, size).map(courierMapper::toDto);
    }

    @Transactional
    @Override
    // Updates the courier and validates its email address.
    public Optional<CourierDto> update(Long id, CourierRequest request) {
        return courierRepository.findById(id)
                .map(courier -> {
                    checkEmailIsFree(request, id);
                    courierMapper.updateEntity(request, courier);
                    return courierMapper.toDto(courierRepository.update(courier));
                });
    }

    @Transactional
    @Override
    // Deletes a courier when no delivery still references it.
    public Optional<CourierDto> deleteById(Long id) {
        return courierRepository.findById(id)
                .map(courier -> {
                    if (deliveryRepository.countAllByCourier(id) > 0) {
                        throw new CourierInUseException(id);
                    }
                    courierRepository.delete(courier);
                    return courierMapper.toDto(courier);
                });
    }

    /**
     * Ensures that another active courier does not already use the requested email.
     *
     * @param request proposed courier data
     * @param currentId current courier identifier to exclude during updates
     * @throws DuplicateCourierEmailException if another courier uses the email
     */
    // Ensures another active courier does not use the requested email.
    private void checkEmailIsFree(CourierRequest request, Long currentId) {
        courierRepository.findByEmail(request.email())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateCourierEmailException(request.email());
                });
    }
}
