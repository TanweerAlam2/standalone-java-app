package com.tanweer.app;

import java.util.LinkedHashMap;
import java.util.Map;

public class EmployeeService {
    private final Map<String, Employee> employees = new LinkedHashMap<>();

    public void addEmployee(Employee employee) {
        if (employees.containsKey(employee.id())) {
            throw new IllegalArgumentException("Employee ID already exists.");
        }
        employees.put(employee.id(), employee);
    }

    public void listEmployees() {
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }

        System.out.println("\nID\tNAME\t\tDEPARTMENT");
        System.out.println("----------------------------------------");
        employees.values().forEach(employee ->
                System.out.printf("%s\t%s\t\t%s%n",
                        employee.id(), employee.name(), employee.department()));
    }
}
