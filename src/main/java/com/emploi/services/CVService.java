package com.emploi.services;

import com.emploi.dao.CVDAO;
import com.emploi.dao.SkillDAO;
import com.emploi.models.CV;
import com.emploi.models.Skill;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for CV management.
 */
public class CVService {

    private final CVDAO cvDAO       = new CVDAO();
    private final SkillDAO skillDAO = new SkillDAO();

    // ── CREATE ────────────────────────────────────────────────

    /**
     * Creates a new CV with its associated skills.
     */
    public CV createCV(CV cv, List<Skill> skills) throws SQLException {
        validate(cv);
        CV saved = cvDAO.save(cv);

        for (Skill s : skills) {
            s.setCvId(saved.getId());
            skillDAO.save(s);
        }
        saved.setSkills(skills);
        return saved;
    }

    // ── READ ──────────────────────────────────────────────────

    /**
     * Loads all CVs for a user, each with their skills.
     */
    public List<CV> getCVsForUser(int userId) throws SQLException {
        List<CV> cvs = cvDAO.findByUserId(userId);
        for (CV cv : cvs) {
            cv.setSkills(skillDAO.findByCvId(cv.getId()));
        }
        return cvs;
    }

    public Optional<CV> getCVById(int id) throws SQLException {
        Optional<CV> opt = cvDAO.findById(id);
        opt.ifPresent(cv -> {
            try {
                cv.setSkills(skillDAO.findByCvId(cv.getId()));
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
        return opt;
    }

    // ── UPDATE ────────────────────────────────────────────────

    /**
     * Updates CV fields and replaces all skills.
     */
    public void updateCV(CV cv, List<Skill> newSkills) throws SQLException {
        validate(cv);
        cvDAO.update(cv);

        // Replace skills
        skillDAO.deleteByCvId(cv.getId());
        for (Skill s : newSkills) {
            s.setCvId(cv.getId());
            skillDAO.save(s);
        }
        cv.setSkills(newSkills);
    }

    // ── DELETE ────────────────────────────────────────────────

    public void deleteCV(int cvId) throws SQLException {
        skillDAO.deleteByCvId(cvId);
        cvDAO.delete(cvId);
    }

    // ── HELPER ───────────────────────────────────────────────

    private void validate(CV cv) {
        if (cv.getTitle() == null || cv.getTitle().isBlank())
            throw new IllegalArgumentException("Le titre du CV est requis.");
        if (cv.getUserId() <= 0)
            throw new IllegalArgumentException("Utilisateur non défini.");
    }
}
