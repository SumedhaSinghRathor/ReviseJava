package LibraryManagement.service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import LibraryManagement.exceptions.BookUnavailableException;
import LibraryManagement.models.Book;
import LibraryManagement.models.Member;

public class LibraryService {
    private final Map<String, Book> booksById = new LinkedHashMap<>();
    private final Map<String, Member> membersById = new HashMap<>();
    private final Queue<BorrowRequest> requestQueue = new LinkedList<>();

    public record BorrowRequest(String memberId, String bookId) {}

    public String generateNextBookId() {
        String prefix = "B";
        int maxNum = 0;
        for (String existingId : booksById.keySet()) {
            if (existingId.startsWith(prefix)) {
                try {
                    int num = Integer.parseInt(existingId.substring(prefix.length()));
                    if (num > maxNum) { maxNum = num; }
                } catch (NumberFormatException e) {
                    System.out.println("Not a number");
                }
            }
        }

        return String.format("%s%02d", prefix, maxNum + 1);
    }

    public boolean addBook(Book book) {
        if (book == null || booksById.containsKey(book.getId())) { return false; }
        booksById.put(book.getId(), book);
        return true;
    }

    public String generateNextMemberId(String prefix) {
        int maxNum = 0;
        for (String existingId : membersById.keySet()) {
            if (existingId.startsWith(prefix)) {
                try {
                    int num = Integer.parseInt(existingId.substring(prefix.length()));
                    if (num > maxNum) { maxNum = num; }
                } catch (NumberFormatException e) {
                    System.out.println("Not a number");
                }
            }
        }

        return String.format("%s%02d", prefix, maxNum + 1);
    }

    public boolean registerMember(Member member) {
        if (member == null || membersById.containsKey(member.getMemberId())) return false;
        membersById.put(member.getMemberId(), member);
        return true;
    }

    public void enqueueBorrowRequest(String memberId, String bookId) {
        requestQueue.offer(new BorrowRequest(memberId, bookId));
    }

    public void processRequestQueue() {
        while(!requestQueue.isEmpty()) {
            BorrowRequest req = requestQueue.poll();
            try {
                borrowBook(req.memberId(), req.bookId());
                System.out.println("Processed Request: Member " + req.memberId() + " borrowed Book " + req.bookId());
            } catch (Exception e) {
                System.out.println("Failed request (" + req.memberId() + " -> " + req.bookId + "): " + e.getMessage());
            }
        }
    }

    public Book borrowBook(String memberId, String bookId) throws BookUnavailableException {
        Member member = membersById.get(memberId);
        if (member == null) throw new IllegalArgumentException("Member not found: " + memberId);
        Book book = booksById.get(bookId);
        if (book == null) throw new IllegalArgumentException("Book not found: " + bookId);

        if (!member.canBorrowMore()) throw new IllegalStateException(member.getName() + " reached borrowing limit of " + member.getMaxBorrowLimit() + " books.");

        book.borrowBook(member);
        return book;
    }

    public void returnBook(String memberId, String bookId) {
        Member member = membersById.get(memberId);
        if (member == null) throw new IllegalArgumentException("Member not found: " + memberId);
        Book book = booksById.get(bookId);
        if (book == null) throw new IllegalArgumentException("Book not found: " + bookId);
        if (!member.getCurrentlyBorrowed().contains(book)) throw new IllegalStateException(member.getName() + " does not currently have book " + bookId);
        book.returnBook(member);
    }

    public List<Book> getAllBooks() {
        return List.copyOf(booksById.values());
    }

    public List<Member> getAllMembers() {
        return List.copyOf(membersById.values());
    }
}
