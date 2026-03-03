package com.entralinked.web.api;

import com.entralinked.web.model.User;
import com.entralinked.web.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody RegistrationRequest request) {
        try {
            User user = userService.registerUser(request.getUsername(), request.getEmail(), request.getPassword());
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("dnsAddress", user.getDnsAddress());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            String token = userService.authenticateUser(request.getUsername(), request.getPassword());
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("message", "Login successful");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.unauthorized().body(Map.of("error", "Invalid credentials"));
        }
    }

    @GetMapping("/user/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String token) {
        try {
            User user = userService.getUserFromToken(token);
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("dnsAddress", user.getDnsAddress());
            response.put("entralinkedPort", user.getEntralikedPort());
            response.put("enabled", user.getEnabled());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.unauthorized().body(Map.of("error", "Invalid token"));
        }
    }

    @PostMapping("/user/update-password")
    public ResponseEntity<?> updatePassword(@RequestHeader("Authorization") String token, 
                                           @RequestBody PasswordUpdateRequest request) {
        try {
            User user = userService.getUserFromToken(token);
            userService.updatePassword(user.getId(), request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "online");
        status.put("version", "1.0.0");
        status.put("users", userService.getActiveUserCount());
        return ResponseEntity.ok(status);
    }

    // Request/Response DTOs
    public static class RegistrationRequest {
        private String username;
        private String email;
        private String password;

        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getPassword() { return password; }
    }

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public String getPassword() { return password; }
    }

    public static class PasswordUpdateRequest {
        private String oldPassword;
        private String newPassword;

        public String getOldPassword() { return oldPassword; }
        public String getNewPassword() { return newPassword; }
    }
}
