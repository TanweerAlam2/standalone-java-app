
package com.tanweer.app;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class EmployeeService {

    private final ConcurrentMap<String, Employee> employees =
            new ConcurrentHashMap<>();

    public Employee addEmployee(Employee employee) {

        Employee existing = employees.putIfAbsent(
                employee.id(), employee
        );

        if (existing != null) {
            throw new IllegalStateException(
                    "Employee ID already exists."
            );
        }

        return employee;
    }

    public List<Employee> listEmployees() {
        return employees.values()
                .stream()
                .sorted((a, b) -> a.id().compareToIgnoreCase(b.id()))
                .toList();
    }
}

