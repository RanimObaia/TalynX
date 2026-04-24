package com.emploi.services;

import com.emploi.dao.ApplicationDAO;
import com.emploi.models.Application;
import com.emploi.models.User;
import com.emploi.utils.SessionManager;

import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for job applications with role-based access control.
 *
 * CANDIDAT   → can apply and view own applications (read-only status)
 * RECRUTEUR  → can view and change status of applications on their offers
 * ADMIN      → full access to all applications
 */
public class ApplicationService {

    private final ApplicationDAO applicationDAO = new ApplicationDAO();

    public Application apply(int userId, int cvId, int jobOfferId, String notes)
            throws SQLException {
        Application app = new Application();
        app.setUserId(userId);
        app.setCvId(cvId);
        app.setJobOfferId(jobOfferId);
        app.setStatus("En attente");
        app.setNotes(notes);
        return applicationDAO.save(app);
    }

    /**
     * Returns applications based on the current user's role:
     * - CANDIDAT  → only their own applications
     * - RECRUTEUR → applications received on their job offers
     * - ADMIN     → all applications
     */
    public List<Application> getApplicationsForCurrentUser() throws SQLException {
        User user = SessionManager.getInstance().getCurrentUser();
        String role = user.getRole() != null ? user.getRole() : "CANDIDAT";

        switch (role) {
            case "ADMIN":
                return applicationDAO.findAll();
            case "RECRUTEUR":
                return applicationDAO.findByRecruiterUserId(user.getId());
            default: // CANDIDAT
                return applicationDAO.findByUserId(user.getId());
        }
    }

    /**
     * Only RECRUTEUR (owner of the job offer) and ADMIN can change status.
     * CANDIDAT cannot change status.
     */
    public void updateStatus(int appId, String status) throws SQLException {
        User user = SessionManager.getInstance().getCurrentUser();
        String role = user.getRole() != null ? user.getRole() : "CANDIDAT";

        if ("CANDIDAT".equals(role)) {
            throw new IllegalStateException(
                "Les candidats ne peuvent pas modifier le statut d'une candidature.");
        }
        applicationDAO.updateStatus(appId, status);
    }

    public void deleteApplication(int appId) throws SQLException {
        applicationDAO.delete(appId);
    }

    public int countTotal()               throws SQLException { return applicationDAO.countTotal(); }
    public int countByStatus(String s)    throws SQLException { return applicationDAO.countByStatus(s); }
}
