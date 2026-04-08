package com.eventbooking;

import com.eventbooking.model.Booking;
import com.eventbooking.model.Event;
import com.eventbooking.model.User;
import com.eventbooking.service.BookingService;
import com.eventbooking.service.EventService;
import com.eventbooking.service.UserService;
import com.eventbooking.util.DatabaseUtil;

import org.junit.jupiter.api.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Suite for Event Booking System.
 * Tests cover UserService, EventService, and BookingService.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EventBookingSystemTest {

    private static UserService    userService;
    private static EventService   eventService;
    private static BookingService bookingService;

    private static int testUserId;
    private static int testEventId;
    private static int testBookingId;

    @BeforeAll
    static void setupDatabase() {
        DatabaseUtil.initializeDatabase();
        userService    = new UserService();
        eventService   = new EventService();
        bookingService = new BookingService();
    }

    @AfterAll
    static void teardown() {
        DatabaseUtil.closeConnection();
    }

    // ────────────────────────────────────────────────────────
    //  USER SERVICE TESTS
    // ────────────────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("Should register a new user successfully")
    void testUserRegistration() {
        Optional<User> result = userService.register(
            "Test Student", "teststudent@college.com", "pass123"
        );
        assertTrue(result.isPresent(), "User should be registered successfully");
        testUserId = result.get().getId();
        assertEquals("Test Student", result.get().getName());
        assertEquals("USER", result.get().getRole());
        System.out.println("  [PASS] User registered with ID: " + testUserId);
    }

    @Test
    @Order(2)
    @DisplayName("Should reject duplicate email registration")
    void testDuplicateEmailRegistration() {
        Optional<User> result = userService.register(
            "Duplicate User", "teststudent@college.com", "pass123"
        );
        assertFalse(result.isPresent(), "Duplicate email should not be registered");
        System.out.println("  [PASS] Duplicate email correctly rejected.");
    }

    @Test
    @Order(3)
    @DisplayName("Should login with valid credentials")
    void testValidLogin() {
        Optional<User> result = userService.login("teststudent@college.com", "pass123");
        assertTrue(result.isPresent(), "Login should succeed with correct credentials");
        assertEquals("Test Student", result.get().getName());
        System.out.println("  [PASS] Login successful.");
    }

    @Test
    @Order(4)
    @DisplayName("Should reject invalid password")
    void testInvalidLogin() {
        Optional<User> result = userService.login("teststudent@college.com", "wrongpassword");
        assertFalse(result.isPresent(), "Login should fail with wrong password");
        System.out.println("  [PASS] Invalid login correctly rejected.");
    }

    @Test
    @Order(5)
    @DisplayName("Should throw exception for short password")
    void testShortPasswordValidation() {
        assertThrows(IllegalArgumentException.class, () ->
            userService.register("Test User", "new@test.com", "123"),
            "Short password should throw IllegalArgumentException"
        );
        System.out.println("  [PASS] Short password validation works.");
    }

    // ────────────────────────────────────────────────────────
    //  EVENT SERVICE TESTS
    // ────────────────────────────────────────────────────────

    @Test
    @Order(6)
    @DisplayName("Should create a new event successfully")
    void testCreateEvent() {
        Optional<Event> result = eventService.createEvent(
            "JUnit Test Concert", "A test event", "Test Venue, Pune",
            LocalDateTime.now().plusDays(10), 299.0, 100, "MUSIC"
        );
        assertTrue(result.isPresent(), "Event should be created successfully");
        testEventId = result.get().getId();
        assertEquals("JUnit Test Concert", result.get().getName());
        assertEquals(100, result.get().getTotalSeats());
        System.out.println("  [PASS] Event created with ID: " + testEventId);
    }

    @Test
    @Order(7)
    @DisplayName("Should reject event with past date")
    void testPastDateEvent() {
        assertThrows(IllegalArgumentException.class, () ->
            eventService.createEvent(
                "Old Event", "Past event", "Nowhere",
                LocalDateTime.now().minusDays(1), 100.0, 50, "SPORTS"
            ),
            "Past date should throw IllegalArgumentException"
        );
        System.out.println("  [PASS] Past date event correctly rejected.");
    }

    @Test
    @Order(8)
    @DisplayName("Should fetch all events")
    void testGetAllEvents() {
        List<Event> events = eventService.getAllEvents();
        assertNotNull(events, "Events list should not be null");
        assertFalse(events.isEmpty(), "Events list should not be empty");
        System.out.println("  [PASS] Total events in DB: " + events.size());
    }

    @Test
    @Order(9)
    @DisplayName("Should search events by keyword")
    void testSearchEvents() {
        List<Event> results = eventService.searchEvents("Concert");
        assertNotNull(results);
        assertFalse(results.isEmpty(), "Search should return at least one result");
        System.out.println("  [PASS] Search returned " + results.size() + " event(s).");
    }

    // ────────────────────────────────────────────────────────
    //  BOOKING SERVICE TESTS
    // ────────────────────────────────────────────────────────

    @Test
    @Order(10)
    @DisplayName("Should book an event successfully")
    void testBookEvent() {
        Optional<Booking> result = bookingService.bookEvent(testUserId, testEventId, 2);
        assertTrue(result.isPresent(), "Booking should succeed");
        testBookingId = result.get().getId();
        assertEquals(2, result.get().getNumberOfTickets());
        assertEquals(2 * 299.0, result.get().getTotalAmount(), 0.01);
        System.out.println("  [PASS] Booking created with ID: " + testBookingId);
    }

    @Test
    @Order(11)
    @DisplayName("Should reflect updated seat count after booking")
    void testSeatsUpdatedAfterBooking() {
        Optional<Event> event = eventService.getEventById(testEventId);
        assertTrue(event.isPresent());
        assertEquals(2, event.get().getBookedSeats());
        assertEquals(98, event.get().getAvailableSeats());
        System.out.println("  [PASS] Available seats updated correctly to: " + event.get().getAvailableSeats());
    }

    @Test
    @Order(12)
    @DisplayName("Should fetch user's bookings")
    void testGetUserBookings() {
        List<Booking> bookings = bookingService.getBookingsByUser(testUserId);
        assertNotNull(bookings);
        assertFalse(bookings.isEmpty());
        System.out.println("  [PASS] User has " + bookings.size() + " booking(s).");
    }

    @Test
    @Order(13)
    @DisplayName("Should cancel booking and release seats")
    void testCancelBooking() {
        boolean cancelled = bookingService.cancelBooking(testBookingId, testUserId, false);
        assertTrue(cancelled, "Booking should be cancelled successfully");

        // Verify seats are released
        Optional<Event> event = eventService.getEventById(testEventId);
        assertTrue(event.isPresent());
        assertEquals(0, event.get().getBookedSeats());
        System.out.println("  [PASS] Booking cancelled, seats released back to: " + event.get().getAvailableSeats());
    }

    @Test
    @Order(14)
    @DisplayName("Should not cancel an already-cancelled booking")
    void testDoubleCancelBooking() {
        // Booking is already cancelled from previous test
        assertThrows(IllegalStateException.class, () ->
            bookingService.cancelBooking(testBookingId, testUserId, false),
            "Cancelling an already-cancelled booking should throw IllegalStateException"
        );
        System.out.println("  [PASS] Double cancellation correctly rejected.");
    }
}
