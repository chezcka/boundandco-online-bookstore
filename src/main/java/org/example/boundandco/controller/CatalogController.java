package org.example.boundandco.controller;

import org.example.boundandco.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class CatalogController {

    private final BookService bookService;
    private static final int PAGE_SIZE = 10;

    public CatalogController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping({"/", "/catalog"})
    public String catalog(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "All") String category,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        var booksPage = bookService.getPagedBooks(query, category, page, PAGE_SIZE);
        model.addAttribute("books",            booksPage.getContent());
        model.addAttribute("currentPage",      booksPage.getNumber());
        model.addAttribute("totalPages",       booksPage.getTotalPages());
        model.addAttribute("totalItems",       booksPage.getTotalElements());
        model.addAttribute("query",            query);
        model.addAttribute("selectedCategory", category);
        return "catalog/catalog";
    }
}