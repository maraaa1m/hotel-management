import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import external.ExternalPaymentGateway;
import model.*;

public class ModelDemo {
    public static void main(String[] args) {
        Hotel hotel = new Hotel();
        Room r101 = new Room(101, 1, 50.0, RoomType.SINGLE);
        Room r201 = new Room(201, 2, 120.0, RoomType.SUITE);
        hotel.addRoom(r101);
        hotel.addRoom(r201);

        Guest guest = new Guest("Maram", "0540535402");
        LocalDate in = LocalDate.of(2026, 12, 10);
        LocalDate out = LocalDate.of(2026, 12, 13);

        System.out.println("Free rooms before booking: " + hotel.getAvailableRooms(in, out).size());

        Booking booking = hotel.bookRoom(guest, r101, in, out);
        System.out.println("Nights: " + booking.getNumberOfNights());
        System.out.println("Total price: " + booking.getTotalPrice());
        System.out.println("Free rooms after booking: " + hotel.getAvailableRooms(in, out).size());

        try {
            hotel.bookRoom(guest, r101, LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 12));
        } catch (IllegalStateException e) {
            System.out.println("Refused: " + e.getMessage());
        }

        Payment payment = new Payment(booking, "card");
        System.out.println("Payment: " + payment.getAmount() + " " + payment.getStatus());
        payment.markAsPaid();
        System.out.println("Payment: " + payment.getAmount() + " " + payment.getStatus());

        Worker cleaner = new Cleaner("maha", "maha@example.com");
        cleaner.addShift(new Shift(cleaner, in, LocalTime.of(8, 0), LocalTime.of(16, 0)));
        System.out.println("On shift at 10:00: " + cleaner.isOnShift(LocalDateTime.of(2026, 12, 10, 10, 0)));
        System.out.println("On shift at 18:00: " + cleaner.isOnShift(LocalDateTime.of(2026, 12, 10, 18, 0)));

        hotel.subscribe((req, event) ->
                System.out.println("[Observer] " + event + " -> " + req.getDescription()));

        RequestCreator creator = new FoodRequestCreator(List.of("Pizza", "Water"), 12.5);
        Request request = creator.submit(hotel, guest, r101);
        hotel.assignRequest(request, cleaner, LocalDateTime.of(2026, 12, 10, 10, 0));
        hotel.completeRequest(request);

        Request second = new CleaningRequestCreator().submit(hotel, guest, r101);
        try {
            hotel.assignRequest(second, cleaner, LocalDateTime.of(2026, 12, 10, 18, 0));
        } catch (IllegalStateException e) {
            System.out.println("Refused: " + e.getMessage());
        }

        PaymentService paymentService = new PaymentService(new PaymentGatewayAdapter(new ExternalPaymentGateway()));
        Payment onlinePayment = paymentService.pay(booking, "card");
        System.out.println("Online payment: " + onlinePayment.getAmount() + " " + onlinePayment.getStatus());
        Payment failedPayment = paymentService.pay(booking, "");
        System.out.println("Online payment (empty method): " + failedPayment.getAmount() + " " + failedPayment.getStatus());
    }
}