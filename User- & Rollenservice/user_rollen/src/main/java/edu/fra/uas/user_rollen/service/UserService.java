package edu.fra.uas.user_rollen.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.fra.uas.user_rollen.model.Role;
import edu.fra.uas.user_rollen.model.User;
import edu.fra.uas.user_rollen.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void init() {
        if (userRepository.count() == 0) {
            System.out.println("User-Datenbank ist leer. Lade initial aus users.json...");
            try {
                ClassPathResource resource = new ClassPathResource("users.json");
                if (resource.exists()) {
                    try (InputStream inputStream = resource.getInputStream()) {
                        List<User> userList = objectMapper.readValue(inputStream, new TypeReference<List<User>>(){});
                        for (User u : userList) {
                            // WICHTIG: Passwörter mit BCrypt verschlüsseln, bevor sie in die DB gehen!
                            u.setPassword(passwordEncoder.encode(u.getPassword()));
                            userRepository.save(u);
                        }
                        System.out.println("✅ " + userList.size() + " Benutzer in DB importiert und Passwörter verschlüsselt.");
                    }
                }
            } catch (Exception e) {
                System.err.println("❌ Fehler beim Laden der users.json: " + e.getMessage());
            }
        }
    }

    // Heißt jetzt authenticate statt login und vergleicht den Klartext mit dem Hash aus der DB
    public User authenticate(String username, String rawPassword) {
        User user = userRepository.findById(username).orElse(null);
        if (user != null && passwordEncoder.matches(rawPassword, user.getPassword())) {
            return user;
        }
        return null;
    }

    public User register(User user) {
        if (userRepository.existsById(user.getUsername())) {
            throw new RuntimeException("Benutzername bereits vergeben!");
        }
        // Neues Passwort verschlüsseln
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User createTeacher(String fullName) {
        String email = generateTeacherEmail(fullName);
        if (userRepository.existsById(email)) {
            throw new RuntimeException("Lehrer existiert bereits!");
        }

        User teacher = new User();
        teacher.setUsername(email);
        teacher.setPassword(passwordEncoder.encode("teacher123")); 
        teacher.setRole(Role.LEHRER);
        teacher.setLinkedId(null);

        userRepository.save(teacher);
        
        // Klartext nur einmalig für die Response zurückgeben, damit der Admin das Initial-Passwort sieht
        return new User(teacher.getUsername(), "teacher123", teacher.getRole(), null);
    }

    private String generateTeacherEmail(String fullName) {
        String text = fullName.toLowerCase().trim();
        text = text.replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss");
        text = text.replaceAll("[^a-z0-9\\s]", "");
        String[] parts = text.split("\\s+");
        String prefix = (parts.length >= 2) ? parts[0] + "." + parts[parts.length - 1] : parts[0];
        return prefix + "@fra-uas.de";
    }
}