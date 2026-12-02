package com.fruitshop.repository;

import com.fruitshop.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.username = :login OR u.email = :login")
    Optional<User> findByUsernameOrEmail(@Param("login") String login);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    long countByRolesName(String name);

    /** Counts customers regardless of role-name convention ("USER" or "ROLE_USER"). */
    @org.springframework.data.jpa.repository.Query(
            "SELECT COUNT(DISTINCT u) FROM User u JOIN u.roles r WHERE r.name LIKE '%USER'")
    long countCustomers();
}
