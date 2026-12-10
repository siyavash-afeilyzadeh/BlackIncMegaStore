package com.black.blackincmegastore.orders.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.delivery.entity.enums.DeliveryStatus;
import com.black.blackincmegastore.delivery.service.DeliveryService;
import com.black.blackincmegastore.orders.dto.OrderDto;
import com.black.blackincmegastore.orders.dto.OrderItemRequest;
import com.black.blackincmegastore.orders.dto.OrderRequest;
import com.black.blackincmegastore.orders.entity.Order;
import com.black.blackincmegastore.orders.entity.OrderItem;
import com.black.blackincmegastore.orders.entity.enums.OrderStatus;
import com.black.blackincmegastore.orders.entity.enums.ShippingStatus;
import com.black.blackincmegastore.orders.exception.CustomerNotFoundException;
import com.black.blackincmegastore.orders.exception.DuplicateOrderItemException;
import com.black.blackincmegastore.orders.exception.InactiveProductException;
import com.black.blackincmegastore.orders.exception.InvalidOrderStatusException;
import com.black.blackincmegastore.orders.exception.OrderNotEditableException;
import com.black.blackincmegastore.orders.exception.ProductNotFoundException;
import com.black.blackincmegastore.orders.mapper.OrderMapper;
import com.black.blackincmegastore.orders.repository.OrderRepository;
import com.black.blackincmegastore.orders.service.OrderService;
import com.black.blackincmegastore.products.entity.Product;
import com.black.blackincmegastore.products.repository.ProductRepository;
import com.black.blackincmegastore.users.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
/**
 * Implements order validation, totals, status changes, and delivery coordination.
 */

@ApplicationScoped
@Transactional
public class OrderServiceImpl implements OrderService {

    // Repository used to persist and lock orders.
    @Inject
    OrderRepository repository;

    // Mapper used to convert order entities and DTOs.
    @Inject
    OrderMapper mapper;

    // Repository used to resolve order customers.
    @Inject
    UserRepository userRepository;

    // Repository used to resolve ordered products.
    @Inject
    ProductRepository productRepository;

    // Service used to prepare and advance order deliveries.
    @Inject
    DeliveryService deliveries;

    @Override
    // Creates an order, calculates its totals, and prepares its delivery.
    public OrderDto create(OrderRequest request) {

        Order order = mapper.toEntity(request);

        prepareOrder(order, request);

        order.setOrderStatus(OrderStatus.NEW);
        order.setShippingStatus(ShippingStatus.PENDING);

        deliveries.prepareForOrder(
                order,
                request.deliveryAddress(),
                request.courierId()
        );

        repository.save(order);

        return mapper.toDto(order);
    }

    @Override
    // Looks up an order by its identifier.
    public Optional<OrderDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    // Returns all active orders.
    public List<OrderDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    // Returns all active orders.
    public PageResult<OrderDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Override
    // Updates an order that is still editable.
    public Optional<OrderDto> update(Long id, OrderRequest request) {

        return repository.findByIdForUpdate(id).map(order -> {

            if (!order.isEditable()) {
                throw new OrderNotEditableException(id.toString());
            }

            mapper.updateEntity(request, order);

            prepareOrder(order, request);

            deliveries.prepareForOrder(
                    order,
                    request.deliveryAddress(),
                    request.courierId()
            );

            return mapper.toDto(order);
        });
    }

    @Override
    // Deletes an order that is still editable.
    public Optional<OrderDto> deleteById(Long id) {

        return repository.findByIdForUpdate(id).map(order -> {

            if (!order.isEditable()) {
                throw new OrderNotEditableException(id.toString());
            }

            OrderDto result = mapper.toDto(order);

            repository.delete(order);

            return result;
        });
    }

    @Override
    // Cancels a new order and its delivery.
    public Optional<OrderDto> cancel(Long id) {

        return repository.findByIdForUpdate(id).map(order -> {

            cancelOrder(order);

            return mapper.toDto(order);
        });
    }

    // Cancels the order and marks any associated delivery cancelled.
    private void cancelOrder(Order order) {

        if (!order.isCancellable()) {
            throw new InvalidOrderStatusException("Only NEW invoices can be cancelled");
        }

        if (order.getDelivery() != null) {
            order.getDelivery().setStatus(DeliveryStatus.CANCELLED);
        }

        order.setShippingStatus(ShippingStatus.CANCELLED);
        order.setOrderStatus(OrderStatus.CANCELLED);
    }

    @Override
    // Confirms a new order.
    public Optional<OrderDto> confirm(Long id) {

        return repository.findByIdForUpdate(id).map(order -> {

            if (order.getOrderStatus() != OrderStatus.NEW) {
                throw new InvalidOrderStatusException("Only NEW invoices can be confirmed");
            }

            order.setOrderStatus(OrderStatus.CONFIRMED);

            return mapper.toDto(order);
        });
    }

    @Override
    // Ships a confirmed order whose shipping is pending.
    public Optional<OrderDto> ship(Long id) {

        return repository.findByIdForUpdate(id).map(order -> {

            if (order.getOrderStatus() != OrderStatus.CONFIRMED
                    || order.getShippingStatus() != ShippingStatus.PENDING) {

                throw new InvalidOrderStatusException(
                        "Only CONFIRMED invoices with PENDING shipping status can be shipped"
                );
            }

            if (order.getDelivery() == null) {
                throw new BadRequestException("Invoice has no delivery");
            }

            deliveries.send(order.getDelivery().getId());

            order.setShippingStatus(ShippingStatus.SHIPPED);

            return mapper.toDto(order);
        });
    }

    @Override
    // Confirms delivery for an order that has shipped.
    public Optional<OrderDto> deliver(Long id) {

        return repository.findByIdForUpdate(id).map(order -> {

            if (order.getShippingStatus() != ShippingStatus.SHIPPED) {
                throw new InvalidOrderStatusException(
                        "Only SHIPPED invoices can be delivered"
                );
            }

            if (order.getDelivery() == null) {
                throw new BadRequestException("Invoice has no delivery");
            }

            deliveries.confirmDelivery(order.getDelivery().getId());

            order.setShippingStatus(ShippingStatus.DELIVERED);

            return mapper.toDto(order);
        });
    }

    @Override
    // Returns orders belonging to the specified customer.
    public List<OrderDto> findByCustomer(Long customerId) {
        return mapper.toDtoList(repository.findByCustomer(customerId));
    }

    // Validates the customer and product lines and calculates order totals.
    private void prepareOrder(Order order, OrderRequest request) {

        if (request.customerId() == null
                || request.orderType() == null
                || request.shippingMethod() == null) {

            throw new BadRequestException(
                    "Customer, invoice type and shipping method are required"
            );
        }

        order.setCustomer(
                userRepository.findById(request.customerId())
                        .orElseThrow(() ->
                                new CustomerNotFoundException("Customer not found"))
        );

        if (request.orderItems() == null || request.orderItems().isEmpty()) {
            throw new BadRequestException("Order items must not be empty");
        }

        List<OrderItem> lines = new ArrayList<>();
        Set<Long> productIds = new HashSet<>();

        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItemRequest line : request.orderItems()) {

            if (line == null
                    || line.productId() == null
                    || line.quantity() == null
                    || line.quantity() <= 0) {

                throw new BadRequestException(
                        "Product and a positive quantity are required"
                );
            }

            if (!productIds.add(line.productId())) {
                throw new DuplicateOrderItemException("Duplicate product in invoice");
            }

            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() ->
                            new ProductNotFoundException("Product not found"));

            if (!Boolean.TRUE.equals(product.getIsActive())) {
                throw new InactiveProductException("Product is inactive");
            }

            BigDecimal price = product.getPrice();

            if (price == null || price.signum() < 0 || price.scale() > 2) {
                throw new BadRequestException("Product price is invalid");
            }

            price = price.setScale(2);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(line.quantity())
                    .unitPrice(price)
                    .build();

            lines.add(item);

            subtotal = subtotal.add(
                    price.multiply(BigDecimal.valueOf(line.quantity()))
            );
        }

        if (subtotal.precision() - subtotal.scale() > 13) {
            throw new BadRequestException("Invoice subtotal is too large");
        }

        BigDecimal discount = request.discount() == null
                ? BigDecimal.ZERO
                : request.discount();

        if (discount.signum() < 0
                || discount.scale() > 2
                || discount.compareTo(subtotal) > 0) {

            throw new BadRequestException(
                    "Discount must be between zero and the invoice subtotal with at most two decimals"
            );
        }

        order.getOrderItems().clear();
        order.getOrderItems().addAll(lines);

        order.setDiscount(discount.setScale(2));
        order.setTotal(subtotal.subtract(order.getDiscount()));
    }
}
