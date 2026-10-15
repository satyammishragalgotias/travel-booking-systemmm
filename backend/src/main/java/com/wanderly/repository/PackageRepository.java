package com.wanderly.repository;

import com.wanderly.model.TourPackage;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class PackageRepository {

    private final JdbcTemplate jdbcTemplate;

    public PackageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<TourPackage> rowMapper = new RowMapper<>() {
        @Override
        public TourPackage mapRow(ResultSet rs, int rowNum) throws SQLException {
            TourPackage p = new TourPackage();
            p.setId(rs.getLong("id"));
            long destId = rs.getLong("destination_id");
            if (!rs.wasNull()) {
                p.setDestinationId(destId);
            }
            p.setTitle(rs.getString("title"));
            p.setLocation(rs.getString("location"));
            p.setDays(rs.getString("days"));
            p.setPrice(rs.getBigDecimal("price"));
            p.setImageUrl(rs.getString("image_url"));
            p.setTag(rs.getString("tag"));
            p.setDescription(rs.getString("description"));
            p.setAvailableSlots(rs.getInt("available_slots"));

            Timestamp cat = rs.getTimestamp("created_at");
            if (cat != null) {
                p.setCreatedAt(cat.toLocalDateTime());
            }
            Timestamp uat = rs.getTimestamp("updated_at");
            if (uat != null) {
                p.setUpdatedAt(uat.toLocalDateTime());
            }
            return p;
        }
    };

    public List<TourPackage> search(String query, Double maxPrice) {
        StringBuilder sql = new StringBuilder("SELECT id, destination_id, title, location, days, price, image_url, tag, description, available_slots, created_at, updated_at FROM tour_packages WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (LOWER(title) LIKE ? OR LOWER(location) LIKE ?)");
            String pattern = "%" + query.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }

        if (maxPrice != null && maxPrice > 0) {
            sql.append(" AND price <= ?");
            params.add(maxPrice);
        }

        sql.append(" ORDER BY price ASC");

        return jdbcTemplate.query(sql.toString(), rowMapper, params.toArray());
    }

    public Optional<TourPackage> findById(Long id) {
        String sql = "SELECT id, destination_id, title, location, days, price, image_url, tag, description, available_slots, created_at, updated_at FROM tour_packages WHERE id = ?";
        try {
            TourPackage p = jdbcTemplate.queryForObject(sql, rowMapper, id);
            return Optional.ofNullable(p);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public boolean decrementSlots(Long packageId, int count) {
        String sql = "UPDATE tour_packages SET available_slots = available_slots - ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND available_slots >= ?";
        int updated = jdbcTemplate.update(sql, count, packageId, count);
        return updated > 0;
    }

    public void incrementSlots(Long packageId, int count) {
        String sql = "UPDATE tour_packages SET available_slots = available_slots + ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        jdbcTemplate.update(sql, count, packageId);
    }
}
