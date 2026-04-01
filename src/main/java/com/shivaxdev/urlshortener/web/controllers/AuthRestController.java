package com.shivaxdev.urlshortener.web.controllers;

import com.shivaxdev.urlshortener.domain.models.CreateUserCmd;
import com.shivaxdev.urlshortener.domain.services.UserService;
import com.shivaxdev.urlshortener.web.util.SecurityUtils;
import com.shivaxdev.urlshortener.web.util.ValidationUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final UserService userService;
    private final SecurityUtils securityUtils;

    public AuthRestController(UserService userService, SecurityUtils securityUtils) {
        this.userService = userService;
        this.securityUtils = securityUtils;
    }

    // Called by every page on load to update the navbar. Always 200.
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        String name = securityUtils.getCurrentUserName();
        if (name != null) {
            return ResponseEntity.ok(Map.of("authenticated", true, "name", name));
        }
        return ResponseEntity.ok(Map.of("authenticated", false));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(Map.of("errors", ValidationUtils.validationErrors(bindingResult)));
        }

        try {
            userService.createUser(new CreateUserCmd(request.email(), request.password(), request.name()));
            return ResponseEntity.ok(Map.of("success", true, "message", "Registration successful! Please log in."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("errors", Map.of("email", e.getMessage())));
        }
    }

    public record RegisterRequest(
            @NotBlank(message = "Name is required")
            String name,

            @NotBlank(message = "Email is required")
            @Email(
                    regexp = "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$",
                    message = "Must be a valid email address"
            )
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
            String password
    ) {}
}
