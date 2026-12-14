package com.devconnect.Devconnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of a Developer profile.
 *
 * <p>Omitted JSON fields keep their {@code *Present} flag as {@code false} and remain unchanged.
 * Explicit {@code null} handling:
 * <ul>
 *   <li>Required fields ({@code name}, {@code phoneNumber}, {@code email}, {@code city}): explicit {@code null} or blank is rejected (400 Bad Request).</li>
 *   <li>Optional nullable fields ({@code bio}, {@code linkedInUrl}, {@code githubUrl}, {@code yearsOfExperience}): explicit {@code null} clears the value to {@code null}.</li>
 *   <li>Collection field ({@code skills}): explicit {@code null} clears all skills to an empty list.</li>
 * </ul>
 */
public class DeveloperPatchRequest {

    private String name;
    private boolean namePresent;

    private String phoneNumber;
    private boolean phoneNumberPresent;

    @Email(message = "Email must be valid")
    private String email;
    private boolean emailPresent;

    @Size(max = 1000, message = "Bio cannot exceed 1000 characters")
    private String bio;
    private boolean bioPresent;

    private String city;
    private boolean cityPresent;

    private List<String> skills;
    private boolean skillsPresent;

    private String linkedInUrl;
    private boolean linkedInUrlPresent;

    private String githubUrl;
    private boolean githubUrlPresent;

    @PositiveOrZero(message = "Years of experience must be zero or positive")
    private Double yearsOfExperience;
    private boolean yearsOfExperiencePresent;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    public boolean isNamePresent() {
        return namePresent;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberPresent = true;
    }

    public boolean isPhoneNumberPresent() {
        return phoneNumberPresent;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public boolean isEmailPresent() {
        return emailPresent;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioPresent = true;
    }

    public boolean isBioPresent() {
        return bioPresent;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityPresent = true;
    }

    public boolean isCityPresent() {
        return cityPresent;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsPresent = true;
    }

    public boolean isSkillsPresent() {
        return skillsPresent;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlPresent = true;
    }

    public boolean isLinkedInUrlPresent() {
        return linkedInUrlPresent;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlPresent = true;
    }

    public boolean isGithubUrlPresent() {
        return githubUrlPresent;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperiencePresent = true;
    }

    public boolean isYearsOfExperiencePresent() {
        return yearsOfExperiencePresent;
    }
}
