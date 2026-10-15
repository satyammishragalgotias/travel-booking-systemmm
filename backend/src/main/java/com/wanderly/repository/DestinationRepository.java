package com.wanderly.repository;

import com.wanderly.model.Destination;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class DestinationRepository {

    private final JdbcTemplate jdbcTemplate;

    public DestinationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Destination> rowMapper = new RowMapper<>() {
        @Override
        public Destination mapRow(ResultSet rs, int rowNum) throws SQLException {
            Destination d = new Destination();
            d.setId(rs.getLong("id"));
            d.setName(rs.getString("name"));
            d.setCountry(rs.getString("country"));
            d.setStartingPrice(rs.getBigDecimal("starting_price"));
            d.setImageUrl(rs.getString("image_url"));
            d.setDescription(rs.getString("description"));
            Timestamp ts = rs.getTimestamp("created_at");
            if (ts != null) {
                d.setCreatedAt(ts.toLocalDateTime());
            }
            return d;
        }
    };

    public List<Destination> findAll() {
        String sql = "SELECT id, name, country, starting_price, image_url, description, created_at FROM destinations ORDER BY id ASC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Destination> findById(Long id) {
        String sql = "SELECT id, name, country, starting_price, image_url, description, created_at FROM destinations WHERE id = ?";
        try {
            Destination d = jdbcTemplate.queryForObject(sql, rowMapper, id);
            return Optional.ofNullable(d);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<Destination> findByName(String name) {
        String sql = "SELECT id, name, country, starting_price, image_url, description, created_at FROM destinations WHERE LOWER(name) = LOWER(?)";
        try {
            Destination d = jdbcTemplate.queryForObject(sql, rowMapper, name);
            return Optional.ofNullable(d);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}
