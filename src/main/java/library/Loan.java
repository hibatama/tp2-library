package library;

import java.time.LocalDate;
import java.util.Objects;

public class Loan {
    private final Member member;
    private final Copy copy;
    private final LocalDate startDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(Member member, Copy copy, LocalDate startDate) {
        this.member = Objects.requireNonNull(member, "Member must not be null");
        this.copy = Objects.requireNonNull(copy, "Copy must not be null");
        this.startDate = Objects.requireNonNull(startDate, "Start date must not be null");
        this.dueDate = startDate.plusDays(14);
        this.returnDate = null;
    }

    public Member getMember() {
        return member;
    }

    public Copy getCopy() {
        return copy;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isOpen() {
        return returnDate == null;
    }

    public boolean isLate(LocalDate today) {
        Objects.requireNonNull(today, "Today must not be null");
        if (returnDate != null) {
            return returnDate.isAfter(dueDate);
        }
        return today.isAfter(dueDate);
    }
}