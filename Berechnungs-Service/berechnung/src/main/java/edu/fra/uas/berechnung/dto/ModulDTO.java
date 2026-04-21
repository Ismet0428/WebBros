package edu.fra.uas.berechnung.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ModulDTO {
    
    @JsonProperty("ModulID")
    @JsonAlias({"id", "ID"}) 
    private int id;
    
    @JsonProperty("Titel")
    @JsonAlias({"name", "Bezeichnung"}) 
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

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getEcts() { return ects; }
    public void setEcts(int ects) { this.ects = ects; }
    public boolean isGraded() { return graded; }
    public void setGraded(boolean graded) { this.graded = graded; }
    public double getWeightNumerator() { return weightNumerator; }
    public void setWeightNumerator(double weightNumerator) { this.weightNumerator = weightNumerator; }
    public double getWeightDenominator() { return weightDenominator; }
    public void setWeightDenominator(double weightDenominator) { this.weightDenominator = weightDenominator; }
    public boolean isThesis() { return isThesis; }
    public void setThesis(boolean thesis) { isThesis = thesis; }
}