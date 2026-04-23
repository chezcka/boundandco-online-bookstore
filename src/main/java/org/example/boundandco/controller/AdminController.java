package org.example.boundandco.controller;

import org.example.boundandco.dto.BookFormRequest;
import org.example.boundandco.model.OrderStatus;
import org.example.boundandco.service.BookService;
import org.example.boundandco.service.OrderService;
import org.example.boundandco.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookService bookService;
    private final OrderService orderService;
    private final UserService userService;
    private static final int ADMIN_PAGE_SIZE = 10;

    public AdminController(BookService bookService,
                           OrderService orderService,
                           UserService userService) {
        this.bookService  = bookService;
        this.orderService = orderService;
        this.userService  = userService;
    }

    @GetMapping
    public String adminRoot() { return "redirect:/admin/dashboard"; }

    // ── Dashboard ─────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalBooks",      bookService.countAll());
        model.addAttribute("totalOrders",     orderService.countAll());
        model.addAttribute("totalUsers",      userService.countAll());
        model.addAttribute("totalRevenue",    orderService.totalRevenue());
        model.addAttribute("processingCount", orderService.countByStatus(OrderStatus.PROCESSING));
        model.addAttribute("shippedCount",    orderService.countByStatus(OrderStatus.SHIPPED));
        model.addAttribute("deliveredCount",  orderService.countByStatus(OrderStatus.DELIVERED));
        model.addAttribute("cancelledCount",  orderService.countByStatus(OrderStatus.CANCELLED));
        model.addAttribute("recentOrders",    orderService.getAllOrders().stream().limit(5).toList());
        return "admin/dashboard";
    }

    // ── Books ─────────────────────────────────────────────────
    @GetMapping("/books")
    public String listBooks(@RequestParam(defaultValue = "0") int page, Model model) {
        bookService.syncArchiveState();
        var booksPage = bookService.getPagedBooksAdmin(page, ADMIN_PAGE_SIZE);
        model.addAttribute("books",       booksPage.getContent());
        model.addAttribute("currentPage", booksPage.getNumber());
        model.addAttribute("totalPages",  booksPage.getTotalPages());
        model.addAttribute("totalItems",  booksPage.getTotalElements());
        return "admin/books/list";
    }

    @GetMapping("/books/new")
    public String newBookForm(Model model) {
        model.addAttribute("bookForm", new BookFormRequest());
        model.addAttribute("isEdit", false);
        return "admin/books/form";
    }

    @PostMapping("/books/new")
    public String createBook(@Valid @ModelAttribute("bookForm") BookFormRequest form,
                             BindingResult result, RedirectAttributes flash, Model model) {
        if (result.hasErrors()) { model.addAttribute("isEdit", false); return "admin/books/form"; }
        bookService.createBook(form);
        flash.addFlashAttribute("successMessage", "Book added successfully.");
        return "redirect:/admin/books";
    }

    @GetMapping("/books/{id}/edit")
    public String editBookForm(@PathVariable Long id, Model model) {
        var book = bookService.findById(id);
        BookFormRequest form = new BookFormRequest();
        form.setTitle(book.getTitle());
        form.setAuthor(book.getAuthor());
        form.setDescription(book.getDescription());
        form.setPrice(book.getPrice());
        form.setCategory(book.getCategory());
        form.setCoverColor(book.getCoverColor());
        form.setCoverAccent(book.getCoverAccent());
        form.setCoverImageUrl(book.getCoverImageUrl());
        form.setStockQuantity(book.getStockQuantity());
        form.setRating(book.getRating());
        model.addAttribute("bookForm", form);
        model.addAttribute("bookId", id);
        model.addAttribute("isEdit", true);
        return "admin/books/form";
    }

    @PostMapping("/books/{id}/edit")
    public String updateBook(@PathVariable Long id,
                             @Valid @ModelAttribute("bookForm") BookFormRequest form,
                             BindingResult result, RedirectAttributes flash, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("bookId", id);
            model.addAttribute("isEdit", true);
            return "admin/books/form";
        }
        bookService.updateBook(id, form);
        flash.addFlashAttribute("successMessage", "Book updated successfully.");
        return "redirect:/admin/books";
    }

    @PostMapping("/books/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes flash) {
        try {
            bookService.deleteBook(id);
            flash.addFlashAttribute("successMessage", "Book deleted.");
        } catch (IllegalStateException e) {
            flash.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/books";
    }

    @PostMapping("/books/{id}/archive")
    public String toggleArchive(@PathVariable Long id, RedirectAttributes flash) {
        var book = bookService.toggleArchive(id);
        flash.addFlashAttribute("successMessage",
                book.isArchived() ? "Book archived." : "Book restored to catalog.");
        return "redirect:/admin/books";
    }

    // ── Orders ────────────────────────────────────────────────
    @GetMapping("/orders")
    public String listOrders(@RequestParam(required = false) String status, Model model) {
        if (status != null && !status.isBlank()) {
            try {
                OrderStatus os = OrderStatus.valueOf(status.toUpperCase());
                model.addAttribute("orders", orderService.getOrdersByStatus(os));
                model.addAttribute("selectedStatus", status.toUpperCase());
            } catch (IllegalArgumentException e) {
                model.addAttribute("orders", orderService.getAllOrders());
                model.addAttribute("selectedStatus", "ALL");
            }
        } else {
            model.addAttribute("orders", orderService.getAllOrders());
            model.addAttribute("selectedStatus", "ALL");
        }
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders/list";
    }

    @GetMapping("/orders/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders/detail";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status, RedirectAttributes flash) {
        try {
            OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
            orderService.updateStatus(id, newStatus);
            flash.addFlashAttribute("successMessage", "Order status updated to " + newStatus + ".");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("errorMessage", "Invalid status: " + status);
        }
        return "redirect:/admin/orders/" + id;
    }

    // ── Users ─────────────────────────────────────────────────
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users/list";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes flash) {
        userService.deleteUser(id);
        flash.addFlashAttribute("successMessage", "User removed.");
        return "redirect:/admin/users";
    }
}