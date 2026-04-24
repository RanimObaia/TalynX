package com.emploi.dao;

import com.emploi.models.Skill;
import com.emploi.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the {@code skills} table.
 */
public class SkillDAO {

    public Skill save(Skill skill) throws SQLException {
        String sql = "INSERT INTO skills (cv_id, skill_name, level) VALUES (?,?,?)";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, skill.getCvId());
            ps.setString(2, skill.getSkillName());
            ps.setString(3, skill.getLevel());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) skill.setId(rs.getInt(1));
            }
        }
        return skill;
    }

    public List<Skill> findByCvId(int cvId) throws SQLException {
        String sql = "SELECT * FROM skills WHERE cv_id = ?";
        List<Skill> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cvId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Skill(
                        rs.getInt("id"),
                        rs.getInt("cv_id"),
                        rs.getString("skill_name"),
                        rs.getString("level")
                    ));
                }
            }
        }
        return list;
    }

    public void deleteByCvId(int cvId) throws SQLException {
        String sql = "DELETE FROM skills WHERE cv_id = ?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cvId);
            ps.executeUpdate();
        }
    }

    public void delete(int skillId) throws SQLException {
        String sql = "DELETE FROM skills WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            ps.executeUpdate();
        }
    }
}
