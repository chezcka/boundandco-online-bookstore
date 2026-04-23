package org.example.boundandco.service;

import org.example.boundandco.model.Book;
import org.example.boundandco.model.CartItem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Manages the shopping cart stored in the HTTP session.
 * The cart is a Map<bookId, CartItem> passed in from the session.
 */
@Service
public class CartService {

    private static final BigDecimal VAT_RATE = new BigDecimal("0.12");

    /**
     * Adds a book to the cart.
     * - If item exists → increment quantity
     * - If new → initialize with quantity = 1 (handled by CartItem constructor)
     */
    public void addItem(Map<Long, CartItem> cart, Book book) {
        if (cart.containsKey(book.getId())) {
            CartItem existing = cart.get(book.getId());
            existing.setQuantity(existing.getQuantity() + 1);
        } else {
            cart.put(book.getId(), new CartItem(book));
        }
    }

    /**
     * Updates quantity or removes item if quantity <= 0
     */
    public void updateQuantity(Map<Long, CartItem> cart, Long bookId, int quantity) {
        if (quantity <= 0) {
            cart.remove(bookId);
        } else if (cart.containsKey(bookId)) {
            cart.get(bookId).setQuantity(quantity);
        }
    }

    /**
     * Removes a single item from the cart
     */
    public void removeItem(Map<Long, CartItem> cart, Long bookId) {
        cart.remove(bookId);
    }

    /**
     * Clears entire cart
     */
    public void clearCart(Map<Long, CartItem> cart) {
        cart.clear();
    }

    /**
     * Subtotal = sum of item subtotals
     */
    public BigDecimal getSubtotal(Map<Long, CartItem> cart) {
        return cart.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * VAT calculation (12%)
     */
    public BigDecimal getVat(Map<Long, CartItem> cart) {
        return getSubtotal(cart)
                .multiply(VAT_RATE)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Total = subtotal + VAT
     */
    public BigDecimal getTotal(Map<Long, CartItem> cart) {
        return getSubtotal(cart).add(getVat(cart));
    }

    /**
     * Total number of items (sum of quantities)
     */
    public int getTotalItems(Map<Long, CartItem> cart) {
        return cart.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}