package edu.fra.uas.user_rollen.controller;

import edu.fra.uas.user_rollen.model.User;
import edu.fra.uas.user_rollen.service.UserService;
import edu.fra.uas.user_rollen.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body("Username und Password erforderlich.");
        }

        User user = userService.authenticate(username, password);

        if (user != null) {
            // LOGIN ERFOLGREICH -> JWT TOKEN GENERIEREN!
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole(), user.getLinkedId());
            
            // Wir geben das Token und die Profildaten als JSON zurück
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("username", user.getUsername());
            response.put("role", user.getRole());
            response.put("linkedId", user.getLinkedId());
            
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Login fehlgeschlagen. Falsches Passwort oder Benutzer existiert nicht.");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User savedUser = userService.register(user);
            savedUser.setPassword(null); // Passwort vor Rückgabe ausblenden
            return ResponseEntity.ok(savedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/create-teacher")
    public ResponseEntity<?> createTeacher(
            @RequestBody String fullName,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {
        
        if (!"PRUEFUNGSAMT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Nur das Prüfungsamt darf Lehrer anlegen.");
        }

        try {
            User teacher = userService.createTeacher(fullName);
            return ResponseEntity.ok(teacher);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}