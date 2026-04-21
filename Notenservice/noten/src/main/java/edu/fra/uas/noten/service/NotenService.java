package edu.fra.uas.noten.service;

import edu.fra.uas.noten.model.Note;
import edu.fra.uas.noten.repository.NotenRepository;
import edu.fra.uas.noten.client.StudentClient;
import edu.fra.uas.noten.client.StudiengangClient;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NotenService {

    private final NotenRepository repository;
    private final ObjectMapper objectMapper;
    private final StudentClient studentClient;
    private final StudiengangClient studiengangClient;

    // Konstruktor-Injektion für Repository und Feign Clients
    public NotenService(NotenRepository repository, StudentClient studentClient, StudiengangClient studiengangClient) {
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
        this.studentClient = studentClient;
        this.studiengangClient = studiengangClient;
    }

    @PostConstruct
    public void init() {
        if (repository.count() == 0) {
            System.out.println("Noten-Datenbank ist leer. Lade initial aus noten.json...");
            try {
                ClassPathResource resource = new ClassPathResource("noten.json");
                if (resource.exists()) {
                    try (InputStream inputStream = resource.getInputStream()) {
                        List<Note> list = objectMapper.readValue(inputStream, new TypeReference<List<Note>>(){});
                        // IDs auf null setzen, damit Postgres sie sauber neu vergibt
                        list.forEach(n -> n.setId(null));
                        repository.saveAll(list);
                        System.out.println("✅ " + list.size() + " Noten in DB importiert.");
                    }
                }
            } catch (Exception e) {
                System.err.println("❌ Fehler beim Laden der Noten: " + e.getMessage());
            }
        }
    }

    public Note addNote(Note note) {
        validateNoteInput(note);
        
        List<Note> existingNotes = getByMatrikelnummer(note.getMatrikelnummer(), "PRUEFUNGSAMT");
        boolean alreadyPassed = existingNotes.stream()
                .anyMatch(n -> n.getModulId() == note.getModulId() && "VALIDIERT".equals(n.getStatus()) && n.getWert() <= 4.0);
        
        if (alreadyPassed) {
            throw new RuntimeException("Das Modul wurde bereits bestanden und kann nicht erneut eingetragen werden.");
        }

        Map studentData = getStudentData(note.getMatrikelnummer());
        checkPrerequisites(note, studentData);
        
        note.setId(null); // Sicherstellen, dass die DB die ID generiert
        note.setStatus("ERFASST");
        return repository.save(note);
    }

    private void checkPrerequisites(Note newNote, Map studentData) {
        Number studiengangIdNum = (Number) (studentData.containsKey("StudiengangID") ? studentData.get("StudiengangID") : studentData.get("studiengangId"));
        if (studiengangIdNum == null) {
            throw new RuntimeException("StudiengangID konnte nicht aus dem Studentenservice ermittelt werden.");
        }
        Long studiengangId = studiengangIdNum.longValue();

        Map studiengangData = getStudiengangData(studiengangId);
        List<Map<String, Object>> modules = (List<Map<String, Object>>) (studiengangData.containsKey("Module") ? studiengangData.get("Module") : studiengangData.get("modules"));

        if (modules == null) {
            throw new RuntimeException("Module konnten nicht aus dem Studiengangservice geladen werden.");
        }

        List<Note> existingNotes = getByMatrikelnummer(newNote.getMatrikelnummer(), "PRUEFUNGSAMT");
        Set<Integer> passedModuleIds = new HashSet<>();
        int totalEcts = 0;

        for (Note n : existingNotes) {
            if ("VALIDIERT".equals(n.getStatus()) && n.getWert() <= 4.0) {
                passedModuleIds.add(n.getModulId());
                
                int ects = modules.stream()
                        .filter(m -> {
                            Number mId = (Number) (m.containsKey("ModulID") ? m.get("ModulID") : m.get("id"));
                            return mId != null && mId.intValue() == n.getModulId();
                        })
                        .map(m -> {
                            Number mEcts = (Number) (m.containsKey("ECTS") ? m.get("ECTS") : m.get("ects"));
                            return mEcts != null ? mEcts.intValue() : 0;
                        })
                        .findFirst()
                        .orElse(0);
                totalEcts += ects;
            }
        }

        int modId = newNote.getModulId();

        if (studiengangId == 1) {
            if (modId == 13 && !passedModuleIds.contains(4)) throw new RuntimeException("Voraussetzung nicht erfüllt: Für Modul 13 muss Modul 4 bestanden sein.");
            if (modId == 16 && !passedModuleIds.contains(9)) throw new RuntimeException("Voraussetzung nicht erfüllt: Für Modul 16 muss Modul 9 bestanden sein.");
            if (modId == 20 && !passedModuleIds.contains(13)) throw new RuntimeException("Voraussetzung nicht erfüllt: Für Modul 20 muss Modul 13 bestanden sein.");
            if (modId == 25) {
                if (!passedModuleIds.contains(4)) throw new RuntimeException("Voraussetzung nicht erfüllt: Modul 4 fehlt.");
                if (!passedModuleIds.contains(11)) throw new RuntimeException("Voraussetzung nicht erfüllt: Modul 11 fehlt.");
                if (totalEcts < 80) throw new RuntimeException("Voraussetzung nicht erfüllt: Mindestens 80 ECTS benötigt.");
            }
            if (modId == 28 && totalEcts < 120) throw new RuntimeException("Voraussetzung nicht erfüllt: Mindestens 120 ECTS für Praxisphase benötigt.");
            if (modId == 29 && totalEcts < 120) throw new RuntimeException("Voraussetzung nicht erfüllt: Mindestens 120 ECTS für Bachelor-Arbeit benötigt.");
        } else if (studiengangId == 2) {
            if (modId == 15 && totalEcts < 50) throw new RuntimeException("Voraussetzung nicht erfüllt: Mindestens 50 ECTS für Master-Arbeit benötigt.");
        }
    }

    public List<Note> getAll(String role) {
        return repository.findAll().stream()
                .filter(n -> isVisible(n, role))
                .collect(Collectors.toList());
    }

    public List<Note> getByMatrikelnummer(String matrikelnummer, String role) {
        return repository.findByMatrikelnummer(matrikelnummer).stream()
                .filter(n -> isVisible(n, role))
                .collect(Collectors.toList());
    }
    
    public Note getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Note validateNote(Long id) {
        Note note = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note nicht gefunden!"));
        
        if ("VALIDIERT".equals(note.getStatus())) {
            throw new RuntimeException("Note ist bereits validiert.");
        }

        note.setStatus("VALIDIERT");
        return repository.save(note);
    }

    public boolean deleteNote(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    private boolean isVisible(Note note, String role) {
        if ("PRUEFUNGSAMT".equals(role) || "LEHRENDER".equals(role) || "LEHRER".equals(role)) {
            return true; 
        }
        return "VALIDIERT".equals(note.getStatus());
    }

    private void validateNoteInput(Note note) {
        if (note.getWert() < 1.0 || note.getWert() > 5.0) {
            throw new RuntimeException("Ungültige Note! Muss zwischen 1.0 und 5.0 liegen.");
        }
        if (note.getMatrikelnummer() == null || note.getMatrikelnummer().isEmpty()) {
            throw new RuntimeException("Matrikelnummer fehlt.");
        }
    }

    // --- Die neuen eleganten Feign-Aufrufe ---

    private Map getStudentData(String matrikelnummer) {
        try {
            // Wir schicken die Rolle PRUEFUNGSAMT als Header einfach als Parameter mit
            return studentClient.getStudentByMatrikelnummer(matrikelnummer, "PRUEFUNGSAMT");
        } catch (Exception e) {
            throw new RuntimeException("Student mit Matrikelnummer " + matrikelnummer + " nicht gefunden oder Service nicht erreichbar!");
        }
    }

    private Map getStudiengangData(Long id) {
        try {
            return studiengangClient.getStudiengangById(id);
        } catch (Exception e) {
            throw new RuntimeException("Konnte Studiengangsregeln nicht laden: " + e.getMessage());
        }
    }
}