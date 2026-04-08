package com.eventbooking.dao;

import com.eventbooking.model.Booking;
import com.eventbooking.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Booking operations.
 */
public class BookingDAO {

    /**
     * Maps a ResultSet row to a Booking object.
     * Expects columns from bookings JOIN users JOIN events.
     */
    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getInt("event_id"),
            rs.getInt("number_of_tickets"),
            rs.getDouble("total_amount"),
            rs.getTimestamp("booking_date").toLocalDateTime(),
            rs.getString("status")
        );
        // Optional joined fields (may be null if not joined)
        try { b.setUserName(rs.getString("user_name")); } catch (SQLException ignored) {}
        try { b.setEventName(rs.getString("event_name")); } catch (SQLException ignored) {}
        return b;
    }

    /**
     * Saves a new booking and returns the generated booking ID.
     */
    public int save(Booking booking) {
        String sql = "INSERT INTO bookings (user_id, event_id, number_of_tickets, total_amount, booking_date, status) " +
                     "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, 'CONFIRMED')";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getEventId());
            ps.setInt(3, booking.getNumberOfTickets());
            ps.setDouble(4, booking.getTotalAmount());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Save booking failed: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Finds a booking by ID with user and event names joined.
     */
    public Optional<Booking> findById(int id) {
        String sql = "SELECT b.*, u.name AS user_name, e.name AS event_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.id " +
                     "JOIN events e ON b.event_id = e.id " +
                     "WHERE b.id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Find booking by id failed: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Returns all bookings for a specific user.
     */
    public List<Booking> findByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, u.name AS user_name, e.name AS event_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.id " +
                     "JOIN events e ON b.event_id = e.id " +
                     "WHERE b.user_id = ? ORDER BY b.booking_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) bookings.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Find bookings by userId failed: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Returns all bookings (admin view).
     */
    public List<Booking> findAll() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, u.name AS user_name, e.name AS event_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.id " +
                     "JOIN events e ON b.event_id = e.id " +
                     "ORDER BY b.booking_date DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) bookings.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Find all bookings failed: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Cancels a booking by updating its status to CANCELLED.
     */
    public boolean cancel(int bookingId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ? AND status = 'CONFIRMED'";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Cancel booking failed: " + e.getMessage());
        }
        return false;
    }

    /**
     * Returns total revenue for a given event.
     */
    public double getTotalRevenueForEvent(int eventId) {
        String sql = "SELECT SUM(total_amount) FROM bookings WHERE event_id = ? AND status = 'CONFIRMED'";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Get revenue failed: " + e.getMessage());
        }
        return 0.0;
    }
}
