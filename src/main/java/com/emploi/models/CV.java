package com.emploi.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a curriculum vitae created by a user.
 */
public class CV {

    private int id;
    private int userId;
    private String title;
    private String summary;
    private String education;
    private String experience;
    private String languages;
    private String hobbies;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Skills are loaded lazily via SkillDAO. */
    private List<Skill> skills = new ArrayList<>();

    // ── Constructors ──────────────────────────────────────────

    public CV() {}

    public CV(int id, int userId, String title, String summary,
              String education, String experience, String languages,
              String hobbies, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id         = id;
        this.userId     = userId;
        this.title      = title;
        this.summary    = summary;
        this.education  = education;
        this.experience = experience;
        this.languages  = languages;
        this.hobbies    = hobbies;
        this.createdAt  = createdAt;
        this.updatedAt  = updatedAt;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }

    public int getUserId()                     { return userId; }
    public void setUserId(int userId)          { this.userId = userId; }

    public String getTitle()                   { return title; }
    public void setTitle(String title)         { this.title = title; }

    public String getSummary()                 { return summary; }
    public void setSummary(String summary)     { this.summary = summary; }

    public String getEducation()               { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getExperience()                    { return experience; }
    public void setExperience(String experience)     { this.experience = experience; }

    public String getLanguages()               { return languages; }
    public void setLanguages(String languages) { this.languages = languages; }

    public String getHobbies()                 { return hobbies; }
    public void setHobbies(String hobbies)     { this.hobbies = hobbies; }

    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime t)  { this.createdAt = t; }

    public LocalDateTime getUpdatedAt()        { return updatedAt; }
    public void setUpdatedAt(LocalDateTime t)  { this.updatedAt = t; }

    public List<Skill> getSkills()             { return skills; }
    public void setSkills(List<Skill> skills)  { this.skills = skills; }

    @Override
    public String toString() {
        return title;
    }
}
