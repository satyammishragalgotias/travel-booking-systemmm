package com.wanderly.repository;

import com.wanderly.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> rowMapper = new RowMapper<>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User u = new User();
            u.setId(rs.getLong("id"));
            u.setEmail(rs.getString("email"));
            u.setPasswordHash(rs.getString("password_hash"));
            u.setFullName(rs.getString("full_name"));
            u.setPhone(rs.getString("phone"));
            u.setRole(rs.getString("role"));
            Timestamp cat = rs.getTimestamp("created_at");
            if (cat != null) {
                u.setCreatedAt(cat.toLocalDateTime());
            }
            Timestamp uat = rs.getTimestamp("updated_at");
            if (uat != null) {
                u.setUpdatedAt(uat.toLocalDateTime());
            }
            return u;
        }
    };

    public User insert(User u) {
        String sql = "INSERT INTO users (email, password_hash, full_name, phone, role) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, u.getEmail().trim().toLowerCase());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getFullName().trim());
            ps.setString(4, u.getPhone());
            ps.setString(5, u.getRole() != null ? u.getRole() : "USER");
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            u.setId(keyHolder.getKey().longValue());
        }
        return u;
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id, email, password_hash, full_name, phone, role, created_at, updated_at FROM users WHERE LOWER(email) = LOWER(?)";
        try {
            User u = jdbcTemplate.queryForObject(sql, rowMapper, email.trim());
            return Optional.ofNullable(u);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<User> findById(Long id) {
        String sql = "SELECT id, email, password_hash, full_name, phone, role, created_at, updated_at FROM users WHERE id = ?";
        try {
            User u = jdbcTemplate.queryForObject(sql, rowMapper, id);
            return Optional.ofNullable(u);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}
