package com.emploi.services;

import com.emploi.dao.ApplicationDAO;
import com.emploi.dao.CVDAO;
import com.emploi.dao.JobOfferDAO;
import com.emploi.dao.UserDAO;
import com.emploi.models.User;

import java.sql.SQLException;
import java.util.List;

/**
 * Admin-only service for platform management.
 * All methods should only be called from AdminController
 * after verifying the user has ADMIN role.
 */
public class AdminService {

    private final UserDAO       userDAO       = new UserDAO();
    private final ApplicationDAO appDAO       = new ApplicationDAO();
    private final CVDAO         cvDAO         = new CVDAO();
    private final JobOfferDAO   jobOfferDAO   = new JobOfferDAO();

    // ── Users ─────────────────────────────────────────────────

    public List<User> getAllUsers() throws SQLException {
        return userDAO.findAll();
    }

    public void changeUserRole(int userId, String newRole) throws SQLException {
        if (!List.of("ADMIN","RECRUTEUR","CANDIDAT").contains(newRole))
            throw new IllegalArgumentException("Role invalide: " + newRole);
        userDAO.updateRole(userId, newRole);
    }

    public void deleteUser(int userId) throws SQLException {
        userDAO.delete(userId);
    }

    // ── Stats ─────────────────────────────────────────────────

    public int getTotalUsers()        throws SQLException { return userDAO.findAll().size(); }
    public int getCandidats()         throws SQLException { return userDAO.countByRole("CANDIDAT"); }
    public int getRecruteurs()        throws SQLException { return userDAO.countByRole("RECRUTEUR"); }
    public int getTotalCVs()          throws SQLException { return cvDAO.countTotal(); }
    public int getTotalOffers()       throws SQLException { return jobOfferDAO.countTotal(); }
    public int getTotalApplications() throws SQLException { return appDAO.countTotal(); }
    public int getAccepted()          throws SQLException { return appDAO.countByStatus("Accepte"); }
    public int getPending()           throws SQLException { return appDAO.countByStatus("En attente"); }
}
