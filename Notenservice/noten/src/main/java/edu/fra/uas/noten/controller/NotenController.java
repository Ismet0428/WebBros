package edu.fra.uas.noten.controller;

import edu.fra.uas.noten.model.Note;
import edu.fra.uas.noten.service.NotenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/noten")
public class NotenController {

    private final NotenService notenService;

    public NotenController(NotenService notenService) {
        this.notenService = notenService;
    }

    @PostMapping
    public ResponseEntity<?> addNote(
            @RequestBody Note note,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {
        
        if (!"LEHRER".equals(role) && !"PRUEFUNGSAMT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Zugriff verweigert: Nur Lehrende oder das Prüfungsamt dürfen Noten eintragen!");
        }

        try {
            return ResponseEntity.ok(notenService.addNote(note));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public List<Note> getAll(@RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {
        return notenService.getAll(role);
    }

    @GetMapping("/student/{matrikelnummer}")
    public ResponseEntity<?> getByStudent(
            @PathVariable String matrikelnummer,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role,
            @RequestHeader(value = "X-OWNER-ID", required = false) String requesterId) {

        if ("STUDENT".equals(role)) {
            if (requesterId == null || !requesterId.equals(matrikelnummer)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Datenschutz-Fehler: Sie dürfen keine fremden Noten einsehen!");
            }
        }

        return ResponseEntity.ok(notenService.getByMatrikelnummer(matrikelnummer, role));
    }

    @PatchMapping("/{id}/validate")
    public ResponseEntity<?> validateNote(
            @PathVariable Long id, 
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {

        if (!"PRUEFUNGSAMT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Zugriff verweigert: Nur das Prüfungsamt darf Noten validieren.");
        }

        try {
            return ResponseEntity.ok(notenService.validateNote(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(
            @PathVariable Long id,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role) {

        if (!"LEHRER".equals(role) && !"PRUEFUNGSAMT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Zugriff verweigert.");
        }

        if (notenService.deleteNote(id)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}