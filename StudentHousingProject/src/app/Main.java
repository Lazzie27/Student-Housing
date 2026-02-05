package app;

import db.DatabaseConnection;
import model.Contract;
import model.Room;
import model.Student;
import service.ContractService;
import service.RoomService;
import service.StudentService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Main Application Class
 * 
 * Student Housing Management System - Console Application with JDBC
 * Provides menu-driven interface for managing students, rooms, and contracts
 */
public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Student Housing Management System");
        System.out.println("=".repeat(60));

        // Test database connection
        if (!testDatabaseConnection()) {
            System.err.println("\nFailed to connect to database. Please check your connection settings in DatabaseConnection.java");
            scanner.close();
            return;
        }

        // Main menu loop
        boolean running = true;
        while (running) {
            displayMainMenu();
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    viewAllStudents();
                    break;
                case 2:
                    viewAvailableRooms();
                    break;
                case 3:
                    createNewContract();
                    break;
                case 4:
                    viewStudentDetails();
                    break;
                case 5:
                    viewExpiringContracts();
                    break;
                case 6:
                    viewWaitlistStudents();
                    break;
                case 7:
                    viewStudentsOverBudget();
                    break;
                case 8:
                    viewAllContracts();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("\n✗ Invalid choice. Please try again.");
            }
        }

        // Cleanup
        DatabaseConnection.closeConnection();
        scanner.close();
        System.out.println("\nGoodbye!");
    }

    /**
     * Display main menu
     */
    private static void displayMainMenu() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("MAIN MENU");
        System.out.println("-".repeat(60));
        System.out.println("1. View All Students");
        System.out.println("2. View Available Rooms");
        System.out.println("3. Create New Contract (Assign Student to Room)");
        System.out.println("4. View Student Details & Contract");
        System.out.println("5. View Expiring Contracts (Next 30 days)");
        System.out.println("6. View Waitlist Students (No Contract)");
        System.out.println("7. View Students Over Budget");
        System.out.println("8. View All Contracts");
        System.out.println("0. Exit");
        System.out.println("-".repeat(60));
        System.out.print("Enter your choice: ");
    }

    /**
     * View all students in the system
     */
    private static void viewAllStudents() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ALL STUDENTS");
        System.out.println("=".repeat(60));

        List<Student> students = StudentService.getAllStudents();

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        printStudentTable(students);
    }

    /**
     * View available rooms in the system
     */
    private static void viewAvailableRooms() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("AVAILABLE ROOMS");
        System.out.println("=".repeat(60));

        List<Room> rooms = RoomService.getAvailableRooms();

        if (rooms.isEmpty()) {
            System.out.println("No available rooms at this moment.");
            return;
        }

        printRoomTable(rooms);
    }

    /**
     * Create a new contract (assign student to room)
     */
    private static void createNewContract() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("CREATE NEW CONTRACT");
        System.out.println("=".repeat(60));

        // Get student ID
        System.out.print("Enter Student ID: ");
        int studentId = getIntInput();

        Student student = StudentService.getStudentById(studentId);
        if (student == null) {
            System.out.println("✗ Student not found.");
            return;
        }
        System.out.println("✓ Student: " + student.getName() + " (Budget: R" + String.format("%.2f", student.getMaxBudget()) + ")");

        // Get room ID
        System.out.print("Enter Room ID: ");
        int roomId = getIntInput();

        Room room = RoomService.getRoomById(roomId);
        if (room == null) {
            System.out.println("✗ Room not found.");
            return;
        }
        System.out.println("✓ Room: " + room.getRoomNumber() + " | Building: " + room.getBuildingName() + " | Rent: R" + String.format("%.2f", room.getRent()));

        // Warn if student is over budget
        if (room.getRent() > student.getMaxBudget()) {
            System.out.println("⚠ WARNING: Room rent (R" + String.format("%.2f", room.getRent()) + ") exceeds student budget (R" + String.format("%.2f", student.getMaxBudget()) + ")");
        }

        // Get start date
        LocalDate startDate = getDateInput("Enter Start Date (yyyy-MM-dd): ");
        if (startDate == null) return;

        // Get end date
        LocalDate endDate = getDateInput("Enter End Date (yyyy-MM-dd): ");
        if (endDate == null) return;

        // Validate date range
        if (!endDate.isAfter(startDate)) {
            System.out.println("✗ End date must be after start date.");
            return;
        }

        // Check room availability
        if (!RoomService.isRoomAvailableForDates(roomId, startDate.toString(), endDate.toString())) {
            System.out.println("✗ Room is already booked for the requested date range.");
            return;
        }

        // Get monthly rent
        System.out.print("Enter Monthly Rent (default: R" + String.format("%.2f", room.getRent()) + "): ");
        double monthlyRent;
        try {
            String input = scanner.nextLine().trim();
            monthlyRent = input.isEmpty() ? room.getRent() : Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("✗ Invalid amount.");
            return;
        }

        // Create contract
        Contract contract = new Contract(studentId, roomId, startDate, endDate, monthlyRent);
        if (ContractService.addContract(contract)) {
            System.out.println("✓ Contract created successfully!");
            System.out.println("  Student: " + student.getName());
            System.out.println("  Room: " + room.getRoomNumber() + " (" + room.getBuildingName() + ")");
            System.out.println("  Period: " + startDate + " to " + endDate);
            System.out.println("  Monthly Rent: R" + String.format("%.2f", monthlyRent));
        } else {
            System.out.println("✗ Failed to create contract.");
        }
    }

    /**
     * View details of a specific student and their contract
     */
    private static void viewStudentDetails() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("STUDENT DETAILS");
        System.out.println("=".repeat(60));

        System.out.print("Enter Student ID: ");
        int studentId = getIntInput();

        Student student = StudentService.getStudentById(studentId);
        if (student == null) {
            System.out.println("✗ Student not found.");
            return;
        }

        System.out.println("\n" + String.format("%-40s", "Student Information").replace(" ", "-"));
        System.out.println("ID:        " + student.getStudentId());
        System.out.println("Name:      " + student.getName());
        System.out.println("Email:     " + student.getEmail());
        System.out.println("Phone:     " + student.getPhone());
        System.out.println("Course:    " + student.getCourse());
        System.out.println("Max Budget: R" + String.format("%.2f", student.getMaxBudget()));

        Contract contract = ContractService.getStudentContract(studentId);
        if (contract != null) {
            System.out.println("\n" + String.format("%-40s", "Current Contract").replace(" ", "-"));
            System.out.println("Contract ID:   " + contract.getContractId());
            System.out.println("Room:          " + contract.getRoomNumber() + " (" + contract.getBuildingName() + ")");
            System.out.println("Start Date:    " + contract.getStartDate());
            System.out.println("End Date:      " + contract.getEndDate());
            System.out.println("Monthly Rent:  R" + String.format("%.2f", contract.getMonthlyRent()));
        } else {
            System.out.println("\n⚠ Student has no active contract (on waitlist).");
        }
    }

    /**
     * View contracts expiring within 30 days
     */
    private static void viewExpiringContracts() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("CONTRACTS EXPIRING IN NEXT 30 DAYS");
        System.out.println("=".repeat(60));

        List<Contract> contracts = ContractService.getExpiringContracts(30);

        if (contracts.isEmpty()) {
            System.out.println("No contracts expiring within 30 days.");
            return;
        }

        printContractTable(contracts);
    }

    /**
     * View students on waitlist (no contract)
     */
    private static void viewWaitlistStudents() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("WAITLIST STUDENTS (No Active Contract)");
        System.out.println("=".repeat(60));

        List<Student> students = StudentService.getWaitlistStudents();

        if (students.isEmpty()) {
            System.out.println("No students on waitlist.");
            return;
        }

        printStudentTable(students);
    }

    /**
     * View students whose rent exceeds their budget
     */
    private static void viewStudentsOverBudget() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("STUDENTS OVER BUDGET");
        System.out.println("=".repeat(60));

        List<Student> students = StudentService.getStudentsOverBudget();

        if (students.isEmpty()) {
            System.out.println("No students are currently over budget.");
            return;
        }

        printStudentTable(students);
        System.out.println("\nNote: Check contract details for actual rent amounts.");
    }

    /**
     * View all contracts
     */
    private static void viewAllContracts() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ALL CONTRACTS");
        System.out.println("=".repeat(60));

        List<Contract> contracts = ContractService.getAllContracts();

        if (contracts.isEmpty()) {
            System.out.println("No contracts found.");
            return;
        }

        printContractTable(contracts);
    }

    /**
     * Test database connection
     */
    private static boolean testDatabaseConnection() {
        System.out.println("\nConnecting to database...");
        return DatabaseConnection.testConnection();
    }

    /**
     * Print student table
     */
    private static void printStudentTable(List<Student> students) {
        System.out.println(String.format("%-5s %-25s %-30s %-15s %-20s %-12s",
                "ID", "Name", "Email", "Phone", "Course", "Max Budget"));
        System.out.println("-".repeat(115));

        for (Student student : students) {
            System.out.println(String.format("%-5d %-25s %-30s %-15s %-20s R%-11.2f",
                    student.getStudentId(),
                    truncate(student.getName(), 25),
                    truncate(student.getEmail(), 30),
                    student.getPhone() == null ? "N/A" : student.getPhone(),
                    truncate(student.getCourse(), 20),
                    student.getMaxBudget()));
        }
    }

    /**
     * Print room table
     */
    private static void printRoomTable(List<Room> rooms) {
        System.out.println(String.format("%-5s %-10s %-30s %-10s %-12s %-12s",
                "ID", "Room #", "Building", "Capacity", "Rent", "Available"));
        System.out.println("-".repeat(85));

        for (Room room : rooms) {
            System.out.println(String.format("%-5d %-10s %-30s %-10d R%-11.2f ✓",
                    room.getRoomId(),
                    room.getRoomNumber(),
                    truncate(room.getBuildingName(), 30),
                    room.getCapacity(),
                    room.getRent()));
        }
    }

    /**
     * Print contract table
     */
    private static void printContractTable(List<Contract> contracts) {
        System.out.println(String.format("%-5s %-25s %-15s %-25s %-12s %-12s %-12s",
                "ID", "Student", "Room#", "Building", "Start Date", "End Date", "Rent"));
        System.out.println("-".repeat(120));

        for (Contract contract : contracts) {
            System.out.println(String.format("%-5d %-25s %-15s %-25s %-12s %-12s R%-11.2f",
                    contract.getContractId(),
                    truncate(contract.getStudentName(), 25),
                    contract.getRoomNumber(),
                    truncate(contract.getBuildingName(), 25),
                    contract.getStartDate(),
                    contract.getEndDate(),
                    contract.getMonthlyRent()));
        }
    }

    /**
     * Truncate string to specified length
     */
    private static String truncate(String str, int length) {
        if (str == null) return "N/A";
        return str.length() > length ? str.substring(0, length - 3) + "..." : str;
    }

    /**
     * Get integer input from user
     */
    private static int getIntInput() {
        try {
            int input = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            return input;
        } catch (InputMismatchException e) {
            scanner.nextLine(); // Clear invalid input
            System.out.println("✗ Invalid input. Please enter a number.");
            return -1;
        }
    }

    /**
     * Get date input from user
     */
    private static LocalDate getDateInput(String prompt) {
        System.out.print(prompt);
        try {
            String input = scanner.nextLine().trim();
            return LocalDate.parse(input, dateFormatter);
        } catch (DateTimeParseException e) {
            System.out.println("✗ Invalid date format. Please use yyyy-MM-dd.");
            return null;
        }
    }
}
