package library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {
    private static final String ISBN = "978-0-00-000001-1";
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private Library library;

    @BeforeEach
    void setup() {
        library = new Library();
        library.addBook(new Book(ISBN, "Software Engineering", 2016));
        library.addCopy(ISBN, "C-001");
        library.registerMember(new Member("M-01", "First member"));
    }

    @Test
    void lendingMakesTheCopyUnavailable() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(library.findCopy("C-001").isAvailable());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
        assertTrue(loan.isOpen());
    }

    @Test
    void booksWithSameIsbnAreEqual() {
        Book first = new Book(ISBN, "Title A", 2016);
        Book second = new Book(ISBN, "Title B", 2020);
        assertEquals(first, second);
    }

    @Test
    void returningCopyMakesItAvailableAndClosesLoan() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(5));

        assertTrue(library.findCopy("C-001").isAvailable());
        assertFalse(loan.isOpen());
        assertEquals(DAY.plusDays(5), loan.getReturnDate());
        assertFalse(loan.isLate(DAY.plusDays(5)));
    }

    @Test
    void loanIsLateAfterDueDate() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(loan.isLate(DAY.plusDays(14)));
        assertTrue(loan.isLate(DAY.plusDays(15)));
    }

    @Test
    void lendingUnavailableCopyThrowsIllegalStateException() {
        library.lend("M-01", "C-001", DAY);
        library.registerMember(new Member("M-02", "Second member"));

        assertThrows(IllegalStateException.class,
                () -> library.lend("M-02", "C-001", DAY.plusDays(1)));
    }

    @Test
    void memberCannotExceedFiveOpenLoans() {
        for (int i = 1; i <= 5; i++) {
            String copyId = "C-00" + (i + 1);
            library.addCopy(ISBN, copyId);
            library.lend("M-01", copyId, DAY);
        }
        library.addCopy(ISBN, "C-007");

        assertThrows(IllegalStateException.class,
                () -> library.lend("M-01", "C-007", DAY));
    }

    @Test
    void unknownMemberOrCopyThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> library.lend("UNKNOWN", "C-001", DAY));
        assertThrows(IllegalArgumentException.class,
                () -> library.lend("M-01", "UNKNOWN", DAY));
        assertThrows(IllegalArgumentException.class,
                () -> library.returnCopy("UNKNOWN", DAY));
    }

    @Test
    void returningCopyNotOnLoanThrowsIllegalStateException() {
        assertThrows(IllegalStateException.class,
                () -> library.returnCopy("C-001", DAY));
    }
    @Test
    void searchByTitleIgnoresCase() {
        library.addBook(new Book("978-0-00-000002-8", "Clean Architecture", 2017));

        List<Book> results = library.searchByTitle("engineering");
        assertEquals(1, results.size());
        assertEquals(ISBN, results.get(0).getIsbn());
    }
}