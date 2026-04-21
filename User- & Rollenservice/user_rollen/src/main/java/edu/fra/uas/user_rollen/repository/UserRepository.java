package edu.fra.uas.user_rollen.repository;

import edu.fra.uas.user_rollen.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
}