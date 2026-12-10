package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.*;
import com.black.blackincmegastore.financials.entity.enums.*;
import com.black.blackincmegastore.financials.repository.*;
import com.black.blackincmegastore.orders.entity.Order;
import com.black.blackincmegastore.orders.entity.enums.OrderStatus;
import com.black.blackincmegastore.orders.entity.enums.OrderType;
import com.black.blackincmegastore.orders.repository.OrderRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Coordinates invoice payment validation, balance posting, reversals, and related locking.
 */

@ApplicationScoped
public class PaymentPostingService {
    // The orders dependency used by this component.
    @Inject OrderRepository orders;
    // The accounts dependency used by this component.
    @Inject BankAccountRepository accounts;
    // The cashiers dependency used by this component.
    @Inject CashierRepository cashiers;
    // The transactions dependency used by this component.
    @Inject TransactionRepository transactions;
    // The payments dependency used by this component.
    @Inject PaymentRepository payments;

    // Locks the payment and invoice before a lifecycle change.
    public <T extends Payment> Optional<T> lockPayment(Long id, BaseRepository<T> repository) {
        Optional<Long> orderId = payments.findOrderId(id);
        if (orderId.isEmpty()) return Optional.empty();
        loadOrder(orderId.get());
        return repository.findByIdForUpdate(id);
    }

    // Registers a payment using this payment method.
    public void register(Payment payment, Long accountId) {
        Order order = loadOrder(payment.getOrderId());
        BigDecimal amount = payment.getAmount();
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2 || amount.precision() - amount.scale() > 13)
            throw new BadRequestException("Payment amount must be positive with at most two decimals");
        if (order.getOrderStatus() == OrderStatus.CANCELLED) throw new BadRequestException("Invoice is cancelled");
        BigDecimal available = order.getTotal().subtract(order.getPaidAmount()).subtract(order.getPendingAmount());
        if (amount.compareTo(available) > 0) throw new BadRequestException("Payment exceeds the unsettled invoice amount");
        payment.setAmount(amount.setScale(2));
        if (payment.getType() != PaymentType.CASH) {
            payment.setBankAccount(accounts.findById(accountId)
                    .orElseThrow(() -> new NotFoundException("Select a bank account")));
        }
        payment.setDirection(order.getOrderType() == OrderType.SELL ? PaymentDirection.RECEIPT : PaymentDirection.PAYOUT);
        payment.setStatus(PaymentStatus.PENDING);
        order.setPendingAmount(order.getPendingAmount().add(amount));
    }

    // Posts the payment to the selected balance and marks it completed.
    public void complete(Payment payment) {
        Order order = loadOrder(payment.getOrderId());
        if (payment.getStatus() != PaymentStatus.PENDING || payment.isPosted())
            throw new BadRequestException("Payment is not pending");
        if (order.getOrderStatus() == OrderStatus.CANCELLED) throw new BadRequestException("Invoice is cancelled");
        if (payment.getDirection() == null || (payment.getType() != PaymentType.CASH && payment.getBankAccount() == null))
            throw new BadRequestException("Legacy payment has no posting account; cancel and register it again");
        moveMoney(payment, false);
        order.setPendingAmount(order.getPendingAmount().subtract(payment.getAmount()));
        order.setPaidAmount(order.getPaidAmount().add(payment.getAmount()));
        payment.setPosted(true);
        payment.setStatus(PaymentStatus.COMPLETED);
    }

    // Releases a pending payment or reverses a completed posting.
    public void release(Payment payment, PaymentStatus status) {
        Order order = loadOrder(payment.getOrderId());
        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            if (payment.isPosted()) moveMoney(payment, true);
            order.setPaidAmount(order.getPaidAmount().subtract(payment.getAmount()));
        } else if (payment.getStatus() == PaymentStatus.PENDING) {
            order.setPendingAmount(order.getPendingAmount().subtract(payment.getAmount()));
        } else {
            throw new BadRequestException("Payment is already closed");
        }
        payment.setPosted(false);
        payment.setStatus(status);
    }

    // Cancels active payments associated with the order.
    public void cancelAll(Order order) {
        var records = payments.findByOrder(order.getId()).stream().filter(payment ->
                payment.getStatus() == PaymentStatus.PENDING || payment.getStatus() == PaymentStatus.COMPLETED).toList();
        records.stream().filter(payment -> payment.getBankAccount() != null).map(payment -> payment.getBankAccount().getId())
                .distinct().sorted().forEach(id -> accounts.findByIdForUpdate(id).orElseThrow());
        records.stream().filter(payment -> payment instanceof CashPayment).map(payment -> ((CashPayment) payment).getCashier().getId())
                .distinct().sorted().forEach(id -> cashiers.findByIdForUpdate(id).orElseThrow());
        for (Payment payment : records) {
            if (payment.getStatus() == PaymentStatus.PENDING || payment.getStatus() == PaymentStatus.COMPLETED)
                release(payment, PaymentStatus.CANCELLED);
        }
    }

    // Locks and loads the invoice or raises HTTP 404.
    private Order loadOrder(Long id) {
        return orders.findByIdForUpdate(id).orElseThrow(() -> new NotFoundException("Invoice " + id + " not found"));
    }

    // Applies or reverses a payment amount on its cashbox or bank account.
    private void moveMoney(Payment payment, boolean reverse) {
        boolean incoming = (payment.getDirection() == PaymentDirection.RECEIPT) != reverse;
        BigDecimal delta = incoming ? payment.getAmount() : payment.getAmount().negate();
        if (payment instanceof CashPayment cash) {
            Cashier cashbox = cashiers.findByIdForUpdate(cash.getCashier().getId()).orElseThrow();
            BigDecimal balance = cashbox.getBalance().add(delta);
            if (balance.signum() < 0) throw new BadRequestException("Insufficient cashbox balance");
            cashbox.setBalance(balance);
            transactions.save(Transaction.builder().cashier(cashbox).amount(payment.getAmount())
                    .transactionType(incoming ? TransactionType.DEPOSIT : TransactionType.WITHDRAW)
                    .paymentId(payment.getId())
                    .description((reverse ? "Reverse payment for invoice " : "Payment for invoice ") + payment.getOrderId()).build());
        } else {
            BankAccount account = accounts.findByIdForUpdate(payment.getBankAccount().getId()).orElseThrow();
            BigDecimal balance = account.getBalance().add(delta);
            if (balance.signum() < 0) throw new BadRequestException("Insufficient bank account balance");
            account.setBalance(balance);
            transactions.save(Transaction.builder().bankAccount(account).amount(payment.getAmount())
                    .transactionType(incoming ? TransactionType.DEPOSIT : TransactionType.WITHDRAW)
                    .paymentId(payment.getId())
                    .description((reverse ? "Reverse payment for invoice " : "Payment for invoice ") + payment.getOrderId()).build());
        }
    }
}
