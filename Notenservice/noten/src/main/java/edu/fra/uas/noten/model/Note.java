package edu.fra.uas.noten.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Note {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Die Datenbank vergibt die ID automatisch
    @JsonProperty("ID")
    @JsonAlias("id")
    private Long id;

    @JsonProperty("MatrikelNr.")
    @JsonAlias("matrikelnummer")
    private String matrikelnummer;

    @JsonProperty("ModulID")
    @JsonAlias("modulId")
    private int modulId;

    @JsonProperty("Note")
    @JsonAlias("wert")
    private double wert;       

    @JsonProperty("Anmerkung")
    @JsonAlias("anmerkung")
    private String anmerkung;

    @JsonProperty("Status")
    @JsonAlias("status")
    private String status = "ERFASST"; // Standardwert direkt hier setzen

    public Note(String matrikelnummer, int modulId, double wert, String anmerkung) {
        this.matrikelnummer = matrikelnummer;
        this.modulId = modulId;
        this.wert = wert;
        this.anmerkung = anmerkung;
        this.status = "ERFASST";
    }
}