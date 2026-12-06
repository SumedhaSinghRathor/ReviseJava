package LibraryManagement;

import java.util.*;

import LibraryManagement.exceptions.BookUnavailableException;
import LibraryManagement.models.Book;
import LibraryManagement.models.Member;
import LibraryManagement.models.PremiumMember;
import LibraryManagement.models.StudentMember;
import LibraryManagement.service.LibraryService;
import LibraryManagement.utils.LibraryStats;

public class Main {
    private static final LibraryService library = new LibraryService(); 

    public static void main(String[] args) {
        addSampleData();
        runMenu();
    }

    private static void addSampleData() {
        library.addBook(new Book("B01", "Cinder", "Marissa Meyer", "Science Fiction", 5));
        library.addBook(new Book("B02", "A Darker Shade of Magic", "Victoria Schwab", "Fantasy", 3));
        library.addBook(new Book("B03", "Know My Name", "Chanel Miller", "Memoir", 4));

        library.registerMember(new StudentMember("S01", "Student A"));
        library.registerMember(new PremiumMember("P01", "Premium P"));

        library.enqueueBorrowRequest("S01", "B01");
        library.enqueueBorrowRequest("P01", "B01");
        library.enqueueBorrowRequest("P01", "B03");
        library.processRequestQueue();
    }

    private static void runMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n--- LIBRARY MANAGEMENT SYSTEM ---");
            System.out.println("1. Show All Books");
            System.out.println("2. Add A Book");
            System.out.println("3. Show All Members");
            System.out.println("4. Register New Member");
            System.out.println("5. Borrow Book");
            System.out.println("6. Get Stats of the Library");
            System.out.println("0. Exit out of program");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "0" -> running = false;
                case "1" -> displayAllBooks();
                case "2" -> addBook(scanner);
                case "3" -> displayAllMembers();
                case "4" -> registerNewMember(scanner);
                case "5" -> handleBookRequest(scanner);
                case "6" -> displayStats();
                default -> System.out.println("Invalid Choice");
            }
        }
        scanner.close();
    }

    private static void displayAllBooks() {
        List<Book> books = library.getAllBooks();
        for (Book b : books) {
            System.out.println(b.getId() + ": " + b.getTitle() + " by " + b.getAuthor());
            System.out.println("Available: " + b.getAvailableCopies() + " | " + "Borrowed: " + b.getTotalBorrowCount());
            System.out.println();
        }
    }

    private static void addBook(Scanner scanner) {
        System.out.print("Book ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Author: ");
        String author = scanner.nextLine().trim();
        System.out.print("Category: ");
        String category = scanner.nextLine().trim();
        System.out.print("Available Copies: ");
        int copies = Integer.parseInt(scanner.nextLine().trim());

        boolean added = library.addBook(new Book(id, title, author, category, copies));
        System.out.println(added ? "Book added." : "Duplicate or invalid book ID.");
    }

    private static void displayAllMembers() {
        List<Member> members = library.getAllMembers();
        for (Member m : members) {
            System.out.println(m.getMemberId() + ": " + m.getName());
            List<String> borrowedTitles = new ArrayList<>();
            for (Book book : m.getCurrentlyBorrowed()) borrowedTitles.add(book.getTitle());
            System.out.println("Borrowed Books: " + borrowedTitles);
            System.out.println();
        }
    }

    private static void registerNewMember(Scanner scanner) {
        System.out.print("Member ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Type (1 = Student [limit 3], 2 = Premium [limit 5]): ");
        String type = scanner.nextLine().trim();

        var member = "2".equals(type) ? new PremiumMember("P" + id, name) : new StudentMember("S" + id, name);
        System.out.println(library.registerMember(member) ? "Member registered." : "Duplicate member ID.");
    }

    private static void handleBookRequest(Scanner scanner) {
        System.out.print("Member ID: ");
        String memberId = scanner.nextLine().trim();
        System.out.print("Book ID: ");
        String bookId = scanner.nextLine().trim();

        try {
            Book borrowedBook = library.borrowBook(memberId, bookId);
            System.out.println(borrowedBook.getTitle() + " was borrowed by " + memberId);
        } catch (BookUnavailableException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Book not borrowed: " + e.getMessage());
        }
    }

    private static void displayStats() {
        LibraryStats.printStatisticsReport(library.getAllBooks(), library.getAllMembers());
    }
}