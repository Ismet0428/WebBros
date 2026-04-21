package edu.fra.uas.berechnung.controller;

import edu.fra.uas.berechnung.model.Gesamtnote;
import edu.fra.uas.berechnung.service.BerechnungService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/berechnung")
public class BerechnungController {

    private final BerechnungService service;

    public BerechnungController(BerechnungService service) {
        this.service = service;
    }

    @GetMapping("/{matrikelnummer}")
    public ResponseEntity<?> getGesamtnote(
            @PathVariable String matrikelnummer,
            @RequestHeader(value = "X-ROLE", defaultValue = "STUDENT") String role,
            @RequestHeader(value = "X-OWNER-ID", required = false) String requesterId) {

        if ("STUDENT".equals(role)) {
            if (requesterId == null || !requesterId.equals(matrikelnummer)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Datenschutz-Fehler: Sie dürfen nur Ihren eigenen Notenschnitt berechnen!");
            }
        }

        try {
            Gesamtnote note = service.berechneGesamtnote(matrikelnummer);
            return ResponseEntity.ok(note);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Fehler bei der Berechnung: " + e.getMessage());
        }
    }
}