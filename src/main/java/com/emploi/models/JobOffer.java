package com.emploi.models;

import java.time.LocalDateTime;

/**
 * Represents a job offer posted on the platform.
 */
public class JobOffer {

    private int id;
    private String title;
    private String company;
    private String location;
    private String description;
    private String requiredSkills;
    private String salaryRange;
    private String contractType;  // CDI | CDD | Stage | Freelance | Alternance
    private int postedBy;         // user id (0 = anonymous)
    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────

    public JobOffer() {}

    public JobOffer(int id, String title, String company, String location,
                    String description, String requiredSkills, String salaryRange,
                    String contractType, int postedBy, LocalDateTime createdAt) {
        this.id             = id;
        this.title          = title;
        this.company        = company;
        this.location       = location;
        this.description    = description;
        this.requiredSkills = requiredSkills;
        this.salaryRange    = salaryRange;
        this.contractType   = contractType;
        this.postedBy       = postedBy;
        this.createdAt      = createdAt;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                               { return id; }
    public void setId(int id)                        { this.id = id; }

    public String getTitle()                         { return title; }
    public void setTitle(String title)               { this.title = title; }

    public String getCompany()                       { return company; }
    public void setCompany(String company)           { this.company = company; }

    public String getLocation()                      { return location; }
    public void setLocation(String location)         { this.location = location; }

    public String getDescription()                   { return description; }
    public void setDescription(String description)   { this.description = description; }

    public String getRequiredSkills()                        { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills)     { this.requiredSkills = requiredSkills; }

    public String getSalaryRange()                   { return salaryRange; }
    public void setSalaryRange(String salaryRange)   { this.salaryRange = salaryRange; }

    public String getContractType()                  { return contractType; }
    public void setContractType(String contractType) { this.contractType = contractType; }

    public int getPostedBy()                         { return postedBy; }
    public void setPostedBy(int postedBy)            { this.postedBy = postedBy; }

    public LocalDateTime getCreatedAt()              { return createdAt; }
    public void setCreatedAt(LocalDateTime t)        { this.createdAt = t; }

    @Override
    public String toString() {
        return title + " — " + company;
    }
}
