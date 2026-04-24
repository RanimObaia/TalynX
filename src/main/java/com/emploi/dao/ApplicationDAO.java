package com.emploi.dao;

import com.emploi.models.Application;
import com.emploi.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the {@code applications} table.
 */
public class ApplicationDAO {

    public Application save(Application app) throws SQLException {
        String sql = "INSERT INTO applications (cv_id, job_offer_id, user_id, status, notes) VALUES (?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, app.getCvId());
            ps.setInt(2, app.getJobOfferId());
            ps.setInt(3, app.getUserId());
            ps.setString(4, app.getStatus() != null ? app.getStatus() : "En attente");
            ps.setString(5, app.getNotes());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) app.setId(rs.getInt(1));
            }
        }
        return app;
    }

    /** All applications for a candidate (their own). */
    public List<Application> findByUserId(int userId) throws SQLException {
        String sql = """
            SELECT a.*, c.title AS cv_title, j.title AS job_title, j.company
            FROM applications a
            JOIN cvs c        ON a.cv_id        = c.id
            JOIN job_offers j ON a.job_offer_id = j.id
            WHERE a.user_id = ?
            ORDER BY a.applied_at DESC
            """;
        return queryApplications(sql, userId);
    }

    /** All applications received on offers posted by a recruiter. */
    public List<Application> findByRecruiterUserId(int recruiterId) throws SQLException {
        String sql = """
            SELECT a.*, c.title AS cv_title, j.title AS job_title, j.company
            FROM applications a
            JOIN cvs c        ON a.cv_id        = c.id
            JOIN job_offers j ON a.job_offer_id = j.id
            WHERE j.posted_by = ?
            ORDER BY a.applied_at DESC
            """;
        return queryApplications(sql, recruiterId);
    }

    /** All applications — for admin only. */
    public List<Application> findAll() throws SQLException {
        String sql = """
            SELECT a.*, c.title AS cv_title, j.title AS job_title, j.company
            FROM applications a
            JOIN cvs c        ON a.cv_id        = c.id
            JOIN job_offers j ON a.job_offer_id = j.id
            ORDER BY a.applied_at DESC
            """;
        List<Application> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getInstance();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Application app = mapRow(rs);
                app.setCvTitle(rs.getString("cv_title"));
                app.setJobTitle(rs.getString("job_title"));
                app.setCompany(rs.getString("company"));
                list.add(app);
            }
        }
        return list;
    }

    public void updateStatus(int appId, String status) throws SQLException {
        String sql = "UPDATE applications SET status=? WHERE id=?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, appId);
            ps.executeUpdate();
        }
    }

    public void delete(int appId) throws SQLException {
        String sql = "DELETE FROM applications WHERE id=?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, appId);
            ps.executeUpdate();
        }
    }

    public int countTotal() throws SQLException {
        try (Connection con = DatabaseConnection.getInstance();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM applications")) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications WHERE status=?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private List<Application> queryApplications(String sql, int param) throws SQLException {
        List<Application> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application app = mapRow(rs);
                    app.setCvTitle(rs.getString("cv_title"));
                    app.setJobTitle(rs.getString("job_title"));
                    app.setCompany(rs.getString("company"));
                    list.add(app);
                }
            }
        }
        return list;
    }

    private Application mapRow(ResultSet rs) throws SQLException {
        Application app = new Application();
        app.setId(rs.getInt("id"));
        app.setCvId(rs.getInt("cv_id"));
        app.setJobOfferId(rs.getInt("job_offer_id"));
        app.setUserId(rs.getInt("user_id"));
        app.setStatus(rs.getString("status"));
        app.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("applied_at");
        if (ts != null) app.setAppliedAt(ts.toLocalDateTime());
        return app;
    }
}
