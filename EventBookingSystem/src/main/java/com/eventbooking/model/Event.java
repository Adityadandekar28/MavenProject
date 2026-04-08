package com.eventbooking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents an event in the Event Booking System.
 */
public class Event {

    public static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private int id;
    private String name;
    private String description;
    private String venue;
    private LocalDateTime eventDate;
    private double ticketPrice;
    private int totalSeats;
    private int bookedSeats;
    private String category; // MUSIC, SPORTS, CONFERENCE, WORKSHOP, etc.

    public Event() {}

    public Event(int id, String name, String description, String venue,
                 LocalDateTime eventDate, double ticketPrice,
                 int totalSeats, int bookedSeats, String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.venue = venue;
        this.eventDate = eventDate;
        this.ticketPrice = ticketPrice;
        this.totalSeats = totalSeats;
        this.bookedSeats = bookedSeats;
        this.category = category;
    }

    // Getters
    public int getId()               { return id; }
    public String getName()          { return name; }
    public String getDescription()   { return description; }
    public String getVenue()         { return venue; }
    public LocalDateTime getEventDate() { return eventDate; }
    public double getTicketPrice()   { return ticketPrice; }
    public int getTotalSeats()       { return totalSeats; }
    public int getBookedSeats()      { return bookedSeats; }
    public String getCategory()      { return category; }
    public int getAvailableSeats()   { return totalSeats - bookedSeats; }

    // Setters
    public void setId(int id)                       { this.id = id; }
    public void setName(String name)                { this.name = name; }
    public void setDescription(String description)  { this.description = description; }
    public void setVenue(String venue)              { this.venue = venue; }
    public void setEventDate(LocalDateTime date)    { this.eventDate = date; }
    public void setTicketPrice(double price)        { this.ticketPrice = price; }
    public void setTotalSeats(int seats)            { this.totalSeats = seats; }
    public void setBookedSeats(int seats)           { this.bookedSeats = seats; }
    public void setCategory(String category)        { this.category = category; }

    public boolean hasAvailableSeats() {
        return bookedSeats < totalSeats;
    }

    @Override
    public String toString() {
        return String.format(
            "Event{id=%d, name='%s', venue='%s', date='%s', price=%.2f, available=%d/%d, category='%s'}",
            id, name, venue, eventDate.format(FORMATTER), ticketPrice, getAvailableSeats(), totalSeats, category
        );
    }
}
