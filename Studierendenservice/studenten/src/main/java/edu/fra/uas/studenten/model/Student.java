package edu.fra.uas.studenten.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    
    @JsonProperty("Name")
    @JsonAlias("name")
    private String name;

    @JsonProperty("Email")
    @JsonAlias("email")
    private String email;

    @Id // Die Matrikelnummer ist eindeutig und eignet sich perfekt als Primärschlüssel
    @JsonProperty("MatrikelNr.")
    @JsonAlias("matrikelnummer")
    private String matrikelnummer;

    @JsonProperty("StudiengangID")
    @JsonAlias("studiengangId")
    private Long studiengangId;

    @JsonProperty("Studiengang")
    @JsonAlias("studiengangName")
    private String studiengangName;
}