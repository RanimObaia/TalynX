package com.emploi.models;

/**
 * A skill associated with a CV.
 */
public class Skill {

    private int id;
    private int cvId;
    private String skillName;
    private String level;   // Débutant | Intermédiaire | Avancé | Expert

    // ── Constructors ──────────────────────────────────────────

    public Skill() {}

    public Skill(int id, int cvId, String skillName, String level) {
        this.id        = id;
        this.cvId      = cvId;
        this.skillName = skillName;
        this.level     = level;
    }

    public Skill(int cvId, String skillName, String level) {
        this(0, cvId, skillName, level);
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public int getCvId()                      { return cvId; }
    public void setCvId(int cvId)             { this.cvId = cvId; }

    public String getSkillName()              { return skillName; }
    public void setSkillName(String s)        { this.skillName = s; }

    public String getLevel()                  { return level; }
    public void setLevel(String level)        { this.level = level; }

    @Override
    public String toString() {
        return skillName + " (" + level + ")";
    }
}
