package LibraryManagement.utils;

import java.util.*;

import LibraryManagement.models.Book;
import LibraryManagement.models.Member;

public class LibraryStats {
    public static Book getMostBorrowedBook(List<Book> books) {
        Book topBook = null;
        for (Book b : books) if (topBook == null || b.getTotalBorrowCount() > topBook.getTotalBorrowCount()) topBook = b;
        return (topBook != null && topBook.getTotalBorrowCount() > 0) ? topBook : null;
    }

    public static Member getMostActiveMember(List<Member> members) {
        Member topMember = null;
        for (Member m : members) { 
            if (topMember == null || m.getTotalBooksBorrowedCount() > topMember.getTotalBooksBorrowedCount()) { topMember = m; } 
        }
        return (topMember != null && topMember.getTotalBooksBorrowedCount() > 0) ? topMember : null;
    }

    public static Map<String, Integer> getBookCountByCategory(List<Book> books) {
        Map<String, Integer> counts = new HashMap<>();
        for (Book b : books) { counts.put(b.getCategory(), counts.getOrDefault(b.getCategory(), 0) + 1); }
        return counts;
    }

    public static List<Book> getNeverBorrowedBooks(List<Book> books) {
        List<Book> neverBorrowed = new ArrayList<>();
        for (Book b : books) {
            if (b.getTotalBorrowCount() == 0) { neverBorrowed.add(b); }
        }
        return neverBorrowed;
    }

    public static void printStatisticsReport(List<Book> books, List<Member> members) {
        System.out.println("\n=== LIBRARY STATISTICS REPORT ===");
        Book mostBorrowed = getMostBorrowedBook(books);
        System.out.println("Most Borrowed Book: " + (mostBorrowed != null ? mostBorrowed.getTitle() : "None yet"));

        Member mostActive = getMostActiveMember(members);
        System.out.println("Most Active Member: " + (mostActive != null ? mostActive.getName() : "None yet"));

        System.out.println("Books by Category: " + getBookCountByCategory(books));

        List<Book> neverBorrowed = getNeverBorrowedBooks(books);
        System.out.println("Never Borrowed Books (" + neverBorrowed.size() + "):");
        for (Book b : neverBorrowed) { System.out.println("  - " + b.getTitle()); }
    }
}
