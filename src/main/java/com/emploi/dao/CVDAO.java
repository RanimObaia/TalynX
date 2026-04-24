package com.emploi.dao;

import com.emploi.models.CV;
import com.emploi.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for the {@code cvs} table.
 */
public class CVDAO {

    // ── CREATE ────────────────────────────────────────────────

    public CV save(CV cv) throws SQLException {
        String sql = "INSERT INTO cvs (user_id, title, summary, education, experience, languages, hobbies) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, cv.getUserId());
            ps.setString(2, cv.getTitle());
            ps.setString(3, cv.getSummary());
            ps.setString(4, cv.getEducation());
            ps.setString(5, cv.getExperience());
            ps.setString(6, cv.getLanguages());
            ps.setString(7, cv.getHobbies());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) cv.setId(rs.getInt(1));
            }
        }
        return cv;
    }

    // ── READ ──────────────────────────────────────────────────

    /** Returns all CVs belonging to a user. */
    public List<CV> findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM cvs WHERE user_id = ? ORDER BY updated_at DESC";
        List<CV> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Optional<CV> findById(int id) throws SQLException {
        String sql = "SELECT * FROM cvs WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    // ── UPDATE ────────────────────────────────────────────────

    public void update(CV cv) throws SQLException {
        String sql = "UPDATE cvs SET title=?, summary=?, education=?, experience=?, languages=?, hobbies=? WHERE id=?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cv.getTitle());
            ps.setString(2, cv.getSummary());
            ps.setString(3, cv.getEducation());
            ps.setString(4, cv.getExperience());
            ps.setString(5, cv.getLanguages());
            ps.setString(6, cv.getHobbies());
            ps.setInt(7, cv.getId());
            ps.executeUpdate();
        }
    }

    // ── DELETE ────────────────────────────────────────────────

    public void delete(int cvId) throws SQLException {
        String sql = "DELETE FROM cvs WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cvId);
            ps.executeUpdate();
        }
    }

    // ── HELPER ───────────────────────────────────────────────

    private CV mapRow(ResultSet rs) throws SQLException {
        CV cv = new CV();
        cv.setId(rs.getInt("id"));
        cv.setUserId(rs.getInt("user_id"));
        cv.setTitle(rs.getString("title"));
        cv.setSummary(rs.getString("summary"));
        cv.setEducation(rs.getString("education"));
        cv.setExperience(rs.getString("experience"));
        cv.setLanguages(rs.getString("languages"));
        cv.setHobbies(rs.getString("hobbies"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) cv.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) cv.setUpdatedAt(ua.toLocalDateTime());
        return cv;
    }

    // ── STATS ─────────────────────────────────────────────────
    public int countTotal() throws SQLException {
        try (Connection con = DatabaseConnection.getInstance();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM cvs")) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}
