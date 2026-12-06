package LibraryManagement.interfaces;

import LibraryManagement.exceptions.BookUnavailableException;
import LibraryManagement.models.Member;

public interface Borrowable {
    void borrowBook(Member member) throws BookUnavailableException;
    void returnBook(Member member);
    boolean isAvailable();
}
