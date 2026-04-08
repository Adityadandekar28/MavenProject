package com.eventbooking.service;

import com.eventbooking.dao.EventDAO;
import com.eventbooking.model.Event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Event-related business logic.
 */
public class EventService {

    private final EventDAO eventDAO = new EventDAO();

    /**
     * Creates a new event (admin only).
     */
    public Optional<Event> createEvent(String name, String description, String venue,
                                        LocalDateTime eventDate, double ticketPrice,
                                        int totalSeats, String category) {

        if (name == null || name.isBlank())   throw new IllegalArgumentException("Event name cannot be empty.");
        if (venue == null || venue.isBlank())  throw new IllegalArgumentException("Venue cannot be empty.");
        if (ticketPrice < 0)                   throw new IllegalArgumentException("Ticket price cannot be negative.");
        if (totalSeats <= 0)                   throw new IllegalArgumentException("Total seats must be positive.");
        if (eventDate == null || eventDate.isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Event date must be in the future.");

        Event event = new Event(0, name.trim(), description, venue.trim(),
                eventDate, ticketPrice, totalSeats, 0, category);
        int id = eventDAO.save(event);
        if (id > 0) {
            event.setId(id);
            return Optional.of(event);
        }
        return Optional.empty();
    }

    /**
     * Returns all events in the system.
     */
    public List<Event> getAllEvents() {
        return eventDAO.findAll();
    }

    /**
     * Returns only upcoming events with seats available.
     */
    public List<Event> getAvailableEvents() {
        return eventDAO.findUpcomingAvailable();
    }

    /**
     * Searches events by keyword (name or category).
     */
    public List<Event> searchEvents(String keyword) {
        if (keyword == null || keyword.isBlank())
            return getAvailableEvents();
        return eventDAO.search(keyword.trim());
    }

    /**
     * Finds an event by its ID.
     */
    public Optional<Event> getEventById(int id) {
        return eventDAO.findById(id);
    }

    /**
     * Updates an existing event's details (admin only).
     */
    public boolean updateEvent(Event event) {
        return eventDAO.update(event);
    }

    /**
     * Deletes an event by ID (admin only).
     */
    public boolean deleteEvent(int eventId) {
        return eventDAO.delete(eventId);
    }

    /**
     * Increments booked seats for an event (called during booking).
     */
    public boolean reserveSeats(int eventId, int count) {
        Optional<Event> opt = eventDAO.findById(eventId);
        if (opt.isEmpty()) return false;
        Event event = opt.get();
        if (event.getAvailableSeats() < count) return false;
        return eventDAO.updateBookedSeats(eventId, count);
    }

    /**
     * Decrements booked seats for an event (called during cancellation).
     */
    public boolean releaseSeats(int eventId, int count) {
        return eventDAO.updateBookedSeats(eventId, -count);
    }
}
