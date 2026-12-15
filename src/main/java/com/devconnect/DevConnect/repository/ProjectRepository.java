package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Duplicate checks
    // Our rule: one developer can't own two projects with the same title.

    // Does this owner already have a project with this title? (ignores case)
    boolean existsByOwner_DeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    // Same check for updates, but skipping the project being updated
    boolean existsByOwner_DeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title, Long projectId);


    // Projects by developer
    // "Owner_DeveloperId" means: go to the project's owner, then use the owner's id.
    // Spring turns it into: SELECT p FROM Project p WHERE p.owner.developerId = ? ORDER BY p.projectId
    // Gives an empty list if the developer owns no projects.
    List<Project> findByOwner_DeveloperIdOrderByProjectIdAsc(Long developerId);


    /*
     * Project skill search.
     * A project doesn't have skills of its own, so we look at its team:
     * a project matches if its OWNER or any of its MEMBERS has the skill.
     *
     *   owner skills:  project -> owner -> skills
     *   member skills: project -> members -> developer -> skills
     *
     * This is too long for a method name, so it is written in JPQL.
     * The joins can return the same project more than once,
     * so DISTINCT removes the repeats.
     */
    @Query("SELECT DISTINCT p FROM Project p" +
            " LEFT JOIN p.owner o LEFT JOIN o.skills os" +
            " LEFT JOIN p.members m LEFT JOIN m.developer md LEFT JOIN md.skills ms" +
            " WHERE LOWER(os.name) = LOWER(:skillName)" +
            "    OR LOWER(ms.name) = LOWER(:skillName)" +
            " ORDER BY p.projectId")
    List<Project> findProjectsByTeamSkill(@Param("skillName") String skill);
}
