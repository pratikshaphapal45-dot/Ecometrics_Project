
package com.ecometrics.controller;

import com.ecometrics.dto.LoginRequest;
import com.ecometrics.entity.User;
import com.ecometrics.entity.Company;
import com.ecometrics.repository.UserRepository;
import com.ecometrics.repository.CompanyRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginController(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpSession session) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElse(null);

        if (user == null ||
                !passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword())) {

            return ResponseEntity.status(401)
                    .body(Map.of(
                            "message", "Invalid email or password!"
                    ));
        }

        if (!"COMPANY_ADMIN".equals(user.getRole())) {
            return ResponseEntity.status(403)
                    .body(Map.of(
                            "message", "Admin access required!"
                    ));
        }

        // Fetch company details
        Company company = companyRepository
                .findById(user.getCompanyId())
                .orElse(null);

        if (company == null) {
            return ResponseEntity.status(404)
                    .body(Map.of(
                            "message", "Company not found!"
                    ));
        }

        String industryType = company.getIndustryType();

        // Save details in server-side session
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("companyId", user.getCompanyId());
        session.setAttribute("role", user.getRole());
        session.setAttribute("fullName", user.getFullName());

        session.setAttribute("industryType", industryType);
        session.setAttribute("companyName", company.getCompanyName());

        return ResponseEntity.ok(Map.of(
                "message", "Login successful!",
                "userId", user.getUserId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "companyId", user.getCompanyId(),
                "companyName", company.getCompanyName(),
                "industryType", industryType == null ? "" : industryType,
                "role", user.getRole()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logout successful!")
        );
    }
}
