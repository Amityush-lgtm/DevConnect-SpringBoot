package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * DeveloperRepository provides all database operations for Developer entities.
 *
 * JpaRepository<Developer, Long> means:
 *   - Developer: the entity type this repository manages
 *   - Long: the type of the entity's @Id field
 *
 * Spring Data JPA auto-generates the implementation at startup.
 * We write ZERO SQL for standard CRUD operations.
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // Methods we get for free from JpaRepository (no code needed):
    //
    // Developer save(Developer developer)        -> INSERT or UPDATE
    // Optional<Developer> findById(Long id)      -> SELECT WHERE id = ?
    // List<Developer> findAll()                  -> SELECT * FROM developers
    // Page<Developer> findAll(Pageable pageable) -> paginated SELECT
    // void deleteById(Long id)                   -> DELETE WHERE id = ?
    // boolean existsById(Long id)                -> SELECT COUNT WHERE id = ?
    // long count()                               -> SELECT COUNT(*)
    // void deleteAll()                           -> DELETE all rows


    // Derived query methods:
    // Spring reads the method NAME and writes the SQL for us.

    // SELECT * FROM developers WHERE email = ?
    Optional<Developer> findByEmail(String email);

    // SELECT * FROM developers WHERE email LIKE %domainName%
    List<Developer> findByEmailContaining(String domainName);

    // SELECT * FROM developers WHERE phone_number = ?
    Optional<Developer> findByPhoneNumber(String phoneNumber);

    // SELECT * FROM developers WHERE email = ? OR phone_number = ?
    // Note: we don't use this one. If the email belongs to one developer and the
    // phone number to another, it finds 2 rows and crashes (it can only return 1).
    // So the service uses the existsBy... methods below instead.
    Optional<Developer> findByEmailOrPhoneNumber(String email, String phoneNumber);


    // Duplicate checks (if one returns true, the service sends 409 Conflict)

    // Is this email already used? (ignores upper/lower case)
    boolean existsByEmailIgnoreCase(String email);

    // Is this phone number already used?
    boolean existsByPhoneNumber(String phoneNumber);

    // Same checks for updates: is the email used by SOMEONE ELSE?
    // (We skip the developer being updated, otherwise keeping your own email would fail.)
    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);


    /*
     * Skill search, written in JPQL.
     * JPQL looks like SQL but uses the Java class and field names
     * (Developer, d.skills, s.name) instead of table and column names.
     *
     * What it does:
     *   - joins each developer with their skills
     *   - keeps developers who have a skill with this name (ignoring case)
     *   - DISTINCT makes sure each developer shows up only once
     *   - ORDER BY keeps the results in id order
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s" +
            " WHERE LOWER(s.name) = LOWER(:skillName)" +
            " ORDER BY d.developerId")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skill);

}
