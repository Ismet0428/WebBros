package edu.fra.uas.berechnung.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ModulErgebnis {
    
    @JsonProperty("Modul")
    private String modulName;

    @JsonProperty("Note")
    private double note;

    @JsonProperty("ECTS")
    private int ects;

    public ModulErgebnis(String modulName, double note, int ects) {
        this.modulName = modulName;
        this.note = note;
        this.ects = ects;
    }

    public String getModulName() { return modulName; }
    public double getNote() { return note; }
    public int getEcts() { return ects; }
}