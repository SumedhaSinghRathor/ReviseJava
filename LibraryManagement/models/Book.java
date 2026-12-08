package LibraryManagement.models;

import LibraryManagement.exceptions.BookUnavailableException;
import LibraryManagement.interfaces.Borrowable;

public class Book implements Borrowable {
    private String id;
    private String title;
    private final String author;
    private final String category;
    private int availableCopies;
    private int totalBorrowCount;

    public Book(String id, String title, String author, String category, int availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.availableCopies = Math.max(0, availableCopies);
        this.totalBorrowCount = 0;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getTotalBorrowCount() {
        return totalBorrowCount;
    }

    @Override
    public void borrowBook(Member member) throws BookUnavailableException {
        if(member.getCurrentlyBorrowed().contains(this)) {
            throw new IllegalStateException(member.getName() + " already has a copy of " + title);
        }
        if (!isAvailable()) {
            throw new BookUnavailableException("No copies available for book: " + title + " (" + id + ")");
        }
        availableCopies--;
        totalBorrowCount++;
        member.addBorrowedBook(this);
    }

    @Override
    public void returnBook(Member member) {
        availableCopies++;
        totalBorrowCount--;
        member.removeBorrowedBook(this);
    }

    @Override
    public boolean isAvailable() {
        return availableCopies > 0;
    }
}
