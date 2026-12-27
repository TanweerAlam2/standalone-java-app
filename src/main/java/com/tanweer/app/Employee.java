package com.tanweer.app;

public record Employee(String id, String name, String department) {
    public Employee {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Employee ID is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Employee name is required.");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department is required.");
        }
    }
}
