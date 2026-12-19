
package com.ecometrics.controller;

import com.ecometrics.entity.Company;
import com.ecometrics.entity.User;
import com.ecometrics.dto.CompanyRegistrationRequest;
import com.ecometrics.repository.CompanyRepository;
import com.ecometrics.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "*")
public class CompanyController {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CompanyController(
            CompanyRepository companyRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<?> registerCompany(
            @RequestBody CompanyRegistrationRequest request) {

        if (companyRepository.existsByEmail(request.getCompanyEmail())) {
            return ResponseEntity.badRequest()
                    .body("Company email already registered!");
        }

        if (userRepository.existsByEmail(request.getAdminEmail())) {
            return ResponseEntity.badRequest()
                    .body("Admin email already registered!");
        }

        Company company = new Company();
        company.setCompanyName(request.getCompanyName());
        company.setIndustryType(request.getIndustryType());
        company.setEmail(request.getCompanyEmail());
        company.setCreatedAt(LocalDateTime.now());

        Company savedCompany = companyRepository.save(company);

        User admin = new User();
        admin.setCompanyId(savedCompany.getCompanyId());
        admin.setFullName(request.getAdminName());
        admin.setEmail(request.getAdminEmail());
        admin.setPassword(
                passwordEncoder.encode(request.getAdminPassword())
        );
        admin.setRole("COMPANY_ADMIN");

        User savedAdmin = userRepository.save(admin);

        return ResponseEntity.ok(Map.of(
                "message", "Company and Admin registered successfully!",
                "companyId", savedCompany.getCompanyId(),
                "companyName", savedCompany.getCompanyName(),
                "adminId", savedAdmin.getUserId(),
                "adminEmail", savedAdmin.getEmail(),
                "role", savedAdmin.getRole()
        ));
    }
}

