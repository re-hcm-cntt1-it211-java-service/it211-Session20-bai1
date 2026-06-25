package com.example.bt1.dto;

import java.util.List;

public record EmployeeDto(Long id, String username, String fullName, boolean active, List<String> roles) {}
