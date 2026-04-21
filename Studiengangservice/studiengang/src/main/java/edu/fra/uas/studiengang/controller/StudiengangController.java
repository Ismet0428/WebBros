package edu.fra.uas.studiengang.controller;

import edu.fra.uas.studiengang.model.Studiengang;
import edu.fra.uas.studiengang.service.StudiengangService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/studiengaenge")
public class StudiengangController {

    private final StudiengangService service;

    public StudiengangController(StudiengangService service) {
        this.service = service;
    }

    @GetMapping
    public List<Studiengang> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Studiengang> getById(@PathVariable Long id) {
        Studiengang s = service.getById(id);
        if (s == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(s);
    }

    // NEU: Endpunkt zum Anlegen von neuen Studiengängen
    @PostMapping
    public ResponseEntity<Studiengang> create(@RequestBody Studiengang studiengang) {
        Studiengang saved = service.create(studiengang);
        return ResponseEntity.ok(saved);
    }
}