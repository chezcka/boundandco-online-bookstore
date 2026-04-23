package org.example.boundandco.service;

import org.example.boundandco.model.Book;
import org.example.boundandco.model.CartItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CartService")
class CartServiceTest {

    private CartService cartService;
    private Map<Long, CartItem> cart;

    @BeforeEach
    void setUp() {
        cartService = new CartService();
        cart        = new LinkedHashMap<>();
    }

    private Book book(Long id, String title, String price) {
        Book b = new Book();
        b.setId(id);
        b.setTitle(title);
        b.setAuthor("Author");
        b.setPrice(new BigDecimal(price));
        b.setCoverColor("#2D6A4F");
        b.setCoverAccent("#A8D5BA");
        return b;
    }

    @Nested
    @DisplayName("addItem()")
    class AddItem {

        @Test
        @DisplayName("adds new item with quantity 1")
        void addItem_newBook_quantityIsOne() {
            cartService.addItem(cart, book(1L, "Ikigai", "350.00"));

            assertEquals(1, cart.size());
            assertEquals(1, cart.get(1L).getQuantity());
        }

        @Test
        @DisplayName("increments quantity for existing item")
        void addItem_existingBook_incrementsQuantity() {
            cartService.addItem(cart, book(1L, "Ikigai", "350.00"));
            cartService.addItem(cart, book(1L, "Ikigai", "350.00"));

            assertEquals(1, cart.size());
            assertEquals(2, cart.get(1L).getQuantity());
        }

        @Test
        @DisplayName("adds multiple different books separately")
        void addItem_differentBooks_addedSeparately() {
            cartService.addItem(cart, book(1L, "Book A", "100.00"));
            cartService.addItem(cart, book(2L, "Book B", "200.00"));

            assertEquals(2, cart.size());
        }
    }

    @Nested
    @DisplayName("updateQuantity()")
    class UpdateQuantity {

        @Test
        @DisplayName("updates quantity of existing item")
        void updateQuantity_existingItem_updatesQty() {
            cartService.addItem(cart, book(1L, "Ikigai", "350.00"));
            cartService.updateQuantity(cart, 1L, 5);

            assertEquals(5, cart.get(1L).getQuantity());
        }

        @Test
        @DisplayName("removes item when quantity set to zero")
        void updateQuantity_zeroQty_removesItem() {
            cartService.addItem(cart, book(1L, "Ikigai", "350.00"));
            cartService.updateQuantity(cart, 1L, 0);

            assertFalse(cart.containsKey(1L));
        }

        @Test
        @DisplayName("removes item when quantity is negative")
        void updateQuantity_negativeQty_removesItem() {
            cartService.addItem(cart, book(1L, "Ikigai", "350.00"));
            cartService.updateQuantity(cart, 1L, -1);

            assertFalse(cart.containsKey(1L));
        }
    }

    @Nested
    @DisplayName("removeItem()")
    class RemoveItem {

        @Test
        @DisplayName("removes specified item from cart")
        void removeItem_existingItem_removed() {
            cartService.addItem(cart, book(1L, "Book A", "100.00"));
            cartService.addItem(cart, book(2L, "Book B", "200.00"));
            cartService.removeItem(cart, 1L);

            assertFalse(cart.containsKey(1L));
            assertTrue(cart.containsKey(2L));
        }
    }

    @Nested
    @DisplayName("getSubtotal()")
    class GetSubtotal {

        @Test
        @DisplayName("calculates correct subtotal")
        void getSubtotal_multipleItems_correctTotal() {
            cartService.addItem(cart, book(1L, "Book A", "100.00"));
            cartService.addItem(cart, book(1L, "Book A", "100.00")); // qty = 2
            cartService.addItem(cart, book(2L, "Book B", "50.00"));  // qty = 1

            BigDecimal subtotal = cartService.getSubtotal(cart);
            assertEquals(new BigDecimal("250.00"), subtotal);
        }

        @Test
        @DisplayName("returns zero for empty cart")
        void getSubtotal_emptyCart_returnsZero() {
            assertEquals(BigDecimal.ZERO, cartService.getSubtotal(cart));
        }
    }

    @Nested
    @DisplayName("getVat()")
    class GetVat {

        @Test
        @DisplayName("calculates 12% VAT correctly")
        void getVat_correctVatAmount() {
            cartService.addItem(cart, book(1L, "Book", "100.00"));
            BigDecimal vat = cartService.getVat(cart);
            assertEquals(new BigDecimal("12.00"), vat);
        }
    }

    @Nested
    @DisplayName("getTotal()")
    class GetTotal {

        @Test
        @DisplayName("returns subtotal plus VAT")
        void getTotal_subtotalPlusVat() {
            cartService.addItem(cart, book(1L, "Book", "100.00"));
            BigDecimal total = cartService.getTotal(cart);
            assertEquals(new BigDecimal("112.00"), total);
        }
    }

    @Nested
    @DisplayName("getTotalItems()")
    class GetTotalItems {

        @Test
        @DisplayName("sums quantities across all items")
        void getTotalItems_sumsQuantities() {
            cartService.addItem(cart, book(1L, "Book A", "100.00"));
            cartService.addItem(cart, book(1L, "Book A", "100.00")); // qty=2
            cartService.addItem(cart, book(2L, "Book B", "50.00"));  // qty=1

            assertEquals(3, cartService.getTotalItems(cart));
        }
    }
}