package com.entralinked.web.service;

import com.entralinked.web.model.User;
import com.entralinked.web.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.util.Date;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntralikedInstanceService entralikedService;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private static final int ENTRALINKED_PORT_START = 30000;
    private static final int ENTRALINKED_PORT_MAX = 40000;

    public User registerUser(String username, String email, String password) throws Exception {
        // Validate input
        if (username == null || username.isEmpty()) {
            throw new Exception("Username is required");
        }
        if (email == null || email.isEmpty()) {
            throw new Exception("Email is required");
        }
        if (password == null || password.length() < 8) {
            throw new Exception("Password must be at least 8 characters");
        }

        // Check if user exists
        if (userRepository.findByUsername(username).isPresent()) {
            throw new Exception("Username already exists");
        }

        // Allocate port for Entralinked instance
        int port = allocatePort();
        
        // Get host IP
        String hostIp = InetAddress.getLocalHost().getHostAddress();

        // Create user
        User user = new User(
            username,
            email,
            passwordEncoder.encode(password),
            hostIp,
            port
        );

        User savedUser = userRepository.save(user);

        // Start Entralinked instance for this user
        entralikedService.startInstance(savedUser);

        return savedUser;
    }

    public String authenticateUser(String username, String password) throws Exception {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new Exception("User not found"));

        if (!user.getEnabled()) {
            throw new Exception("User account is disabled");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new Exception("Invalid password");
        }

        // Generate JWT token
        return generateJwtToken(user);
    }

    public User getUserFromToken(String token) throws Exception {
        try {
            // Remove "Bearer " prefix if present
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            String username = Jwts.parserBuilder()
                .setSigningKey(jwtSecret.getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();

            return userRepository.findByUsername(username)
                .orElseThrow(() -> new Exception("User not found"));
        } catch (Exception e) {
            throw new Exception("Invalid token: " + e.getMessage());
        }
    }

    public void updatePassword(Long userId, String oldPassword, String newPassword) throws Exception {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new Exception("User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new Exception("Old password is incorrect");
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new Exception("New password must be at least 8 characters");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public long getActiveUserCount() {
        return userRepository.countByEnabled(true);
    }

    private String generateJwtToken(User user) {
        return Jwts.builder()
            .setSubject(user.getUsername())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
            .signWith(SignatureAlgorithm.HS512, jwtSecret.getBytes())
            .compact();
    }

    private int allocatePort() throws Exception {
        // Find next available port
        for (int port = ENTRALINKED_PORT_START; port < ENTRALINKED_PORT_MAX; port++) {
            if (!portInUse(port)) {
                return port;
            }
        }
        throw new Exception("No available ports for new Entralinked instance");
    }

    private boolean portInUse(int port) {
        try {
            return userRepository.findByEntralikedPort(port).isPresent();
        } catch (Exception e) {
            return false;
        }
    }
}
