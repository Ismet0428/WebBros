package edu.fra.uas.berechnung.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class Gesamtnote {
    
    @JsonProperty("MatrikelNr.")
    private String matrikelnummer;

    @JsonProperty("Durchschnitt")
    private double durchschnittsnote;

    @JsonProperty("Abschluss")
    private boolean bestanden;

    @JsonProperty("Leistungsuebersicht")
    private List<ModulErgebnis> module;

    public Gesamtnote(String matrikelnummer, double durchschnittsnote, boolean bestanden, List<ModulErgebnis> module) {
        this.matrikelnummer = matrikelnummer;
        this.durchschnittsnote = durchschnittsnote;
        this.bestanden = bestanden;
        this.module = module;
    }
    
    public String getMatrikelnummer() { return matrikelnummer; }
    public double getDurchschnittsnote() { return durchschnittsnote; }
    public boolean isBestanden() { return bestanden; }
    public List<ModulErgebnis> getModule() { return module; }
}