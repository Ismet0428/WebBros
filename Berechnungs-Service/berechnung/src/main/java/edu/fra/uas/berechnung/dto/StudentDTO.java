package edu.fra.uas.berechnung.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public class StudentDTO {
    
    @JsonProperty("MatrikelNr.")
    @JsonAlias("matrikelnummer")
    private String matrikelnummer;

    @JsonProperty("Name")
    @JsonAlias("name")
    private String name;

    @JsonProperty("StudiengangID")
    @JsonAlias("studiengangId")
    private Long studiengangId;

    public String getMatrikelnummer() { return matrikelnummer; }
    public Long getStudiengangId() { return studiengangId; }
    public String getName() { return name; }
}