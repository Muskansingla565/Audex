//package com.example.audio_transcriber.controller;
//
//import com.example.audio_transcriber.model.User;
//import com.example.audio_transcriber.repository.UserRepository;
//import com.example.audio_transcriber.security.JwtUtil;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.http.HttpStatus;
//
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Optional;
//import java.util.Map;
//import java.util.HashMap;
//
//@RestController
//@RequestMapping("/api/auth")
//public class AuthController {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Autowired
//    private BCryptPasswordEncoder passwordEncoder;
//
//    @PostMapping("/signup")
//    public ResponseEntity<?> signup(@RequestBody User user) {
//        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
//            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
//        }
//
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//
//        // Always save with ROLE_ prefix
//        user.setRole("ROLE_USER");
//
//        userRepository.save(user);
//        return ResponseEntity.ok("User registered successfully with role USER");
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody User user) {
//        Optional<User> dbUser = userRepository.findByUsername(user.getUsername());
//
//        if (dbUser.isPresent() && passwordEncoder.matches(user.getPassword(), dbUser.get().getPassword())) {
//            String role = dbUser.get().getRole();
//            String token = jwtUtil.generateToken(user.getUsername(), role);
//
//            Map<String, String> body = new HashMap<>();
//            body.put("token", token);
//            body.put("role", role);
//
//            return ResponseEntity.ok(body);
//        }
//
//        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
//    }
//
//    // ---- CREATE ADMIN ----
//    @PostMapping("/create-admin")
//    public ResponseEntity<?> createAdmin(@RequestBody User user) {
//        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
//            return ResponseEntity.status(HttpStatus.CONFLICT).body("User already exists");
//        }
//
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//
//        // ✅ Explicitly set ADMIN role
//        user.setRole("ROLE_ADMIN");
//
//        userRepository.save(user);
//        return ResponseEntity.ok("Admin created successfully with role ADMIN");
//    }
//}



package com.example.audio_transcriber.controller;

import com.example.audio_transcriber.model.User;
import com.example.audio_transcriber.repository.UserRepository;
import com.example.audio_transcriber.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
        }

        // ✅ Hash the password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        Optional<User> dbUser = userRepository.findByUsername(user.getUsername());

        if (dbUser.isPresent() && passwordEncoder.matches(user.getPassword(), dbUser.get().getPassword())) {
            // ✅ Generate JWT with only username (no roles)
            String token = jwtUtil.generateToken(user.getUsername());

            Map<String, String> body = new HashMap<>();
            body.put("token", token);

            return ResponseEntity.ok(body);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
    }
}
