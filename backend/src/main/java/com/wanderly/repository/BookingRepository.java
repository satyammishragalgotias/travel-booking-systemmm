package com.wanderly.repository;

import com.wanderly.model.Booking;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class BookingRepository {

    private final JdbcTemplate jdbcTemplate;

    public BookingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Booking> rowMapper = new RowMapper<>() {
        @Override
        public Booking mapRow(ResultSet rs, int rowNum) throws SQLException {
            Booking b = new Booking();
            b.setId(rs.getLong("id"));
            b.setBookingReference(rs.getString("booking_reference"));
            b.setPackageId(rs.getLong("package_id"));
            b.setCustomerName(rs.getString("customer_name"));
            b.setCustomerEmail(rs.getString("customer_email"));
            b.setCustomerPhone(rs.getString("customer_phone"));
            Date td = rs.getDate("travel_date");
            if (td != null) {
                b.setTravelDate(td.toLocalDate());
            }
            b.setTravelersCount(rs.getInt("travelers_count"));
            b.setTotalPrice(rs.getBigDecimal("total_price"));
            b.setPaymentMethod(rs.getString("payment_method"));
            b.setPaymentStatus(rs.getString("payment_status"));
            b.setStatus(rs.getString("status"));
            b.setSpecialRequests(rs.getString("special_requests"));

            Timestamp cat = rs.getTimestamp("created_at");
            if (cat != null) {
                b.setCreatedAt(cat.toLocalDateTime());
            }
            Timestamp uat = rs.getTimestamp("updated_at");
            if (uat != null) {
                b.setUpdatedAt(uat.toLocalDateTime());
            }

            // JOIN fields if present
            try {
                b.setPackageTitle(rs.getString("package_title"));
                b.setPackageLocation(rs.getString("package_location"));
            } catch (SQLException ignored) {
            }

            return b;
        }
    };

    public Booking insert(Booking b) {
        String sql = "INSERT INTO bookings (booking_reference, package_id, customer_name, customer_email, customer_phone, travel_date, travelers_count, total_price, payment_method, payment_status, status, special_requests) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, b.getBookingReference());
            ps.setLong(2, b.getPackageId());
            ps.setString(3, b.getCustomerName());
            ps.setString(4, b.getCustomerEmail());
            ps.setString(5, b.getCustomerPhone());
            ps.setDate(6, Date.valueOf(b.getTravelDate()));
            ps.setInt(7, b.getTravelersCount());
            ps.setBigDecimal(8, b.getTotalPrice());
            ps.setString(9, b.getPaymentMethod());
            ps.setString(10, b.getPaymentStatus());
            ps.setString(11, b.getStatus());
            ps.setString(12, b.getSpecialRequests());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            b.setId(keyHolder.getKey().longValue());
        }
        return b;
    }

    public Optional<Booking> findByReference(String reference) {
        String sql = "SELECT b.id, b.booking_reference, b.package_id, b.customer_name, b.customer_email, b.customer_phone, " +
                "b.travel_date, b.travelers_count, b.total_price, b.payment_method, b.payment_status, b.status, b.special_requests, " +
                "b.created_at, b.updated_at, p.title AS package_title, p.location AS package_location " +
                "FROM bookings b JOIN tour_packages p ON b.package_id = p.id WHERE LOWER(b.booking_reference) = LOWER(?)";
        try {
            Booking b = jdbcTemplate.queryForObject(sql, rowMapper, reference);
            return Optional.ofNullable(b);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<Booking> findByEmail(String email) {
        String sql = "SELECT b.id, b.booking_reference, b.package_id, b.customer_name, b.customer_email, b.customer_phone, " +
                "b.travel_date, b.travelers_count, b.total_price, b.payment_method, b.payment_status, b.status, b.special_requests, " +
                "b.created_at, b.updated_at, p.title AS package_title, p.location AS package_location " +
                "FROM bookings b JOIN tour_packages p ON b.package_id = p.id WHERE LOWER(b.customer_email) = LOWER(?) ORDER BY b.created_at DESC";
        return jdbcTemplate.query(sql, rowMapper, email);
    }

    public List<Booking> findAll() {
        String sql = "SELECT b.id, b.booking_reference, b.package_id, b.customer_name, b.customer_email, b.customer_phone, " +
                "b.travel_date, b.travelers_count, b.total_price, b.payment_method, b.payment_status, b.status, b.special_requests, " +
                "b.created_at, b.updated_at, p.title AS package_title, p.location AS package_location " +
                "FROM bookings b JOIN tour_packages p ON b.package_id = p.id ORDER BY b.created_at DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public boolean updateStatus(String reference, String status) {
        String sql = "UPDATE bookings SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE LOWER(booking_reference) = LOWER(?)";
        int rows = jdbcTemplate.update(sql, status, reference);
        return rows > 0;
    }
}
