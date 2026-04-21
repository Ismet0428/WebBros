package edu.fra.uas.studiengang.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Studiengang {

    @Id
    @JsonProperty("ID")
    @JsonAlias("id")
    private Long id;

    @JsonProperty("Bezeichnung")
    @JsonAlias("name")
    private String name;

    @JsonProperty("Kuerzel")
    @JsonAlias("kuerzel")
    private String kuerzel;

    @JsonProperty("Abschluss")
    @JsonAlias("abschluss")
    private String abschluss;

    @JsonProperty("GesamtECTS")
    @JsonAlias("totalEcts")
    private int totalEcts;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "studiengang_id")
    @JsonProperty("Module")
    @JsonAlias("modules")
    private List<Modul> modules = new ArrayList<>();
}