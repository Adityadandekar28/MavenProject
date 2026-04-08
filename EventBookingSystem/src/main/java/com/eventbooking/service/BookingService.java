package com.eventbooking.service;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.model.Booking;
import com.eventbooking.model.Event;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for Booking-related business logic.
 */
public class BookingService {

    private final BookingDAO  bookingDAO  = new BookingDAO();
    private final EventService eventService = new EventService();

    /**
     * Books tickets for a user to an event.
     * @return created Booking with ID, or empty if booking failed
     */
    public Optional<Booking> bookEvent(int userId, int eventId, int numberOfTickets) {
        if (numberOfTickets <= 0)
            throw new IllegalArgumentException("Number of tickets must be at least 1.");

        Optional<Event> optEvent = eventService.getEventById(eventId);
        if (optEvent.isEmpty())
            throw new IllegalArgumentException("Event not found.");

        Event event = optEvent.get();

        if (!event.hasAvailableSeats())
            throw new IllegalStateException("Sorry, this event is fully booked.");

        if (event.getAvailableSeats() < numberOfTickets)
            throw new IllegalStateException("Only " + event.getAvailableSeats() + " seat(s) available.");

        double totalAmount = event.getTicketPrice() * numberOfTickets;

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setEventId(eventId);
        booking.setNumberOfTickets(numberOfTickets);
        booking.setTotalAmount(totalAmount);
        booking.setStatus("CONFIRMED");

        int id = bookingDAO.save(booking);
        if (id <= 0)
            return Optional.empty();

        // Reserve seats in the event table
        eventService.reserveSeats(eventId, numberOfTickets);

        booking.setId(id);
        booking.setEventName(event.getName());
        return Optional.of(booking);
    }

    /**
     * Cancels a confirmed booking and releases the seats back.
     * @return true if cancelled successfully
     */
    public boolean cancelBooking(int bookingId, int requestingUserId, boolean isAdmin) {
        Optional<Booking> opt = bookingDAO.findById(bookingId);
        if (opt.isEmpty())
            throw new IllegalArgumentException("Booking not found.");

        Booking booking = opt.get();

        // Only the booking owner or an admin may cancel
        if (!isAdmin && booking.getUserId() != requestingUserId)
            throw new SecurityException("You are not authorized to cancel this booking.");

        if (!"CONFIRMED".equalsIgnoreCase(booking.getStatus()))
            throw new IllegalStateException("This booking is already cancelled.");

        boolean cancelled = bookingDAO.cancel(bookingId);
        if (cancelled) {
            eventService.releaseSeats(booking.getEventId(), booking.getNumberOfTickets());
        }
        return cancelled;
    }

    /**
     * Returns all bookings for a specific user.
     */
    public List<Booking> getBookingsByUser(int userId) {
        return bookingDAO.findByUserId(userId);
    }

    /**
     * Returns all bookings in the system (admin view).
     */
    public List<Booking> getAllBookings() {
        return bookingDAO.findAll();
    }

    /**
     * Returns the total revenue generated for a specific event.
     */
    public double getRevenueForEvent(int eventId) {
        return bookingDAO.getTotalRevenueForEvent(eventId);
    }
}
