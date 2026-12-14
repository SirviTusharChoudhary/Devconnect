package com.devconnect.Devconnect.repository;

import com.devconnect.Devconnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByGitHubUrlIgnoreCase(String gitHubUrl);

    boolean existsByGitHubUrlIgnoreCaseAndProjectIdNot(String gitHubUrl, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> findBySkillNameIgnoreCase(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.membersList pm " +
           "WHERE p.projectOwnerId.id = :developerId OR pm.developerId.id = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
