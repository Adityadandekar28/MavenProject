package com.eventbooking.dao;

import com.eventbooking.model.Event;
import com.eventbooking.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Event operations.
 */
public class EventDAO {

    /**
     * Maps a ResultSet row to an Event object.
     */
    private Event mapRow(ResultSet rs) throws SQLException {
        return new Event(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getString("venue"),
            rs.getTimestamp("event_date").toLocalDateTime(),
            rs.getDouble("ticket_price"),
            rs.getInt("total_seats"),
            rs.getInt("booked_seats"),
            rs.getString("category")
        );
    }

    /**
     * Saves a new event and returns the generated ID.
     */
    public int save(Event event) {
        String sql = "INSERT INTO events (name, description, venue, event_date, ticket_price, total_seats, booked_seats, category) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 0, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, event.getName());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getVenue());
            ps.setTimestamp(4, Timestamp.valueOf(event.getEventDate()));
            ps.setDouble(5, event.getTicketPrice());
            ps.setInt(6, event.getTotalSeats());
            ps.setString(7, event.getCategory());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Save event failed: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Finds an event by its ID.
     */
    public Optional<Event> findById(int id) {
        String sql = "SELECT * FROM events WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Find event by id failed: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Returns all events ordered by event date.
     */
    public List<Event> findAll() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY event_date";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) events.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Find all events failed: " + e.getMessage());
        }
        return events;
    }

    /**
     * Returns only upcoming events with available seats.
     */
    public List<Event> findUpcomingAvailable() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE event_date > NOW() AND booked_seats < total_seats ORDER BY event_date";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) events.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Find upcoming events failed: " + e.getMessage());
        }
        return events;
    }

    /**
     * Searches events by name or category (case-insensitive).
     */
    public List<Event> search(String keyword) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE LOWER(name) LIKE ? OR LOWER(category) LIKE ? ORDER BY event_date";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) events.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Search events failed: " + e.getMessage());
        }
        return events;
    }

    /**
     * Updates the booked_seats count for an event.
     * @param delta positive to book, negative to cancel
     */
    public boolean updateBookedSeats(int eventId, int delta) {
        String sql = "UPDATE events SET booked_seats = booked_seats + ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, delta);
            ps.setInt(2, eventId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Update booked seats failed: " + e.getMessage());
        }
        return false;
    }

    /**
     * Updates event details.
     */
    public boolean update(Event event) {
        String sql = "UPDATE events SET name=?, description=?, venue=?, event_date=?, " +
                     "ticket_price=?, total_seats=?, category=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, event.getName());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getVenue());
            ps.setTimestamp(4, Timestamp.valueOf(event.getEventDate()));
            ps.setDouble(5, event.getTicketPrice());
            ps.setInt(6, event.getTotalSeats());
            ps.setString(7, event.getCategory());
            ps.setInt(8, event.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Update event failed: " + e.getMessage());
        }
        return false;
    }

    /**
     * Deletes an event by ID.
     */
    public boolean delete(int eventId) {
        String sql = "DELETE FROM events WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[DAO ERROR] Delete event failed: " + e.getMessage());
        }
        return false;
    }
}
