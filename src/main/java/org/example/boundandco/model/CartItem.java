package org.example.boundandco.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class CartItem implements Serializable {

    private Long bookId;
    private String title;
    private String author;
    private BigDecimal price;
    private int quantity;
    private String coverColor;
    private String coverAccent;
    private String coverImageUrl;

    public CartItem() {}

    public CartItem(Book book) {
        this.bookId       = book.getId();
        this.title        = book.getTitle();
        this.author       = book.getAuthor();
        this.price        = book.getPrice();
        this.quantity     = 1;                    // always starts at 1
        this.coverColor   = book.getCoverColor();
        this.coverAccent  = book.getCoverAccent();
        this.coverImageUrl = book.getCoverImageUrl();
    }

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public boolean hasCoverImage() {
        return coverImageUrl != null && !coverImageUrl.isBlank();
    }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getCoverColor() { return coverColor; }
    public void setCoverColor(String coverColor) { this.coverColor = coverColor; }
    public String getCoverAccent() { return coverAccent; }
    public void setCoverAccent(String coverAccent) { this.coverAccent = coverAccent; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
}