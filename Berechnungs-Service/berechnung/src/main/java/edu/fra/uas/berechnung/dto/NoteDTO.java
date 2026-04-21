package edu.fra.uas.berechnung.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public class NoteDTO {
    
    // NEU: Wir müssen wissen, wem die Note gehört!
    @JsonProperty("MatrikelNr.")
    @JsonAlias("matrikelnummer")
    private String matrikelnummer;
    
    @JsonProperty("ModulID")
    @JsonAlias({"modulId", "ID"})
    private int modulId;
    
    @JsonProperty("Note")
    @JsonAlias("wert")
    private double wert;
    
    @JsonProperty("Status")
    @JsonAlias("status")
    private String status;

    public String getMatrikelnummer() { return matrikelnummer; }
    public void setMatrikelnummer(String matrikelnummer) { this.matrikelnummer = matrikelnummer; }

    public int getModulId() { return modulId; }
    public void setModulId(int modulId) { this.modulId = modulId; }

    public double getWert() { return wert; }
    public void setWert(double wert) { this.wert = wert; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}