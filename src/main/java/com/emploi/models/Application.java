package com.emploi.models;

import java.time.LocalDateTime;

/**
 * Represents a job application: a user applying to a job offer with a specific CV.
 */
public class Application {

    private int id;
    private int cvId;
    private int jobOfferId;
    private int userId;
    private String status;   // En attente | Envoyé | Entretien | Accepté | Refusé
    private LocalDateTime appliedAt;
    private String notes;

    // Transient fields (joined from other tables, not persisted directly)
    private String cvTitle;
    private String jobTitle;
    private String company;

    // ── Constructors ──────────────────────────────────────────

    public Application() {}

    public Application(int id, int cvId, int jobOfferId, int userId,
                       String status, LocalDateTime appliedAt, String notes) {
        this.id          = id;
        this.cvId        = cvId;
        this.jobOfferId  = jobOfferId;
        this.userId      = userId;
        this.status      = status;
        this.appliedAt   = appliedAt;
        this.notes       = notes;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public int getCvId()                      { return cvId; }
    public void setCvId(int cvId)             { this.cvId = cvId; }

    public int getJobOfferId()                        { return jobOfferId; }
    public void setJobOfferId(int jobOfferId)         { this.jobOfferId = jobOfferId; }

    public int getUserId()                    { return userId; }
    public void setUserId(int userId)         { this.userId = userId; }

    public String getStatus()                 { return status; }
    public void setStatus(String status)      { this.status = status; }

    public LocalDateTime getAppliedAt()               { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }

    public String getNotes()                  { return notes; }
    public void setNotes(String notes)        { this.notes = notes; }

    public String getCvTitle()                { return cvTitle; }
    public void setCvTitle(String cvTitle)    { this.cvTitle = cvTitle; }

    public String getJobTitle()               { return jobTitle; }
    public void setJobTitle(String jobTitle)  { this.jobTitle = jobTitle; }

    public String getCompany()                { return company; }
    public void setCompany(String company)    { this.company = company; }

    @Override
    public String toString() {
        return jobTitle + " @ " + company + " [" + status + "]";
    }
}
