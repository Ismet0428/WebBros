package edu.fra.uas.studenten.controller;

import edu.fra.uas.studenten.model.Student;
import edu.fra.uas.studenten.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody Student student,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {
        
        if (!"PRUEFUNGSAMT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Zugriff verweigert: Nur das Prüfungsamt darf Studenten immatrikulieren.");
        }
        
        try {
            return ResponseEntity.ok(studentService.create(student));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getAll(@RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {
        
        if (!"LEHRER".equals(role) && !"PRUEFUNGSAMT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Zugriff verweigert: Nur Lehrende und das Prüfungsamt dürfen die Studentenliste einsehen.");
        }

        return ResponseEntity.ok(studentService.getAll());
    }

    @GetMapping("/{matrikelnummer}")
    public ResponseEntity<?> getByMatrikelnummer(
            @PathVariable String matrikelnummer,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role,
            @RequestHeader(value = "X-OWNER-ID", required = false) String requesterId) { 

        if ("STUDENT".equals(role)) {
            if (requesterId == null || !requesterId.equals(matrikelnummer)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Datenschutz-Fehler: Sie dürfen nur Ihr eigenes Profil einsehen!");
            }
        }

        try {
            return ResponseEntity.ok(studentService.getByMatrikelnummer(matrikelnummer));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{matrikelnummer}")
    public ResponseEntity<?> update(
            @PathVariable String matrikelnummer, 
            @RequestBody Student student,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {
        
        if (!"PRUEFUNGSAMT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Zugriff verweigert: Nur das Prüfungsamt darf Studenten ändern.");
        }
        
        try {
            return ResponseEntity.ok(studentService.update(matrikelnummer, student));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{matrikelnummer}")
    public ResponseEntity<?> delete(
            @PathVariable String matrikelnummer,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {
        
        if (!"PRUEFUNGSAMT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            studentService.delete(matrikelnummer);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}