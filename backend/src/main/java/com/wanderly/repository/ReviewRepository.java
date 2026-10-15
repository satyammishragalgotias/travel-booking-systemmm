package com.wanderly.repository;

import com.wanderly.model.Review;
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
import java.util.List;

@Repository
public class ReviewRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReviewRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Review> rowMapper = new RowMapper<>() {
        @Override
        public Review mapRow(ResultSet rs, int rowNum) throws SQLException {
            Review r = new Review();
            r.setId(rs.getLong("id"));
            r.setPackageId(rs.getLong("package_id"));
            r.setReviewerName(rs.getString("reviewer_name"));
            r.setReviewerEmail(rs.getString("reviewer_email"));
            r.setRating(rs.getInt("rating"));
            r.setComment(rs.getString("comment"));
            Timestamp ts = rs.getTimestamp("created_at");
            if (ts != null) {
                r.setCreatedAt(ts.toLocalDateTime());
            }
            return r;
        }
    };

    public Review insert(Review r) {
        String sql = "INSERT INTO reviews (package_id, reviewer_name, reviewer_email, rating, comment) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, r.getPackageId());
            ps.setString(2, r.getReviewerName());
            ps.setString(3, r.getReviewerEmail());
            ps.setInt(4, r.getRating());
            ps.setString(5, r.getComment());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            r.setId(keyHolder.getKey().longValue());
        }
        return r;
    }

    public List<Review> findByPackageId(Long packageId) {
        String sql = "SELECT id, package_id, reviewer_name, reviewer_email, rating, comment, created_at FROM reviews WHERE package_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, rowMapper, packageId);
    }

    public List<Review> findAll() {
        String sql = "SELECT id, package_id, reviewer_name, reviewer_email, rating, comment, created_at FROM reviews ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }
}
