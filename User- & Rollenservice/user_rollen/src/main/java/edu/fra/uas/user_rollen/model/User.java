package edu.fra.uas.user_rollen.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users") // "user" ist in Postgres oft ein reserviertes Keyword, daher nennen wir die Tabelle "users"
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    private String username;
    
    private String password;
    
    @Enumerated(EnumType.STRING) // Speichert die Rolle als Text (z.B. "STUDENT") in der DB
    private Role role;
    
    private String linkedId; 
}