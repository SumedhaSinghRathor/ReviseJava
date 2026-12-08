package LibraryManagement.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Member {
    private final String memberId;
    private final String name;
    private final List<Book> currentlyBorrowed;
    private final List<Book> borrowingHistory;
    private int totalBooksBorrowedCount;

    protected Member(String memberId, String name) {
        this.memberId = memberId;
        this.name = name;
        this.currentlyBorrowed = new ArrayList<>();
        this.borrowingHistory = new ArrayList<>();
        this.totalBooksBorrowedCount = 0;
    }

    public abstract int getMaxBorrowLimit();

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public List<Book> getCurrentlyBorrowed() {
        return Collections.unmodifiableList(currentlyBorrowed);
    }

    public List<Book> getBorrowingHistory() {
        return borrowingHistory;
    }

    public int getTotalBooksBorrowedCount() {
        return totalBooksBorrowedCount;
    }

    public void setTotalBooksBorrowedCount(int totalBooksBorrowedCount) {
        this.totalBooksBorrowedCount = totalBooksBorrowedCount;
    }

    public boolean canBorrowMore() {
        return currentlyBorrowed.size() < getMaxBorrowLimit();
    }

    public void addBorrowedBook(Book book) {
        currentlyBorrowed.add(book);
        borrowingHistory.add(book);
        totalBooksBorrowedCount++;
    }

    public void removeBorrowedBook(Book book) {
        currentlyBorrowed.remove(book);
    }
}
