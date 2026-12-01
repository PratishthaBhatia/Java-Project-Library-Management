package com.library.repair;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.Scanner;

// Entry point and console menu for the Library Book Repair Queue Manager
public class Main {

    private static final String[] DAMAGE_CATEGORIES = {
            "TORN_PAGES", "WATER_DAMAGE", "SPINE_DAMAGE",
            "COVER_DETACHED", "BINDING_FAILURE", "OTHER"
    };
    private static final String[] SEVERITIES = {"MINOR", "MODERATE", "SEVERE", "CRITICAL"};
    private static final String[] PRIORITIES = {"LOW", "MEDIUM", "HIGH", "URGENT"};

    private static Scanner scanner = new Scanner(System.in);
    private static RepairQueueManager manager;
    private static ReportGenerator reports;

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("   Library Book Repair Queue Manager");
        System.out.println("===========================================");

        DatabaseHelper db = new DatabaseHelper();
        db.createTables();

        manager = new RepairQueueManager(db);
        reports = new ReportGenerator(manager);

        boolean running = true;
        try {
            while (running) {
                printMenu();
                int choice = readInt("Enter choice (1-8): ", 1, 8);

                switch (choice) {
                    case 1:
                        reportDamagedBook();
                        break;
                    case 2:
                        approveRepair();
                        break;
                    case 3:
                        dispatchNextRepair();
                        break;
                    case 4:
                        completeRepair();
                        break;
                    case 5:
                        viewAllBooks();
                        break;
                    case 6:
                        viewPriorityQueue();
                        break;
                    case 7:
                        showReportsMenu();
                        break;
                    case 8:
                        System.out.println("Exiting program. Goodbye!");
                        running = false;
                        break;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting program.");
        }
    }

    private static void printMenu() {
        System.out.println("\n--------- MAIN MENU ---------");
        System.out.println("1. Report Damaged Book        (Stage 1: INSPECTION)");
        System.out.println("2. Approve Repair Request     (Stage 2: REPAIR_APPROVED)");
        System.out.println("3. Start Next Priority Repair (Stage 3: UNDER_REPAIR)");
        System.out.println("4. Mark Repair Completed      (Stage 4: RETURNED_TO_SHELF)");
        System.out.println("5. View All Damaged Books");
        System.out.println("6. View Active Priority Queue");
        System.out.println("7. View Reports");
        System.out.println("8. Exit");
        System.out.println("-----------------------------");
    }

    private static void reportDamagedBook() {
        System.out.println("\n--- Report Damaged Book ---");
        String accessionId = readText("Enter Accession ID (e.g. LIB-101): ");

        DamagedBook book = manager.getBook(accessionId);
        if (book != null) {
            System.out.println("Book already in system: " + book.getTitle() + " by " + book.getAuthor());
        } else {
            String title = readText("Enter Book Title: ");
            String author = readText("Enter Author Name: ");
            String category = chooseOption("Select Damage Category:", DAMAGE_CATEGORIES);
            String description = readText("Enter Damage Description: ");
            book = new DamagedBook(accessionId, title, author, category, description, LocalDate.now());
        }

        String severity = chooseOption("Select Damage Severity:", SEVERITIES);
        String priority = chooseOption("Select Repair Priority:", PRIORITIES);
        double cost = readDouble("Enter Estimated Repair Cost (Rs.): ");

        manager.reportDamagedBook(book, severity, priority, cost);
    }

    private static void approveRepair() {
        System.out.println("\n--- Approve Repair Request ---");
        List<RepairRequest> all = manager.getAllRequests();

        int count = 0;
        for (RepairRequest req : all) {
            if ("INSPECTION".equals(req.getStatus())) {
                System.out.println(req);
                count++;
            }
        }

        if (count == 0) {
            System.out.println("No requests waiting for approval.");
            return;
        }

        int reqId = readInt("Enter Request ID to approve: ", 1, 999999);
        manager.approveRepair(reqId);
    }

    private static void dispatchNextRepair() {
        System.out.println("\n--- Start Next Highest Priority Repair ---");
        RepairRequest dispatched = manager.startNextRepair();

        if (dispatched != null) {
            DamagedBook book = manager.getBook(dispatched.getAccessionId());
            System.out.println("Book Title : " + (book != null ? book.getTitle() : "Unknown"));
            System.out.println("Priority   : " + dispatched.getPriority());
            System.out.println("Severity   : " + dispatched.getSeverity());
            System.out.printf("Est. Cost  : Rs. %.2f\n", dispatched.getEstimatedCost());
        }
    }

    private static void completeRepair() {
        System.out.println("\n--- Mark Repair as Completed ---");
        List<RepairRequest> all = manager.getAllRequests();

        int count = 0;
        for (RepairRequest req : all) {
            if ("UNDER_REPAIR".equals(req.getStatus())) {
                DamagedBook book = manager.getBook(req.getAccessionId());
                String title = (book != null) ? book.getTitle() : "Unknown";
                System.out.println(req + " | Title: " + title);
                count++;
            }
        }

        if (count == 0) {
            System.out.println("No books are currently under repair.");
            return;
        }

        int reqId = readInt("Enter Request ID to mark completed: ", 1, 999999);
        manager.completeRepair(reqId);
    }

    private static void viewAllBooks() {
        System.out.println("\n--- All Registered Damaged Books ---");
        List<DamagedBook> books = manager.getAllBooks();

        if (books.isEmpty()) {
            System.out.println("No damaged books registered.");
            return;
        }

        for (DamagedBook book : books) {
            System.out.println(book);
        }
    }

    private static void viewPriorityQueue() {
        System.out.println("\n--- Current Priority Queue ---");
        PriorityQueue<RepairRequest> copy = manager.getQueueCopy();

        if (copy.isEmpty()) {
            System.out.println("Queue is empty.");
            return;
        }

        int position = 1;
        while (!copy.isEmpty()) {
            RepairRequest req = copy.poll();
            System.out.println(position++ + ". " + req);
        }
    }

    private static void showReportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Reports Menu ---");
            System.out.println("1. Repair Cost Report");
            System.out.println("2. Pending Repairs Report");
            System.out.println("3. Frequently Damaged Books Report");
            System.out.println("4. Completed Repairs Report");
            System.out.println("5. View All Reports");
            System.out.println("6. Back to Main Menu");

            int choice = readInt("Select report (1-6): ", 1, 6);
            switch (choice) {
                case 1: reports.showRepairCostReport(); break;
                case 2: reports.showPendingRepairReport(); break;
                case 3: reports.showFrequentlyDamagedReport(); break;
                case 4: reports.showCompletedWorkReport(); break;
                case 5:
                    reports.showRepairCostReport();
                    reports.showPendingRepairReport();
                    reports.showFrequentlyDamagedReport();
                    reports.showCompletedWorkReport();
                    break;
                case 6:
                    back = true;
                    break;
            }
        }
    }

    private static String chooseOption(String heading, String[] options) {
        System.out.println("\n" + heading);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        int selected = readInt("Choose (1-" + options.length + "): ", 1, options.length);
        return options[selected - 1];
    }

    // Using nextLine() + parseInt avoids the leftover newline bug in Scanner.nextInt()
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int num = Integer.parseInt(input);
                if (num >= min && num <= max) {
                    return num;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double num = Double.parseDouble(input);
                if (num >= 0) {
                    return num;
                }
                System.out.println("Amount cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Example: 50.00");
            }
        }
    }
}
