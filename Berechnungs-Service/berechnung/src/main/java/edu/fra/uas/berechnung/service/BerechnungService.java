package edu.fra.uas.berechnung.service;

import edu.fra.uas.berechnung.client.NotenClient;
import edu.fra.uas.berechnung.client.StudentClient;
import edu.fra.uas.berechnung.client.StudiengangClient;
import edu.fra.uas.berechnung.dto.*;
import edu.fra.uas.berechnung.model.Gesamtnote;
import edu.fra.uas.berechnung.model.ModulErgebnis;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BerechnungService {

    private final StudentClient studentClient;
    private final StudiengangClient studiengangClient;
    private final NotenClient notenClient;

    public BerechnungService(StudentClient studentClient, StudiengangClient studiengangClient, NotenClient notenClient) {
        this.studentClient = studentClient;
        this.studiengangClient = studiengangClient;
        this.notenClient = notenClient;
    }

    public Gesamtnote berechneGesamtnote(String matrikelnummer) {
        
        // 1. Studentendaten laden
        StudentDTO student;
        try {
            student = studentClient.getStudent(matrikelnummer, "PRUEFUNGSAMT");
        } catch (Exception e) {
            throw new RuntimeException("Student nicht gefunden oder Service nicht erreichbar.");
        }

        // 2. Studiengangsdaten laden
        StudiengangDTO studiengang;
        try {
            studiengang = studiengangClient.getStudiengang(student.getStudiengangId());
        } catch (Exception e) {
            throw new RuntimeException("Studiengang nicht gefunden oder Service nicht erreichbar.");
        }

        // 3. Noten laden
        List<NoteDTO> alleNoten;
        try {
            alleNoten = notenClient.getAllNoten("PRUEFUNGSAMT");
        } catch (Exception e) {
            throw new RuntimeException("Noten konnten nicht geladen werden.");
        }

        // 4. Noten STRIKT nach dem jeweiligen Studenten filtern (Der Fix!)
        Map<Integer, NoteDTO> notenMap = new HashMap<>();
        for (NoteDTO note : alleNoten) {
            // Wir prüfen jetzt: Ist die Note validiert UND gehört sie wirklich zu dieser Matrikelnummer?
            if ("VALIDIERT".equals(note.getStatus()) && matrikelnummer.equals(note.getMatrikelnummer())) {
                notenMap.put(note.getModulId(), note);
            }
        }
        
        double weightedSum = 0.0;
        double totalWeightUsed = 0.0;
        List<ModulErgebnis> bestandeneModule = new ArrayList<>();
        boolean thesisBestanden = false;
        int totalEctsPassed = 0;

        for (ModulDTO modul : studiengang.getModules()) {
            if (notenMap.containsKey(modul.getId())) {
                NoteDTO noteDto = notenMap.get(modul.getId());
                double noteWert = noteDto.getWert();

                if (noteWert > 4.0) {
                    continue; 
                }

                bestandeneModule.add(new ModulErgebnis(modul.getName(), noteWert, modul.getEcts()));
                totalEctsPassed += modul.getEcts();

                if (modul.isThesis()) {
                    thesisBestanden = true;
                }

                if (modul.isGraded()) {
                    double weight = modul.getWeightNumerator() / modul.getWeightDenominator();
                    weightedSum += noteWert * weight;
                    totalWeightUsed += weight;
                }
            }
        }

        double schnitt = (totalWeightUsed > 0) ? (weightedSum / totalWeightUsed) : 0.0;
        schnitt = Math.round(schnitt * 10.0) / 10.0; 
        
        boolean bestanden = thesisBestanden && (totalEctsPassed >= studiengang.getModules().stream().mapToInt(ModulDTO::getEcts).sum());

        return new Gesamtnote(matrikelnummer, schnitt, bestanden, bestandeneModule);
    }
}