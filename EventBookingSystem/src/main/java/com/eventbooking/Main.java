package com.eventbooking;

import com.eventbooking.model.Booking;
import com.eventbooking.model.Event;
import com.eventbooking.model.User;
import com.eventbooking.service.BookingService;
import com.eventbooking.service.EventService;
import com.eventbooking.service.UserService;
import com.eventbooking.util.DatabaseUtil;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.json.JavalinJackson;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Main {
    private static final UserService userService = new UserService();
    private static final EventService eventService = new EventService();
    private static final BookingService bookingService = new BookingService();

    public static void main(String[] args) {
        DatabaseUtil.initializeDatabase();
        
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
            config.jsonMapper(new JavalinJackson(mapper));
        }).start(8080);

        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║       WEB EVENT BOOKING SYSTEM v2.0              ║");
        System.out.println("  ║ Server running at: http://localhost:8080         ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");

        // API endpoints
        app.post("/api/auth/login", ctx -> {
            LoginRequest req = ctx.bodyAsClass(LoginRequest.class);
            Optional<User> user = userService.login(req.email, req.password);
            if (user.isPresent()) {
                ctx.json(user.get());
            } else {
                ctx.status(401).result("Invalid credentials");
            }
        });

        app.post("/api/auth/register", ctx -> {
            RegisterRequest req = ctx.bodyAsClass(RegisterRequest.class);
            try {
                Optional<User> user = userService.register(req.name, req.email, req.password);
                if (user.isPresent()) {
                    ctx.json(user.get());
                } else {
                    ctx.status(400).result("Email already exists");
                }
            } catch (Exception e) {
                ctx.status(400).result(e.getMessage());
            }
        });

        app.get("/api/events", ctx -> {
            String role = ctx.queryParam("role");
            if ("ADMIN".equals(role)) {
                ctx.json(eventService.getAllEvents());
            } else {
                ctx.json(eventService.getAvailableEvents());
            }
        });
        
        app.get("/api/events/search", ctx -> {
            String query = ctx.queryParam("q");
            ctx.json(eventService.searchEvents(query));
        });

        app.post("/api/events", ctx -> {
            EventRequest req = ctx.bodyAsClass(EventRequest.class);
            try {
               LocalDateTime dt = LocalDateTime.parse(req.eventDate, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
               Optional<Event> ev = eventService.createEvent(req.name, req.description, req.venue, dt, req.ticketPrice, req.totalSeats, req.category);
               if(ev.isPresent()){
                   ctx.json(ev.get());
               } else {
                   ctx.status(400).result("Failed to create event");
               }
            } catch (Exception e) {
                ctx.status(400).result(e.getMessage());
            }
        });
        
        app.delete("/api/events/{id}", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            boolean deleted = eventService.deleteEvent(id);
            if(deleted) ctx.status(200).result("Deleted");
            else ctx.status(400).result("Failed to delete event, might have active bookings");
        });

        app.post("/api/bookings", ctx -> {
            BookingRequest req = ctx.bodyAsClass(BookingRequest.class);
            try {
                Optional<Booking> booking = bookingService.bookEvent(req.userId, req.eventId, req.tickets);
                if (booking.isPresent()) ctx.json(booking.get());
                else ctx.status(400).result("Booking failed");
            } catch (Exception e) {
                ctx.status(400).result(e.getMessage());
            }
        });

        app.get("/api/bookings/user/{userId}", ctx -> {
            int userId = Integer.parseInt(ctx.pathParam("userId"));
            ctx.json(bookingService.getBookingsByUser(userId));
        });

        app.delete("/api/bookings/{id}", ctx -> {
            int bookingId = Integer.parseInt(ctx.pathParam("id"));
            int reqUserId = Integer.parseInt(ctx.queryParam("userId"));
            boolean isAdmin = Boolean.parseBoolean(ctx.queryParam("isAdmin"));
            try {
                boolean success = bookingService.cancelBooking(bookingId, reqUserId, isAdmin);
                if (success) ctx.status(200).result("Cancelled");
                else ctx.status(400).result("Failed to cancel");
            } catch (Exception e) {
                ctx.status(400).result(e.getMessage());
            }
        });

        app.get("/api/admin/bookings", ctx -> {
            ctx.json(bookingService.getAllBookings());
        });

        app.get("/api/admin/users", ctx -> {
            ctx.json(userService.getAllUsers());
        });

        app.get("/api/admin/revenue", ctx -> {
            List<Event> events = eventService.getAllEvents();
            List<RevenueResponse> revenueList = events.stream().map(e -> {
                double revenue = bookingService.getRevenueForEvent(e.getId());
                return new RevenueResponse(e.getId(), e.getName(), e.getBookedSeats(), e.getTotalSeats(), revenue);
            }).collect(Collectors.toList());
            ctx.json(revenueList);
        });
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            DatabaseUtil.closeConnection();
        }));
    }

    // DTOs for requests and responses
    public static class LoginRequest { public String email; public String password; }
    public static class RegisterRequest { public String name; public String email; public String password; }
    public static class EventRequest { 
        public String name; public String description; public String venue;
        public String eventDate; public double ticketPrice; public int totalSeats; public String category;
    }
    public static class BookingRequest { public int userId; public int eventId; public int tickets; }
    public static class RevenueResponse {
        public int id; public String eventName; public int booked; public int total; public double revenue;
        public RevenueResponse(int id, String n, int b, int t, double r) { this.id=id; this.eventName=n; this.booked=b; this.total=t; this.revenue=r;}
    }
}
