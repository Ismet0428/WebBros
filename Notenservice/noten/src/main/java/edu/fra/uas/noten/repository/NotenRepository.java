package edu.fra.uas.noten.repository;

import edu.fra.uas.noten.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotenRepository extends JpaRepository<Note, Long> {
    // Spring Data JPA generiert die SQL-Abfrage hierfür automatisch!
    List<Note> findByMatrikelnummer(String matrikelnummer);
}