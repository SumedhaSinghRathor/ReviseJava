package LibraryManagement.utils;

import java.util.Scanner;

public class Utils {
    public static String promptNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) { return input; }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }
}
