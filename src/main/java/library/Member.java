package library;

import java.util.Objects;

public class Member {
    private final String number;
    private final String name;

    public Member(String number, String name) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Member number must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Member name must not be blank");
        }
        this.number = number;
        this.name = name;
    }

    public String getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member member)) return false;
        return Objects.equals(number, member.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }
}