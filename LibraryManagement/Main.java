package LibraryManagement;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import LibraryManagement.exceptions.BookUnavailableException;
import LibraryManagement.models.Book;
import LibraryManagement.models.Member;
import LibraryManagement.models.PremiumMember;
import LibraryManagement.models.StudentMember;
import LibraryManagement.service.LibraryService;
import LibraryManagement.utils.LibraryStats;
import LibraryManagement.utils.Utils;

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
            System.out.println("6. Return Book");
            System.out.println("7. Get Stats of the Library");
            System.out.println("0. Exit out of program");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "0" -> running = false;
                case "1" -> displayAllBooks();
                case "2" -> addBook(scanner);
                case "3" -> displayAllMembers();
                case "4" -> registerNewMember(scanner);
                case "5" -> handleBorrowBookRequest(scanner);
                case "6" -> handleReturnBookRequest(scanner);
                case "7" -> displayStats();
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
        String title = Utils.promptNonEmptyString(scanner, "Title: ");
        String author = Utils.promptNonEmptyString(scanner, "Author: ");
        String category = Utils.promptNonEmptyString(scanner, "Category: ");

        int copies;

        while (true) {
            System.out.println("Available Copies: ");
            try {
                copies = Integer.parseInt(scanner.nextLine().trim());
                if (copies > 0) { break; }
                System.out.println("Please enter a number greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }

        String generatedId = library.generateNextBookId();

        boolean added = library.addBook(new Book(generatedId, title, author, category, copies));
        System.out.println(added ? "Book added. Assigned ID: " + generatedId : "Duplicate or invalid book ID.");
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
        String name = Utils.promptNonEmptyString(scanner, "Name: ");
        String type;

        while (true) {
            System.out.println("Type (1 = Student [limit 3], 2 = Premium [limit 5]: ");
            type = scanner.nextLine().trim();

            if ("1".equals(type) || "2".equals(type)) { break; }
            System.out.println("Invalid choice. Enter accordingly.");
        }
        
        boolean isPremium = "2".equals(type);
        String generatedId = library.generateNextMemberId(isPremium ? "P" : "S");

        Member member = isPremium ? new PremiumMember(generatedId, name) : new StudentMember(generatedId, name);

        if (library.registerMember(member)) {
            System.out.println("Member registered sucessfully. Assigned ID: " + generatedId);
        } else {
            System.out.println("Failed to register member.");
        }
    }

    private static void handleBorrowBookRequest(Scanner scanner) {
        String memberId = Utils.promptNonEmptyString(scanner, "Member ID: ");
        String bookId = Utils.promptNonEmptyString(scanner, "Book ID: ");

        try {
            Book borrowedBook = library.borrowBook(memberId, bookId);
            System.out.println(borrowedBook.getTitle() + " was borrowed by " + memberId);
        } catch (BookUnavailableException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Book not borrowed: " + e.getMessage());
        }
    }

    private static void handleReturnBookRequest(Scanner scanner) {
        String memberId = Utils.promptNonEmptyString(scanner, "Member ID: ");
        String bookId = Utils.promptNonEmptyString(scanner, "Book ID: ");

        try {
            library.returnBook(memberId, bookId);
            System.out.println("Member " + memberId + " returned " + bookId);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Book not borrowed: " + e.getMessage());
        }
    }

    private static void displayStats() {
        LibraryStats.printStatisticsReport(library.getAllBooks(), library.getAllMembers());
    }
}