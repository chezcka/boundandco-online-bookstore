package org.example.boundandco.service;

import org.example.boundandco.dto.BookFormRequest;
import org.example.boundandco.model.Book;
import org.example.boundandco.repository.BookRepository;
import org.example.boundandco.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;

    public BookService(BookRepository bookRepository, OrderRepository orderRepository) {
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
    }

    // ── Catalog: non-paged (kept for internal use) ────────────

    public List<Book> getAllBooks() {
        return bookRepository.findByArchivedFalse();
    }

    public List<Book> searchAndFilter(String query, String category) {
        boolean noQuery    = query == null || query.isBlank();
        boolean noCategory = category == null || category.equalsIgnoreCase("all");
        return bookRepository.searchBooks(
                noQuery    ? null : query.trim(),
                noCategory ? null : category
        );
    }

    // ── Catalog: paged (used by CatalogController) ────────────

    public Page<Book> getPagedBooks(String query, String category, int page, int size) {
        Pageable pageable  = PageRequest.of(page, size, Sort.by("createdAt").descending());
        boolean noQuery    = query == null || query.isBlank();
        boolean noCategory = category == null || category.equalsIgnoreCase("all");
        return bookRepository.searchBooksPage(
                noQuery    ? null : query.trim(),
                noCategory ? null : category,
                pageable
        );
    }

    // ── Admin: paged ──────────────────────────────────────────

    public Page<Book> getPagedBooksAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return bookRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));
    }

    public long countAll() {
        return bookRepository.count();
    }

    // ── Admin: sync (no-op) ───────────────────────────────────

    public void syncArchiveState() {
        // no-op: archive is manually controlled
    }

    // ── Admin: all books (non-paged, for dashboard etc.) ──────

    public List<Book> getAllBooksAdmin() {
        return bookRepository.findAll();
    }

    // ── Admin: create ─────────────────────────────────────────

    public Book createBook(BookFormRequest form) {
        Book book = new Book();
        applyForm(book, form);
        return bookRepository.save(book);
    }

    // ── Admin: update ─────────────────────────────────────────

    public Book updateBook(Long id, BookFormRequest form) {
        Book book = findById(id);
        applyForm(book, form);
        return bookRepository.save(book);
    }

    // ── Admin: delete ─────────────────────────────────────────

    public void deleteBook(Long id) {
        Book book = findById(id);
        if (book.getStockQuantity() > 0)
            throw new IllegalStateException(
                    "Cannot remove book — it still has " + book.getStockQuantity() + " copies in stock.");
        if (orderRepository.existsOrderItemByBookId(id))
            throw new IllegalStateException(
                    "Cannot remove book — it is associated with existing orders.");
        bookRepository.deleteById(id);
    }

    // ── Admin: archive toggle ─────────────────────────────────

    public Book toggleArchive(Long id) {
        Book book = findById(id);
        book.setArchived(!book.isArchived());
        return bookRepository.save(book);
    }

    // ── Helpers ───────────────────────────────────────────────

    private void applyForm(Book book, BookFormRequest form) {
        book.setTitle(form.getTitle());
        book.setAuthor(form.getAuthor());
        book.setDescription(form.getDescription());
        book.setPrice(form.getPrice());
        book.setCategory(form.getCategory());
        book.setCoverColor(form.getCoverColor());
        book.setCoverAccent(form.getCoverAccent());
        book.setStockQuantity(form.getStockQuantity());
        book.setRating(form.getRating());
        String url = form.getCoverImageUrl();
        book.setCoverImageUrl((url != null && !url.isBlank()) ? url.trim() : null);
    }

    private void autoArchiveIfOutOfStock(Book book) {
        // intentionally no-op
    }
}