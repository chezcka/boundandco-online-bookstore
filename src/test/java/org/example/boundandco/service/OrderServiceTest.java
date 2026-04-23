package org.example.boundandco.service;

import org.example.boundandco.model.*;
import org.example.boundandco.repository.BookRepository;
import org.example.boundandco.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("OrderService")
class OrderServiceTest {

    private OrderRepository orderRepository;
    private BookRepository  bookRepository;
    private OrderService    orderService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        bookRepository  = mock(BookRepository.class);
        orderService    = new OrderService(orderRepository, bookRepository);
    }

    private CartItem cartItem(Long bookId, String price, int qty) {
        Book book = new Book();
        book.setId(bookId);
        book.setTitle("Book " + bookId);
        book.setAuthor("Author");
        book.setPrice(new BigDecimal(price));
        book.setCoverColor("#2D6A4F");
        book.setCoverAccent("#A8D5BA");

        CartItem item = new CartItem(book);
        item.setQuantity(qty);
        return item;
    }

    @Nested
    @DisplayName("placeOrder()")
    class PlaceOrder {

        @Test
        @DisplayName("creates order and reduces stock for each cart item")
        void placeOrder_validCart_savesOrderAndReducesStock() {
            User user = new User();
            user.setEmail("chez@test.com");

            Book book = new Book();
            book.setId(1L);
            book.setStockQuantity(10);
            book.setPrice(new BigDecimal("350.00"));

            Map<Long, CartItem> cart = new LinkedHashMap<>();
            cart.put(1L, cartItem(1L, "350.00", 2));

            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            Order order = orderService.placeOrder(user, cart);

            assertNotNull(order);
            assertEquals(user, order.getUser());
            // Stock should have decreased
            assertEquals(8, book.getStockQuantity());
            verify(orderRepository).save(any(Order.class));
        }

        @Test
        @DisplayName("throws when cart is empty")
        void placeOrder_emptyCart_throws() {
            User user = new User();
            assertThrows(IllegalStateException.class,
                    () -> orderService.placeOrder(user, new LinkedHashMap<>()));
        }
    }

    @Nested
    @DisplayName("updateStatus()")
    class UpdateStatus {

        @Test
        @DisplayName("updates order status")
        void updateStatus_validOrder_updatesStatus() {
            Order order = new Order();
            order.setStatus(OrderStatus.PROCESSING);
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            orderService.updateStatus(1L, OrderStatus.SHIPPED);
            assertEquals(OrderStatus.SHIPPED, order.getStatus());
        }

        @Test
        @DisplayName("throws when order not found")
        void updateStatus_notFound_throws() {
            when(orderRepository.findById(99L)).thenReturn(Optional.empty());
            assertThrows(IllegalArgumentException.class,
                    () -> orderService.updateStatus(99L, OrderStatus.SHIPPED));
        }
    }

    @Nested
    @DisplayName("countByStatus()")
    class CountByStatus {

        @Test
        @DisplayName("returns count from repository")
        void countByStatus_delegatesToRepository() {
            when(orderRepository.countByStatus(OrderStatus.PROCESSING)).thenReturn(3L);
            assertEquals(3L, orderService.countByStatus(OrderStatus.PROCESSING));
        }
    }
}