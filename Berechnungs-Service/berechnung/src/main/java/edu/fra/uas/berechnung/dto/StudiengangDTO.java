package edu.fra.uas.berechnung.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

public class StudiengangDTO {
    
    @JsonProperty("ID")
    @JsonAlias("id")
    private Long id;

    @JsonProperty("Bezeichnung")
    @JsonAlias("name")
    private String name;

    @JsonProperty("Module")
    @JsonAlias({"modules", "module", "Modules"})
    private List<ModulDTO> modules = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public List<ModulDTO> getModules() { return modules; }
    public void setModules(List<ModulDTO> modules) { this.modules = modules; }
}