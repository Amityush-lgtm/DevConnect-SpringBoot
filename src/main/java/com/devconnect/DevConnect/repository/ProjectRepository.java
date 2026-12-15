package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Duplicate checks (used to return 409 Conflict) ───────────
    // Rule: one developer cannot own two projects with the same title.

    boolean existsByOwner_DeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    boolean existsByOwner_DeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title, Long projectId);

    /**
     * Skill-based project search: returns projects whose team has the skill,
     * i.e. the owner OR any project member has a skill with that name
     * (case insensitive). Uses the existing relationships:
     *   Project.owner -> Developer.skills
     *   Project.members -> ProjectMember.developer -> Developer.skills
     */
    @Query("SELECT DISTINCT p FROM Project p" +
            " LEFT JOIN p.owner o LEFT JOIN o.skills os" +
            " LEFT JOIN p.members m LEFT JOIN m.developer md LEFT JOIN md.skills ms" +
            " WHERE LOWER(os.name) = LOWER(:skillName)" +
            "    OR LOWER(ms.name) = LOWER(:skillName)")
    List<Project> findProjectsByTeamSkill(@Param("skillName") String skill);
}
