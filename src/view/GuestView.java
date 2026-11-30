package view;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import controller.BookingController;
import controller.PaymentController;
import controller.RequestController;
import model.Booking;
import model.Guest;
import model.HotelObserver;
import model.Payment;
import model.Request;
import model.RequestEvent;
import model.Room;

public class GuestView implements HotelObserver {
    private Guest guest;
    private BookingController bookingController;
    private PaymentController paymentController;
    private RequestController requestController;

    public GuestView(Guest guest, BookingController bookingController,
                     PaymentController paymentController, RequestController requestController) {
        this.guest = guest;
        this.bookingController = bookingController;
        this.paymentController = paymentController;
        this.requestController = requestController;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Guest menu (" + guest.getName() + ") ---");
            System.out.println("1. See available rooms");
            System.out.println("2. Book a room");
            System.out.println("3. Pay a booking");
            System.out.println("4. Request room service");
            System.out.println("5. My requests");
            System.out.println("0. Back");
            int choice = ConsoleHelper.readInt("Choice: ");
            try {
                switch (choice) {
                    case 1 -> showAvailableRooms();
                    case 2 -> bookRoom();
                    case 3 -> payBooking();
                    case 4 -> requestService();
                    case 5 -> showMyRequests();
                    case 0 -> running = false;
                    default -> System.out.println("Unknown choice.");
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showAvailableRooms() {
        LocalDate in = ConsoleHelper.readDate("Check-in");
        LocalDate out = ConsoleHelper.readDate("Check-out");
        List<Room> rooms = bookingController.getAvailableRooms(in, out);
        if (rooms.isEmpty()) {
            System.out.println("No room available on these dates.");
            return;
        }
        for (Room room : rooms) {
            System.out.println("Room " + room.getNumber() + " | " + room.getType()
                    + " | floor " + room.getFloor() + " | " + room.getPricePerNight() + " per night");
        }
    }

    private void bookRoom() {
        LocalDate in = ConsoleHelper.readDate("Check-in");
        LocalDate out = ConsoleHelper.readDate("Check-out");
        int number = ConsoleHelper.readInt("Room number: ");
        Room room = bookingController.findRoom(number);
        if (room == null) {
            System.out.println("No such room.");
            return;
        }
        Booking booking = bookingController.book(guest, room, in, out);
        System.out.println("Booked room " + number + " for " + booking.getNumberOfNights()
                + " night(s). Total: " + booking.getTotalPrice());
    }

    private Booking chooseBooking(String prompt) {
        List<Booking> bookings = bookingController.getBookingsOf(guest);
        if (bookings.isEmpty()) {
            System.out.println("You have no booking yet.");
            return null;
        }
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            System.out.println((i + 1) + ". Room " + b.getRoom().getNumber() + " | "
                    + b.getCheckIn() + " -> " + b.getCheckOut() + " | " + b.getTotalPrice());
        }
        int index = ConsoleHelper.readInt(prompt) - 1;
        if (index < 0 || index >= bookings.size()) {
            System.out.println("Invalid choice.");
            return null;
        }
        return bookings.get(index);
    }

    private void payBooking() {
        Booking booking = chooseBooking("Booking to pay: ");
        if (booking == null) {
            return;
        }
        String method = ConsoleHelper.readLine("Payment method (for example card): ");
        Payment payment = paymentController.pay(booking, method);
        System.out.println("Payment " + payment.getStatus() + " (" + payment.getAmount() + ")");
    }

    private void requestService() {
        Booking booking = chooseBooking("Which booking is the request for: ");
        if (booking == null) {
            return;
        }
        Room room = booking.getRoom();
        System.out.println("1. Cleaning");
        System.out.println("2. Food");
        System.out.println("3. Equipment (iron, towels...)");
        int type = ConsoleHelper.readInt("Type of request: ");
        switch (type) {
            case 1 -> requestController.requestCleaning(guest, room);
            case 2 -> {
                String items = ConsoleHelper.readLine("Items (comma separated): ");
                double cost = ConsoleHelper.readDouble("Total cost: ");
                List<String> list = Arrays.asList(items.split("\\s*,\\s*"));
                requestController.requestFood(guest, room, list, cost);
            }
            case 3 -> {
                String item = ConsoleHelper.readLine("Item: ");
                int quantity = ConsoleHelper.readInt("Quantity: ");
                requestController.requestEquipment(guest, room, item, quantity);
            }
            default -> System.out.println("Unknown type.");
        }
    }

    private void showMyRequests() {
        List<Request> requests = requestController.getRequestsOf(guest);
        if (requests.isEmpty()) {
            System.out.println("You have no request.");
            return;
        }
        for (Request request : requests) {
            String worker = request.getAssignedWorker() == null ? "-" : request.getAssignedWorker().getName();
            System.out.println(request.getDescription() + " | " + request.getStatus() + " | worker: " + worker);
        }
    }

    // Observer: called by the Hotel whenever a request changes.
    @Override
    public void onRequestEvent(Request request, RequestEvent event) {
        if (request.getGuest() == guest) {
            System.out.println("   [Notification to " + guest.getName() + "] "
                    + request.getDescription() + " -> " + event);
        }
    }
}