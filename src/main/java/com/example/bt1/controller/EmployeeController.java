package com.example.bt1.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt1.dto.EmployeeDto;
import com.example.bt1.service.EmployeeService;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;

    @GetMapping("/me")
    public EmployeeDto me() {
        return employeeService.me();
    }

    @GetMapping
    public List<EmployeeDto> findAll() {
        return employeeService.findAll();
    }
}
