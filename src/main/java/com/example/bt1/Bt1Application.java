package com.example.bt1;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.bt1.entity.Employee;
import com.example.bt1.entity.Role;
import com.example.bt1.repository.EmployeeRepository;
import com.example.bt1.repository.RoleRepository;

@SpringBootApplication
public class Bt1Application {

    public static void main(String[] args) {
        SpringApplication.run(Bt1Application.class, args);
    }

    @Bean
    CommandLineRunner seedData(RoleRepository roleRepository, EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (roleRepository.count() == 0) {
                roleRepository.save(Role.builder().name("ROLE_ADMIN").build());
                roleRepository.save(Role.builder().name("ROLE_HR").build());
            }
            if (employeeRepository.count() == 0) {
                Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
                Role hrRole = roleRepository.findByName("ROLE_HR").orElseThrow();

                employeeRepository.save(Employee.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("123456"))
                        .fullName("Quản trị viên hệ thống")
                        .active(true)
                        .roles(Set.of(adminRole))
                        .build());

                employeeRepository.save(Employee.builder()
                        .username("hr")
                        .password(passwordEncoder.encode("123456"))
                        .fullName("Nhân sự nội bộ")
                        .active(true)
                        .roles(Set.of(hrRole))
                        .build());
            }
        };
    }
}
