package com.devconnect.Devconnect.repository;

import com.devconnect.Devconnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    boolean existsByLinkedInUrlIgnoreCase(String linkedInUrl);

    boolean existsByLinkedInUrlIgnoreCaseAndIdNot(String linkedInUrl, Long id);

    boolean existsByGithubUrlIgnoreCase(String githubUrl);

    boolean existsByGithubUrlIgnoreCaseAndIdNot(String githubUrl, Long id);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Developer> findBySkillNameIgnoreCase(@Param("skill") String skill);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
           "WHERE LOWER(s.name) = LOWER(:skill) " +
           "AND LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Developer> findBySkillNameAndNameContainingIgnoreCase(@Param("skill") String skill, @Param("name") String name);
}
