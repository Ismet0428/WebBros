package edu.fra.uas.studenten.service;

import edu.fra.uas.studenten.model.Student;
import edu.fra.uas.studenten.repository.StudentRepository;
import edu.fra.uas.studenten.client.StudiengangClient;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.io.InputStream;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final StudiengangClient studiengangClient;
    private final ObjectMapper objectMapper;

    // Wir injizieren den neuen Feign Client über den Konstruktor
    public StudentService(StudentRepository repository, StudiengangClient studiengangClient) {
        this.repository = repository;
        this.studiengangClient = studiengangClient;
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void init() {
        if (repository.count() == 0) {
            System.out.println("Studenten-Datenbank ist leer. Lade initial aus studenten.json...");
            try {
                ClassPathResource resource = new ClassPathResource("studenten.json");
                if (resource.exists()) {
                    try (InputStream inputStream = resource.getInputStream()) {
                        List<Student> list = objectMapper.readValue(inputStream, new TypeReference<List<Student>>(){});
                        repository.saveAll(list);
                        System.out.println("✅ " + list.size() + " Studenten aus studenten.json in DB importiert.");
                    }
                }
            } catch (Exception e) {
                System.err.println("❌ Fehler beim Laden der Studenten: " + e.getMessage());
            }
        }
    }

    private void validateStudiengang(Long studiengangId) {
        if (studiengangId == null) {
            throw new RuntimeException("StudiengangID darf nicht null sein.");
        }
        try {
            // So einfach ist der REST-Aufruf jetzt!
            studiengangClient.getStudiengangById(studiengangId);
        } catch (Exception e) {
            throw new RuntimeException("Ungültige Studiengang-ID (" + studiengangId + ") oder Service nicht erreichbar.");
        }
    }

    public Student create(Student student) {
        if (repository.existsById(student.getMatrikelnummer())) {
            throw new RuntimeException("Ein Student mit dieser Matrikelnummer existiert bereits!");
        }
        validateStudiengang(student.getStudiengangId());
        return repository.save(student);
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getByMatrikelnummer(String matrikelnummer) {
        return repository.findById(matrikelnummer)
                .orElseThrow(() -> new RuntimeException("Student nicht gefunden!"));
    }

    public Student update(String matrikelnummer, Student updatedStudent) {
        if (!repository.existsById(matrikelnummer)) {
            throw new RuntimeException("Student nicht gefunden!");
        }
        validateStudiengang(updatedStudent.getStudiengangId());
        updatedStudent.setMatrikelnummer(matrikelnummer);
        return repository.save(updatedStudent);
    }

    public void delete(String matrikelnummer) {
        if (!repository.existsById(matrikelnummer)) {
            throw new RuntimeException("Student nicht gefunden!");
        }
        repository.deleteById(matrikelnummer);
    }
}