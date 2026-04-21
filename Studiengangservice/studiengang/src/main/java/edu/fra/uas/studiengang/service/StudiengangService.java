package edu.fra.uas.studiengang.service;

import edu.fra.uas.studiengang.model.Studiengang;
import edu.fra.uas.studiengang.repository.StudiengangRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.List;

@Service
public class StudiengangService {

    private final StudiengangRepository repository;
    private final ObjectMapper objectMapper;

    public StudiengangService(StudiengangRepository repository) {
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void initData() {
        System.out.println("--------------------------------------------------");
        System.out.println("STARTUP CHECK: Prüfe Studiengang-Datenbank...");

        if (repository.count() == 0) {
            System.out.println("Datenbank ist leer. Lade initial aus studiengaenge.json...");
            try {
                ClassPathResource resource = new ClassPathResource("studiengaenge.json");
                
                if (!resource.exists()) {
                    throw new RuntimeException("FATAL: Die Datei 'studiengaenge.json' wurde nicht gefunden!");
                }

                try (InputStream inputStream = resource.getInputStream()) {
                    List<Studiengang> list = objectMapper.readValue(inputStream, new TypeReference<List<Studiengang>>(){});
                    
                    if (list.isEmpty()) {
                        throw new RuntimeException("FATAL: Datei wurde gelesen, ist aber leer!");
                    }

                    repository.saveAll(list);
                    System.out.println("ERFOLG: " + list.size() + " Studiengänge in die Datenbank importiert.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Fehler beim Initialisieren der Studiengänge: " + e.getMessage(), e);
            }
        } else {
            System.out.println("Datenbank enthält bereits " + repository.count() + " Studiengänge. Überspringe JSON-Import.");
        }
        System.out.println("--------------------------------------------------");
    }

    public Studiengang create(Studiengang studiengang) {
        return repository.save(studiengang); 
    }

    public List<Studiengang> getAll() {
        return repository.findAll();
    }

    public Studiengang getById(Long id) {
        return repository.findById(id).orElse(null);
    }
}