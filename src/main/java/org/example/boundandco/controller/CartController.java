package org.example.boundandco.controller;

import org.example.boundandco.model.CartItem;
import org.example.boundandco.service.BookService;
import org.example.boundandco.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final BookService bookService;
    private final CartService cartService;

    public CartController(BookService bookService, CartService cartService) {
        this.bookService = bookService;
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, CartItem> cart = getCart(session);
        model.addAttribute("cartItems", cart.values());
        model.addAttribute("subtotal",   cartService.getSubtotal(cart));
        model.addAttribute("vat",        cartService.getVat(cart));
        model.addAttribute("total",      cartService.getTotal(cart));
        model.addAttribute("totalItems", cartService.getTotalItems(cart));
        return "cart/cart";
    }

    /**
     * Adds a book to the cart then redirects back to where the user was
     * (catalog, book detail, etc.) instead of always going to /cart.
     * Falls back to /catalog if no Referer header is present.
     */
    @PostMapping("/add/{bookId}")
    public String addToCart(@PathVariable Long bookId,
                            HttpSession session,
                            HttpServletRequest request) {
        Map<Long, CartItem> cart = getCart(session);
        cartService.addItem(cart, bookService.findById(bookId));
        session.setAttribute("cart", cart);

        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/catalog");
    }

    @PostMapping("/update/{bookId}")
    public String updateQuantity(@PathVariable Long bookId,
                                 @RequestParam int quantity,
                                 HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        cartService.updateQuantity(cart, bookId, quantity);
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{bookId}")
    public String removeItem(@PathVariable Long bookId, HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        cartService.removeItem(cart, bookId);
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    /**
     * Force-clears the entire session to remove any stale cart data.
     * Visit localhost:8080/cart/reset once, then add books fresh.
     */
    @GetMapping("/reset")
    public String resetCart(HttpSession session) {
        session.invalidate();
        return "redirect:/catalog";
    }

    /**
     * Returns the current cart item count as JSON for the AJAX badge update.
     * Called by the catalog page after a successful add-to-cart fetch.
     */
    @GetMapping("/count")
    @ResponseBody
    public java.util.Map<String, Integer> cartCount(HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        return java.util.Map.of("count", cart.size());
    }

    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCart(HttpSession session) {
        Object raw = session.getAttribute("cart");
        if (raw instanceof Map) {
            try {
                Map<Long, CartItem> cart = (Map<Long, CartItem>) raw;
                // Validate: if any item has quantity > stock sanity limit, reset
                for (CartItem item : cart.values()) {
                    if (item.getQuantity() <= 0 || item.getQuantity() > 99) {
                        item.setQuantity(1);
                    }
                }
                return cart;
            } catch (ClassCastException e) {
                // Stale serialized object — clear and start fresh
                session.removeAttribute("cart");
            }
        }
        Map<Long, CartItem> cart = new LinkedHashMap<>();
        session.setAttribute("cart", cart);
        return cart;
    }
}