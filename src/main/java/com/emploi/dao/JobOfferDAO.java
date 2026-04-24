package com.emploi.dao;

import com.emploi.models.JobOffer;
import com.emploi.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for the {@code job_offers} table.
 */
public class JobOfferDAO {

    public JobOffer save(JobOffer offer) throws SQLException {
        String sql = "INSERT INTO job_offers (title, company, location, description, required_skills, salary_range, contract_type, posted_by) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, offer.getTitle());
            ps.setString(2, offer.getCompany());
            ps.setString(3, offer.getLocation());
            ps.setString(4, offer.getDescription());
            ps.setString(5, offer.getRequiredSkills());
            ps.setString(6, offer.getSalaryRange());
            ps.setString(7, offer.getContractType());
            if (offer.getPostedBy() > 0) ps.setInt(8, offer.getPostedBy());
            else ps.setNull(8, Types.INTEGER);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) offer.setId(rs.getInt(1));
            }
        }
        return offer;
    }

    public List<JobOffer> findAll() throws SQLException {
        String sql = "SELECT * FROM job_offers ORDER BY created_at DESC";
        List<JobOffer> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getInstance();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Optional<JobOffer> findById(int id) throws SQLException {
        String sql = "SELECT * FROM job_offers WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<JobOffer> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM job_offers WHERE title LIKE ? OR company LIKE ? OR required_skills LIKE ?";
        List<JobOffer> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM job_offers WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private JobOffer mapRow(ResultSet rs) throws SQLException {
        JobOffer jo = new JobOffer();
        jo.setId(rs.getInt("id"));
        jo.setTitle(rs.getString("title"));
        jo.setCompany(rs.getString("company"));
        jo.setLocation(rs.getString("location"));
        jo.setDescription(rs.getString("description"));
        jo.setRequiredSkills(rs.getString("required_skills"));
        jo.setSalaryRange(rs.getString("salary_range"));
        jo.setContractType(rs.getString("contract_type"));
        jo.setPostedBy(rs.getInt("posted_by"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) jo.setCreatedAt(ts.toLocalDateTime());
        return jo;
    }

    // ── STATS ─────────────────────────────────────────────────
    public int countTotal() throws SQLException {
        try (Connection con = DatabaseConnection.getInstance();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM job_offers")) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}
