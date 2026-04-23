package org.example.boundandco.controller;

import org.example.boundandco.model.CartItem;
import org.example.boundandco.model.User;
import org.example.boundandco.service.OrderService;
import org.example.boundandco.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Map;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String orderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        model.addAttribute("orders", orderService.getOrderHistory(user));
        return "orders/orders";
    }

    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails userDetails,
                           HttpSession session,
                           RedirectAttributes flash) {
        @SuppressWarnings("unchecked")
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            flash.addFlashAttribute("errorMessage", "Your cart is empty.");
            return "redirect:/cart";
        }
        User user = userService.findByEmail(userDetails.getUsername());
        orderService.placeOrder(user, cart);
        session.removeAttribute("cart");
        flash.addFlashAttribute("successMessage", "Order placed! Thank you for shopping at Bound and Co.");
        return "redirect:/orders";
    }
}