package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {
    private static final int MAX_OPEN_LOANS = 5;

    private final Map<String, Book> booksByIsbn = new HashMap<>();
    private final Map<String, Copy> copiesByNumber = new HashMap<>();
    private final Map<String, Member> membersByNumber = new HashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book must not be null");
        }
        booksByIsbn.putIfAbsent(book.getIsbn(), book);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = booksByIsbn.get(isbn);
        if (book == null) {
            throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        }
        if (copiesByNumber.containsKey(inventoryNumber)) {
            throw new IllegalArgumentException("Duplicate inventory number: " + inventoryNumber);
        }
        copiesByNumber.put(inventoryNumber, new Copy(inventoryNumber, book));
    }

    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member must not be null");
        }
        membersByNumber.putIfAbsent(member.getNumber(), member);
    }

    public Copy findCopy(String inventoryNumber) {
        return copiesByNumber.get(inventoryNumber);
    }

    public Loan lend(String memberNumber, String inventoryNumber, LocalDate today) {
        Member member = membersByNumber.get(memberNumber);
        if (member == null) {
            throw new IllegalArgumentException("Unknown member number: " + memberNumber);
        }
        Copy copy = copiesByNumber.get(inventoryNumber);
        if (copy == null) {
            throw new IllegalArgumentException("Unknown inventory number: " + inventoryNumber);
        }
        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy is not available: " + inventoryNumber);
        }

        long openLoansCount = loans.stream()
                .filter(loan -> loan.getMember().equals(member) && loan.isOpen())
                .count();
        if (openLoansCount >= MAX_OPEN_LOANS) {
            throw new IllegalStateException("Member has reached the maximum of 5 open loans");
        }

        copy.setAvailable(false);
        Loan loan = new Loan(member, copy, today);
        loans.add(loan);
        return loan;
    }

    public void returnCopy(String inventoryNumber, LocalDate today) {
        Copy copy = copiesByNumber.get(inventoryNumber);
        if (copy == null) {
            throw new IllegalArgumentException("Unknown inventory number: " + inventoryNumber);
        }

        Loan activeLoan = loans.stream()
                .filter(loan -> loan.getCopy().equals(copy) && loan.isOpen())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Copy is not currently on loan: " + inventoryNumber));

        activeLoan.setReturnDate(today);
        copy.setAvailable(true);
    }
    public List<Book> searchByTitle(String keyword) {
        if (keyword == null) {
            return List.of();
        }
        String normalizedKeyword = keyword.toLowerCase();
        return booksByIsbn.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(normalizedKeyword))
                .toList();
    }
}