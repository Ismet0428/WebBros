package edu.fra.uas.studiengang.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Modul {
    
    // NEU: Eine eigene, rein technische ID für die Datenbank
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore // Das Frontend und die anderen Services brauchen diese ID nicht zu sehen
    private Long dbId;

    // Die echte Modul-ID (1 bis 29) ist jetzt kein Primary Key mehr, sondern eine normale Spalte!
    @JsonProperty("ModulID")
    @JsonAlias("id")
    private int id; 

    @JsonProperty("Titel")
    @JsonAlias("name")
    private String name;

    @JsonProperty("ECTS")
    @JsonAlias("ects")
    private int ects;

    @JsonProperty("Benotet")
    @JsonAlias("graded")
    private boolean graded;

    @JsonProperty("GewichtungZaehler")
    @JsonAlias("weightNumerator")
    private double weightNumerator;

    @JsonProperty("GewichtungNenner")
    @JsonAlias("weightDenominator")
    private double weightDenominator;
    
    @JsonProperty("IstThesis")
    @JsonAlias("isThesis")
    private boolean isThesis;
}