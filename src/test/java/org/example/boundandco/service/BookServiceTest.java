package org.example.boundandco.service;

import org.example.boundandco.dto.BookFormRequest;
import org.example.boundandco.model.Book;
import org.example.boundandco.repository.BookRepository;
import org.example.boundandco.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("BookService")
class BookServiceTest {

    private BookRepository bookRepository;
    private OrderRepository orderRepository;
    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookRepository  = mock(BookRepository.class);
        orderRepository = mock(OrderRepository.class);
        bookService     = new BookService(bookRepository, orderRepository);
    }

    // ── Helper ────────────────────────────────────────────────
    private BookFormRequest validForm(String title, int stock) {
        BookFormRequest f = new BookFormRequest();
        f.setTitle(title);
        f.setAuthor("Test Author");
        f.setPrice(new BigDecimal("199.00"));
        f.setCategory("Fiction");
        f.setStockQuantity(stock);
        f.setRating(new BigDecimal("4.5"));
        f.setCoverColor("#2D6A4F");
        f.setCoverAccent("#A8D5BA");
        return f;
    }

    @Nested
    @DisplayName("createBook()")
    class CreateBook {

        @Test
        @DisplayName("saves and returns a new book")
        void create_validForm_savesBook() {
            when(bookRepository.save(any(Book.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Book result = bookService.createBook(validForm("Ikigai", 50));

            assertNotNull(result);
            assertEquals("Ikigai", result.getTitle());
            assertEquals("Test Author", result.getAuthor());
            assertEquals(new BigDecimal("199.00"), result.getPrice());
            verify(bookRepository, times(1)).save(any(Book.class));
        }

        @Test
        @DisplayName("strips blank cover image URL to null")
        void create_blankCoverUrl_setsNull() {
            BookFormRequest form = validForm("Book", 10);
            form.setCoverImageUrl("   ");
            when(bookRepository.save(any(Book.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Book result = bookService.createBook(form);
            assertNull(result.getCoverImageUrl());
        }

        @Test
        @DisplayName("trims and stores valid cover image URL")
        void create_validCoverUrl_storesTrimmed() {
            BookFormRequest form = validForm("Book", 10);
            form.setCoverImageUrl("  https://example.com/cover.jpg  ");
            when(bookRepository.save(any(Book.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Book result = bookService.createBook(form);
            assertEquals("https://example.com/cover.jpg", result.getCoverImageUrl());
        }
    }

    @Nested
    @DisplayName("updateBook()")
    class UpdateBook {

        @Test
        @DisplayName("updates an existing book")
        void update_existingBook_updatesFields() {
            Book existing = new Book();
            existing.setTitle("Old Title");
            when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(bookRepository.save(any(Book.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            Book result = bookService.updateBook(1L, validForm("New Title", 20));

            assertEquals("New Title", result.getTitle());
            assertEquals(20, result.getStockQuantity());
            verify(bookRepository).save(existing);
        }

        @Test
        @DisplayName("throws when book not found")
        void update_nonExistentBook_throws() {
            when(bookRepository.findById(99L)).thenReturn(Optional.empty());
            assertThrows(IllegalArgumentException.class,
                    () -> bookService.updateBook(99L, validForm("X", 1)));
        }
    }

    @Nested
    @DisplayName("deleteBook()")
    class DeleteBook {

        @Test
        @DisplayName("deletes book with zero stock and no orders")
        void delete_zeroStockNoOrders_deletes() {
            Book book = new Book();
            book.setStockQuantity(0);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(orderRepository.existsOrderItemByBookId(1L)).thenReturn(false);

            assertDoesNotThrow(() -> bookService.deleteBook(1L));
            verify(bookRepository).deleteById(1L);
        }

        @Test
        @DisplayName("throws when book has stock remaining")
        void delete_hasStock_throws() {
            Book book = new Book();
            book.setStockQuantity(5);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> bookService.deleteBook(1L));
            assertTrue(ex.getMessage().contains("copies in stock"));
            verify(bookRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("throws when book has associated orders")
        void delete_hasOrders_throws() {
            Book book = new Book();
            book.setStockQuantity(0);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(orderRepository.existsOrderItemByBookId(1L)).thenReturn(true);

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> bookService.deleteBook(1L));
            assertTrue(ex.getMessage().contains("associated with existing orders"));
            verify(bookRepository, never()).deleteById(any());
        }
    }

    @Nested
    @DisplayName("toggleArchive()")
    class ToggleArchive {

        @Test
        @DisplayName("archives an active book")
        void toggle_activeBook_archives() {
            Book book = new Book();
            book.setArchived(false);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

            Book result = bookService.toggleArchive(1L);
            assertTrue(result.isArchived());
        }

        @Test
        @DisplayName("restores an archived book")
        void toggle_archivedBook_restores() {
            Book book = new Book();
            book.setArchived(true);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

            Book result = bookService.toggleArchive(1L);
            assertFalse(result.isArchived());
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("returns book when found")
        void findById_found_returnsBook() {
            Book book = new Book();
            book.setTitle("Found Book");
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

            assertEquals("Found Book", bookService.findById(1L).getTitle());
        }

        @Test
        @DisplayName("throws when not found")
        void findById_notFound_throws() {
            when(bookRepository.findById(99L)).thenReturn(Optional.empty());
            assertThrows(IllegalArgumentException.class, () -> bookService.findById(99L));
        }
    }

    @Nested
    @DisplayName("getAllBooks()")
    class GetAllBooks {

        @Test
        @DisplayName("returns only non-archived books")
        void getAllBooks_returnsNonArchived() {
            Book b1 = new Book(); b1.setTitle("Active");
            when(bookRepository.findByArchivedFalse()).thenReturn(List.of(b1));

            List<Book> result = bookService.getAllBooks();
            assertEquals(1, result.size());
            assertEquals("Active", result.get(0).getTitle());
        }
    }
}