package com.tanweer.app;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        EmployeeService service = new EmployeeService();

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("================================");
            System.out.println("   Standalone Employee System");
            System.out.println("================================");

            while (true) {
                System.out.println("\n1. Add employee");
                System.out.println("2. List employees");
                System.out.println("3. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> {
                        System.out.print("Employee ID: ");
                        String id = scanner.nextLine().trim();
                        System.out.print("Employee name: ");
                        String name = scanner.nextLine().trim();
                        System.out.print("Department: ");
                        String department = scanner.nextLine().trim();

                        try {
                            service.addEmployee(new Employee(id, name, department));
                            System.out.println("Employee added successfully.");
                        } catch (IllegalArgumentException ex) {
                            System.out.println("Unable to add employee: " + ex.getMessage());
                        }
                    }
                    case "2" -> service.listEmployees();
                    case "3" -> {
                        System.out.println("Application closed.");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please choose 1, 2, or 3.");
                }
            }
        }
    }
}
