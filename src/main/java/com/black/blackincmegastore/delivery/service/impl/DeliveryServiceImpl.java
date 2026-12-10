package com.black.blackincmegastore.delivery.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.exception.BusinessException;
import com.black.blackincmegastore.delivery.dto.*;
import com.black.blackincmegastore.delivery.entity.*;
import com.black.blackincmegastore.delivery.entity.enums.DeliveryStatus;
import com.black.blackincmegastore.delivery.exception.*;
import com.black.blackincmegastore.delivery.mapper.DeliveryMapper;
import com.black.blackincmegastore.delivery.repository.*;
import com.black.blackincmegastore.delivery.service.DeliveryService;
import com.black.blackincmegastore.orders.entity.Order;
import com.black.blackincmegastore.orders.entity.enums.*;
import com.black.blackincmegastore.orders.repository.OrderRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.hibernate.exception.ConstraintViolationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Implements transactional delivery use cases and keeps linked order shipping data in sync. */
@ApplicationScoped
@Transactional
public class DeliveryServiceImpl implements DeliveryService {
    // Database index name used to identify active tracking-number conflicts.
    private static final String ACTIVE_TRACKING_INDEX = "ux_deliveries_tracking_number_active";

    // Repository for delivery persistence and queries.
    @Inject DeliveryRepository deliveryRepository;
    // Mapper for delivery entities and API DTOs.
    @Inject DeliveryMapper deliveryMapper;
    // Repository used to resolve and validate assigned couriers.
    @Inject CourierRepository courierRepository;
    // Repository used to lock and update an associated order.
    @Inject OrderRepository orders;

    /**
     * Creates or refreshes an order's delivery details before the order is persisted.
     * Pickup orders are marked delivered immediately; courier shipments start preparing.
     *
     * @param order order whose delivery details are being prepared
     * @param address destination address for shipped orders
     * @param courierId selected courier identifier, when applicable
     */
    @Override
    // Creates or refreshes delivery details before persisting the order.
    public void prepareForOrder(Order order, String address, Long courierId) {
        boolean pickup = order.getShippingMethod() == ShippingMethod.PICKUP;
        if (!pickup && (address == null || address.isBlank() || address.length() > 300))
            throw new BadRequestException("Delivery address is required for shipping");
        if (order.getShippingMethod() == ShippingMethod.COURIER && courierId == null)
            throw new BadRequestException("Select a courier");
        Delivery delivery = order.getDelivery();
        if (delivery == null) {
            delivery = Delivery.builder().order(order).trackingNumber("INV-" + UUID.randomUUID()).build();
            order.setDelivery(delivery);
        }
        delivery.setAddress(pickup ? "تحویل حضوری" : address.trim());
        delivery.setCourier(pickup || courierId == null ? null : loadCourier(courierId));
        delivery.setStatus(pickup ? DeliveryStatus.DELIVERED : DeliveryStatus.PREPARING);
        delivery.setSendDate(null);
        if (pickup && delivery.getReceiveDate() == null) delivery.setReceiveDate(LocalDateTime.now());
        if (!pickup) delivery.setReceiveDate(null);
        order.setShippingStatus(pickup ? ShippingStatus.DELIVERED : ShippingStatus.PENDING);
    }

    /**
     * Dispatches a delivery and advances its associated order to the shipped state.
     *
     * @param id delivery identifier
     * @return the updated delivery representation
     */
    @Override
    // Dispatches the delivery and updates its associated order.
    public DeliveryDto send(Long id) {
        Delivery delivery = getForUpdate(id);
        delivery.send();
        if (delivery.getOrder() != null) {
            delivery.getOrder().setShippingStatus(ShippingStatus.SHIPPED);
            delivery.getOrder().setOrderStatus(OrderStatus.CONFIRMED);
        }
        return deliveryMapper.toDto(delivery);
    }

    /**
     * Confirms receipt of a sent delivery and updates the linked order's shipping state.
     *
     * @param id delivery identifier
     * @return the updated delivery representation
     */
    @Override
    // Confirms receipt and updates the associated order status.
    public DeliveryDto confirmDelivery(Long id) {
        Delivery delivery = getForUpdate(id);
        delivery.confirmDelivery();
        if (delivery.getOrder() != null) delivery.getOrder().setShippingStatus(ShippingStatus.DELIVERED);
        return deliveryMapper.toDto(delivery);
    }

    /** {@inheritDoc} */
    @Override
    // Finds deliveries assigned to the specified courier.
    public List<DeliveryDto> findByCourier(Long courierId) {
        return deliveryMapper.toDtoList(deliveryRepository.findByCourier(courierId));
    }

    /** {@inheritDoc} */
    @Override
    // Finds deliveries assigned to the specified courier.
    public PageResult<DeliveryDto> findByCourier(Long courierId, int page, int size) {
        return deliveryRepository.findPageByCourier(courierId, page, size).map(deliveryMapper::toDto);
    }

    /** {@inheritDoc} */
    @Override
    // Finds an active delivery by its tracking number.
    public Optional<DeliveryDto> findByTrackingNumber(String number) {
        return deliveryRepository.findByTrackingNumber(number).map(deliveryMapper::toDto);
    }

    /** {@inheritDoc} */
    @Override
    // Creates a delivery and assigns its requested courier.
    public DeliveryDto create(DeliveryRequest request) {
        checkTrackingNumberIsFree(request, null);
        Delivery delivery = deliveryMapper.toEntity(request);
        delivery.setCourier(request.courierId() == null ? null : loadCourier(request.courierId()));
        DeliveryDto result = deliveryMapper.toDto(deliveryRepository.save(delivery));
        flushAndTranslateTrackingNumberConflict(request.trackingNumber());
        return result;
    }

    /** {@inheritDoc} */
    @Override
    // Finds a delivery by its identifier.
    public Optional<DeliveryDto> findById(Long id) {
        return deliveryRepository.findById(id).map(deliveryMapper::toDto);
    }

    /** {@inheritDoc} */
    @Override
    // Returns all deliveries.
    public List<DeliveryDto> findAll() {
        return deliveryMapper.toDtoList(deliveryRepository.findAll());
    }

    /** {@inheritDoc} */
    @Override
    // Returns a page of deliveries.
    public PageResult<DeliveryDto> findAll(int page, int size) {
        return deliveryRepository.findPage(page, size).map(deliveryMapper::toDto);
    }

    /** {@inheritDoc} */
    @Override
    // Updates a preparing delivery and its courier assignment.
    public Optional<DeliveryDto> update(Long id, DeliveryRequest request) {
        if (deliveryRepository.findById(id).isEmpty()) return Optional.empty();
        Delivery delivery = getForUpdate(id);
        if (delivery.getStatus() != DeliveryStatus.PREPARING) {
            throw new BusinessException("Only a PREPARING delivery can be edited");
        }
        checkTrackingNumberIsFree(request, id);
        deliveryMapper.updateEntity(request, delivery);
        delivery.setCourier(request.courierId() == null ? null : loadCourier(request.courierId()));
        flushAndTranslateTrackingNumberConflict(request.trackingNumber());
        return Optional.of(deliveryMapper.toDto(delivery));
    }

    /** {@inheritDoc} */
    @Override
    // Deletes an eligible delivery that is not linked to an order.
    public Optional<DeliveryDto> deleteById(Long id) {
        if (deliveryRepository.findById(id).isEmpty()) return Optional.empty();
        Delivery delivery = getForUpdate(id);
        if (delivery.getOrder() != null) {
            throw new BusinessException("Cancel the invoice instead of deleting its delivery");
        }
        if (delivery.getStatus() != DeliveryStatus.PREPARING) {
            throw new BusinessException("Only a PREPARING delivery can be deleted");
        }
        deliveryRepository.delete(delivery);
        return Optional.of(deliveryMapper.toDto(delivery));
    }

    /**
     * Locks the linked order, when present, and then locks the delivery for modification.
     * Cancelled orders cannot proceed through delivery operations.
     *
     * @param id delivery identifier
     * @return the locked delivery entity
     * @throws NotFoundException if the delivery does not exist
     */
    // Locks the associated order and delivery before modification.
    private Delivery getForUpdate(Long id) {
        deliveryRepository.findOrderId(id).ifPresent(orderId -> {
            Order order = orders.findByIdForUpdate(orderId).orElseThrow();
            if (order.getOrderStatus() == OrderStatus.CANCELLED) throw new BadRequestException("Invoice is cancelled");
        });
        return deliveryRepository.findByIdForUpdate(id).orElseThrow(() -> new NotFoundException("Delivery " + id + " not found"));
    }

    /**
     * Loads an active courier or raises the delivery package's not-found error.
     *
     * @param id courier identifier
     * @return the active courier
     * @throws CourierNotFoundException if no active courier has the identifier
     */
    // Loads an active courier by identifier.
    private Courier loadCourier(Long id) {
        return courierRepository.findById(id).orElseThrow(() -> new CourierNotFoundException(id));
    }

    /**
     * Checks the active-delivery view for an existing tracking number.
     *
     * @param request proposed delivery data
     * @param currentId current delivery identifier to exclude during updates
     * @throws DuplicateTrackingNumberException if another active delivery uses the number
     */
    // Ensures another active delivery does not use this tracking number.
    private void checkTrackingNumberIsFree(DeliveryRequest request, Long currentId) {
        deliveryRepository.findByTrackingNumber(request.trackingNumber())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> { throw new DuplicateTrackingNumberException(request.trackingNumber()); });
    }

    /**
     * Flushes changes so the partial unique index can detect concurrent duplicates immediately.
     *
     * @param trackingNumber number being persisted, included in a duplicate error
     * @throws DuplicateTrackingNumberException if the active tracking-number index is violated
     */
    // Flushes changes and translates tracking-number constraint conflicts.
    private void flushAndTranslateTrackingNumberConflict(String trackingNumber) {
        try {
            deliveryRepository.flush();
        } catch (ConstraintViolationException exception) {
            if (ACTIVE_TRACKING_INDEX.equalsIgnoreCase(exception.getConstraintName())) {
                throw new DuplicateTrackingNumberException(trackingNumber);
            }
            throw exception;
        }
    }
}
