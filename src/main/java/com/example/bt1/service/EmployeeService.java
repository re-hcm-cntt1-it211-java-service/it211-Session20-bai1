package com.example.bt1.service;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt1.dto.EmployeeDto;
import com.example.bt1.entity.Employee;
import com.example.bt1.entity.Role;
import com.example.bt1.repository.EmployeeRepository;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeDto me() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Employee employee = employeeRepository.findByUsername(username).orElseThrow();
        return toDto(employee);
    }

    public List<EmployeeDto> findAll() {
        return employeeRepository.findAll().stream().map(this::toDto).toList();
    }

    private EmployeeDto toDto(Employee employee) {
        return new EmployeeDto(
                employee.getId(),
                employee.getUsername(),
                employee.getFullName(),
                employee.isActive(),
                employee.getRoles().stream().map(Role::getName).toList()
        );
    }
}
