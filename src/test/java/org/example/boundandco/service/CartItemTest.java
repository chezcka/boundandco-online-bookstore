package org.example.boundandco.service;

import org.example.boundandco.model.Book;
import org.example.boundandco.model.CartItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CartItem")
class CartItemTest {

    private Book book(String price) {
        Book b = new Book();
        b.setId(1L);
        b.setTitle("Test Book");
        b.setAuthor("Author");
        b.setPrice(new BigDecimal(price));
        b.setCoverColor("#2D6A4F");
        b.setCoverAccent("#A8D5BA");
        return b;
    }

    @Test
    @DisplayName("constructor sets quantity to 1")
    void constructor_defaultQuantityIsOne() {
        CartItem item = new CartItem(book("100.00"));
        assertEquals(1, item.getQuantity());
    }

    @Test
    @DisplayName("getSubtotal returns price × quantity")
    void getSubtotal_multipleQty_correctAmount() {
        CartItem item = new CartItem(book("150.00"));
        item.setQuantity(3);
        assertEquals(new BigDecimal("450.00"), item.getSubtotal());
    }

    @Test
    @DisplayName("hasCoverImage returns false when URL is null")
    void hasCoverImage_nullUrl_returnsFalse() {
        CartItem item = new CartItem(book("100.00"));
        assertFalse(item.hasCoverImage());
    }

    @Test
    @DisplayName("hasCoverImage returns true when URL is set")
    void hasCoverImage_validUrl_returnsTrue() {
        Book b = book("100.00");
        b.setCoverImageUrl("https://example.com/cover.jpg");
        CartItem item = new CartItem(b);
        assertTrue(item.hasCoverImage());
    }

    @Test
    @DisplayName("copies coverImageUrl from Book")
    void constructor_copiesCoverImageUrl() {
        Book b = book("100.00");
        b.setCoverImageUrl("https://example.com/cover.jpg");
        CartItem item = new CartItem(b);
        assertEquals("https://example.com/cover.jpg", item.getCoverImageUrl());
    }
}