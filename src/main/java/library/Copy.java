package library;

import java.util.Objects;

public class Copy {
    private final String inventoryNumber;
    private final Book book;
    private boolean available;

    public Copy(String inventoryNumber, Book book) {
        if (inventoryNumber == null || inventoryNumber.isBlank()) {
            throw new IllegalArgumentException("Inventory number must not be blank");
        }
        if (book == null) {
            throw new IllegalArgumentException("Book must not be null");
        }
        this.inventoryNumber = inventoryNumber;
        this.book = book;
        this.available = true;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public Book getBook() {
        return book;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Copy copy)) return false;
        return Objects.equals(inventoryNumber, copy.inventoryNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(inventoryNumber);
    }
}