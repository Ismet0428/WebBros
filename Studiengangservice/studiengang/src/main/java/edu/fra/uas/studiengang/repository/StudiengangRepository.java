package edu.fra.uas.studiengang.repository;

import edu.fra.uas.studiengang.model.Studiengang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudiengangRepository extends JpaRepository<Studiengang, Long> {
    // Spring generiert alle Standard-Methoden (save, findById, findAll, delete) automatisch!
}