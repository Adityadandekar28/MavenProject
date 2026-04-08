package com.eventbooking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a booking made by a user for an event.
 */
public class Booking {

    public static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private int id;
    private int userId;
    private int eventId;
    private int numberOfTickets;
    private double totalAmount;
    private LocalDateTime bookingDate;
    private String status; // CONFIRMED, CANCELLED

    // For display purposes (joined fields)
    private String userName;
    private String eventName;

    public Booking() {}

    public Booking(int id, int userId, int eventId, int numberOfTickets,
                   double totalAmount, LocalDateTime bookingDate, String status) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.numberOfTickets = numberOfTickets;
        this.totalAmount = totalAmount;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    // Getters
    public int getId()                  { return id; }
    public int getUserId()              { return userId; }
    public int getEventId()             { return eventId; }
    public int getNumberOfTickets()     { return numberOfTickets; }
    public double getTotalAmount()      { return totalAmount; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public String getStatus()           { return status; }
    public String getUserName()         { return userName; }
    public String getEventName()        { return eventName; }

    // Setters
    public void setId(int id)                         { this.id = id; }
    public void setUserId(int userId)                 { this.userId = userId; }
    public void setEventId(int eventId)               { this.eventId = eventId; }
    public void setNumberOfTickets(int tickets)       { this.numberOfTickets = tickets; }
    public void setTotalAmount(double amount)         { this.totalAmount = amount; }
    public void setBookingDate(LocalDateTime date)    { this.bookingDate = date; }
    public void setStatus(String status)              { this.status = status; }
    public void setUserName(String userName)          { this.userName = userName; }
    public void setEventName(String eventName)        { this.eventName = eventName; }

    @Override
    public String toString() {
        return String.format(
            "Booking{id=%d, event='%s', user='%s', tickets=%d, amount=%.2f, date='%s', status='%s'}",
            id, eventName, userName, numberOfTickets, totalAmount,
            bookingDate.format(FORMATTER), status
        );
    }
}
