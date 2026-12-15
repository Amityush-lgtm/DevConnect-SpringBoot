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

    // ─── Methods Inherited from JpaRepository ────────────────────
    // These are automatically available — no implementation needed:
    //
    // Developer save(Developer developer)        → INSERT or UPDATE
    // Optional<Developer> findById(Long id)      → SELECT WHERE id = ?
    // List<Developer> findAll()                  → SELECT * FROM developers
    // Page<Developer> findAll(Pageable pageable) → paginated SELECT
    // void deleteById(Long id)                   → DELETE WHERE id = ?
    // boolean existsById(Long id)                → SELECT COUNT WHERE id = ?
    // long count()                               → SELECT COUNT(*)
    // void deleteAll()                           → DELETE all rows


    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.
    // This is called "Query Method Derivation".

    /** Derived Query : SELECT * FROM developers WHERE email = ? */
    Optional<Developer> findByEmail(String email);

    /** Derived Query : SELECT * FROM developers WHERE email LIKE %domainName% */
    List<Developer> findByEmailContaining(String domainName);

    /** Derived Query : SELECT * FROM developers WHERE phone_number = ? */
    Optional<Developer> findByPhoneNumber(String phoneNumber);

    /**
     * Derived Query : SELECT * FROM developers WHERE email = ? OR phone_number = ?
     * Not used by the service: if the email matches one developer and the phone number
     * another, this throws IncorrectResultSizeDataAccessException. The service uses the
     * separate existsBy... checks below instead.
     */
    Optional<Developer> findByEmailOrPhoneNumber(String email, String phoneNumber);

    // ─── Duplicate checks (used to return 409 Conflict) ───────────

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    /** True if ANOTHER developer (not the one being updated) already uses this email. */
    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    /** True if ANOTHER developer (not the one being updated) already uses this phone number. */
    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    /**
     * Custom JPQL query for skill-based search.
     * JPQL (Java Persistence Query Language) uses entity class names and field names,
     * not table/column names.
     *
     * This query:
     *   - Selects distinct Developer objects
     *   - Joins on the skills collection
     *   - Filters where skill name matches (case insensitive)
     *   - DISTINCT guarantees each developer appears once even though the
     *     query joins a collection; ORDER BY gives a stable result order
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s" +
            " WHERE LOWER(s.name) = LOWER(:skillName)" +
            " ORDER BY d.developerId")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skill);

}
