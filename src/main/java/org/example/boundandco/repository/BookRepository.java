package org.example.boundandco.repository;

import org.example.boundandco.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // ── Non-paged (used by service helpers / order checks) ────
    List<Book> findByArchivedFalse();
    List<Book> findByArchivedFalseAndCategory(String category);
    long countByCategory(String category);

    // ── JPQL search (non-paged, kept for compatibility) ───────
    @Query("""
        SELECT b FROM Book b
        WHERE b.archived = false
          AND (:category IS NULL OR LOWER(:category) = 'all' OR b.category = :category)
          AND (
              :query IS NULL OR
              LOWER(b.title)  LIKE LOWER(CONCAT('%', :query, '%')) OR
              LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))
          )
        ORDER BY b.createdAt DESC
    """)
    List<Book> searchBooks(@Param("query") String query,
                           @Param("category") String category);

    // ── Paged JPQL search (used by CatalogController) ─────────
    @Query(value = """
        SELECT b FROM Book b
        WHERE b.archived = false
          AND (:category IS NULL OR LOWER(:category) = 'all' OR b.category = :category)
          AND (
              :query IS NULL OR
              LOWER(b.title)  LIKE LOWER(CONCAT('%', :query, '%')) OR
              LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))
          )
    """,
            countQuery = """
        SELECT COUNT(b) FROM Book b
        WHERE b.archived = false
          AND (:category IS NULL OR LOWER(:category) = 'all' OR b.category = :category)
          AND (
              :query IS NULL OR
              LOWER(b.title)  LIKE LOWER(CONCAT('%', :query, '%')) OR
              LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))
          )
    """)
    Page<Book> searchBooksPage(@Param("query") String query,
                               @Param("category") String category,
                               Pageable pageable);

    // ── Paged admin (all books including archived) ────────────
    Page<Book> findAllByOrderByCreatedAtDesc(Pageable pageable);
}