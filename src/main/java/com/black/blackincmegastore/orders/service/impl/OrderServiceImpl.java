package com.black.blackincmegastore.orders.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.delivery.entity.enums.DeliveryStatus;
import com.black.blackincmegastore.delivery.service.DeliveryService;
import com.black.blackincmegastore.financials.service.impl.InvoicePaymentService;
import com.black.blackincmegastore.financials.service.impl.PaymentPostingService;
import com.black.blackincmegastore.inventories.repository.InventoryRepository;
import com.black.blackincmegastore.orders.dto.*;
import com.black.blackincmegastore.orders.entity.*;
import com.black.blackincmegastore.orders.entity.enums.*;
import com.black.blackincmegastore.orders.exception.*;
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
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.util.*;

@ApplicationScoped
@Transactional
public class OrderServiceImpl implements OrderService {
    @Inject OrderRepository repository;
    @Inject OrderMapper mapper;
    @Inject UserRepository userRepository;
    @Inject ProductRepository productRepository;
    @Inject InventoryRepository inventories;
    @Inject
    OrderInventoryService stock;
    @Inject DeliveryService deliveries;
    @Inject InvoicePaymentService invoicePayments;
    @Inject PaymentPostingService posting;

    @Override
    public OrderDto create(OrderRequest request) {
        stock.lockInventories(request.inventoryId());
        Order order = mapper.toEntity(request);
        prepareOrder(order, request);
        order.setOrderStatus(OrderStatus.NEW);
        deliveries.prepareForOrder(order, request.deliveryAddress(), request.courierId());
        repository.save(order);
        stock.apply(order);
        invoicePayments.register(order.getId(), request.payment());
        return mapper.toDto(order);
    }

    @Override
    public Optional<OrderDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public List<OrderDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    public PageResult<OrderDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Override
    public Optional<OrderDto> update(Long id, OrderRequest request) {
        return repository.findByIdForUpdate(id).map(order -> {
            if (!order.isEditable()) throw new OrderNotEditableException(id.toString());
            if (request.orderType() != order.getOrderType()) throw new BadRequestException("Invoice type cannot be changed");
            stock.lockInventories(order.getInventory() == null ? null : order.getInventory().getId(), request.inventoryId());
            stock.reverse(order);
            mapper.updateEntity(request, order);
            prepareOrder(order, request);
            deliveries.prepareForOrder(order, request.deliveryAddress(), request.courierId());
            stock.apply(order);
            invoicePayments.register(order.getId(), request.payment());
            return mapper.toDto(order);
        });
    }

    @Override
    public Optional<OrderDto> deleteById(Long id) {
        return repository.findByIdForUpdate(id).map(order -> {
            if (order.getOrderStatus() != OrderStatus.NEW) throw new OrderNotEditableException(id.toString());
            cancelOrder(order);
            OrderDto result = mapper.toDto(order);
            repository.delete(order);
            return result;
        });
    }

    @Override
    public Optional<OrderDto> cancel(Long id) {
        return repository.findByIdForUpdate(id).map(order -> {
            cancelOrder(order);
            return mapper.toDto(order);
        });
    }

    private void cancelOrder(Order order) {
        if (!order.isCancellable()) throw new InvalidOrderStatusException("Invoice cannot be cancelled");
        stock.lockInventories(order.getInventory() == null ? null : order.getInventory().getId());
        posting.cancelAll(order);
        stock.reverse(order);
        if (order.getDelivery() != null) order.getDelivery().setStatus(DeliveryStatus.CANCELLED);
        order.setShippingStatus(ShippingStatus.CANCELLED);
        order.setOrderStatus(OrderStatus.CANCELLED);
    }

    @Override
    public Optional<OrderDto> confirm(Long id) {
        return repository.findByIdForUpdate(id).map(order -> {
            if (order.getOrderStatus() != OrderStatus.NEW) throw new InvalidOrderStatusException("Invoice is not new");
            order.setOrderStatus(OrderStatus.CONFIRMED);
            return mapper.toDto(order);
        });
    }

    @Override
    public Optional<OrderDto> ship(Long id) {
        return repository.findByIdForUpdate(id).map(order -> {
            if (order.getDelivery() == null) throw new BadRequestException("Invoice has no delivery");
            deliveries.send(order.getDelivery().getId());
            return mapper.toDto(order);
        });
    }

    @Override
    public Optional<OrderDto> deliver(Long id) {
        return repository.findByIdForUpdate(id).map(order -> {
            if (order.getDelivery() == null) throw new BadRequestException("Invoice has no delivery");
            deliveries.confirmDelivery(order.getDelivery().getId());
            return mapper.toDto(order);
        });
    }

    @Override
    public List<OrderDto> findByCustomer(Long customerId) {
        return mapper.toDtoList(repository.findByCustomer(customerId));
    }

    private void prepareOrder(Order order, OrderRequest request) {
        if (request.customerId() == null || request.inventoryId() == null
                || request.orderType() == null || request.shippingMethod() == null)
            throw new BadRequestException("Customer, inventory, invoice type and delivery method are required");
        order.setCustomer(userRepository.findById(request.customerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found")));
        order.setInventory(inventories.findById(request.inventoryId())
                .orElseThrow(() -> new NotFoundException("Inventory not found")));
        if (request.orderItems() == null || request.orderItems().isEmpty())
            throw new BadRequestException("Order items must not be empty");
        List<OrderItem> lines = new ArrayList<>();
        Set<Long> productIds = new HashSet<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest line : request.orderItems()) {
            if (line == null || line.productId() == null || line.quantity() == null || line.quantity() < 1)
                throw new BadRequestException("Product and a positive quantity are required");
            if (!productIds.add(line.productId())) throw new DuplicateOrderItemException("Duplicate product");
            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found"));
            if (!Boolean.TRUE.equals(product.getIsActive())) throw new InactiveProductException("Product is inactive");
            BigDecimal price = line.unitPrice();
            if (price == null || price.signum() <= 0 || price.scale() > 2 || price.precision() - price.scale() > 13)
                throw new BadRequestException("Unit price must be positive with at most two decimals");
            price = price.setScale(2);
            lines.add(OrderItem.builder().order(order).product(product).quantity(line.quantity()).unitPrice(price).build());
            subtotal = subtotal.add(price.multiply(BigDecimal.valueOf(line.quantity())));
        }
        BigDecimal discount = request.discount() == null ? BigDecimal.ZERO : request.discount();
        if (discount.signum() < 0 || discount.compareTo(subtotal) > 0 || discount.scale() > 2)
            throw new BadRequestException("Discount must be between zero and the invoice subtotal with at most two decimals");
        if (subtotal.precision() - subtotal.scale() > 13) throw new BadRequestException("Invoice total is too large");
        order.getOrderItems().clear();
        order.getOrderItems().addAll(lines);
        order.setDiscount(discount.setScale(2));
        order.setTotal(subtotal.subtract(order.getDiscount()));
    }
}
