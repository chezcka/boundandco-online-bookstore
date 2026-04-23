package org.example.boundandco.service;

import org.example.boundandco.model.*;
import org.example.boundandco.repository.BookRepository;
import org.example.boundandco.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private static final BigDecimal VAT_RATE = new BigDecimal("0.12");

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;

    public OrderService(OrderRepository orderRepository, BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
    }

    // ── User: place an order ──────────────────────────────────────────────
    @Transactional
    public Order placeOrder(User user, Map<Long, CartItem> cart) {

        if (cart.isEmpty()) {
            throw new IllegalStateException("Cannot place an empty order.");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setStatus(OrderStatus.PROCESSING);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem cartItem : cart.values()) {

            Book book = bookRepository.findById(cartItem.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("Book not found: " + cartItem.getBookId()));

            // ── STOCK VALIDATION ─────────────────────────────────────
            if (book.getStockQuantity() < cartItem.getQuantity()) {
                throw new IllegalStateException(
                        "Insufficient stock for: " + book.getTitle()
                );
            }

            // ── DEDUCT STOCK ─────────────────────────────────────────
            book.setStockQuantity(
                    book.getStockQuantity() - cartItem.getQuantity()
            );

            // JPA will persist this automatically because entity is managed
            // bookRepository.save(book); // optional, not required

            // ── CREATE ORDER ITEM ────────────────────────────────────
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setBook(book);
            item.setQuantity(cartItem.getQuantity());
            item.setUnitPrice(cartItem.getPrice());

            order.getItems().add(item);

            subtotal = subtotal.add(cartItem.getSubtotal());
        }

        BigDecimal vat = subtotal.multiply(VAT_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        order.setTotalAmount(subtotal.add(vat));

        return orderRepository.save(order);
    }

    // ── User: order history ───────────────────────────────────────────────
    public List<Order> getOrderHistory(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    // ── Admin: all orders ─────────────────────────────────────────────────
    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    // ── Admin: get single order ──────────────────────────────────────────
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
    }

    // ── Admin: update order status ────────────────────────────────────────
    @Transactional
    public Order updateStatus(Long orderId, OrderStatus newStatus) {
        Order order = findById(orderId);
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    // ── Admin: dashboard stats ────────────────────────────────────────────
    public long countAll() {
        return orderRepository.count();
    }

    public long countByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    public BigDecimal totalRevenue() {
        return orderRepository.sumTotalRevenue();
    }

    // ── Helper ────────────────────────────────────────────────────────────
    private String generateOrderNumber() {
        String year = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"));
        return "#BC-" + year + "-" + String.format("%04d", (int) (Math.random() * 9000) + 1000);
    }
}