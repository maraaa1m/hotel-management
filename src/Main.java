import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import controller.BookingController;
import controller.PaymentController;
import controller.RequestController;
import controller.ShiftController;
import controller.PricingController;
import external.ExternalPaymentGateway;
import log.ActivityLogger;
import model.Cleaner;
import model.Guest;
import model.Hotel;
import model.Manager;
import model.PaymentGatewayAdapter;
import model.PaymentService;
import model.Room;
import model.RoomServiceWorker;
import model.RoomType;
import model.Shift;
import model.Worker;
import view.ConsoleHelper;
import view.GuestView;
import view.ManagerView;
import view.WorkerView;

public class Main {
    public static void main(String[] args) {
        // ----- Model: sample data -----
        Hotel hotel = new Hotel();
        hotel.addRoom(new Room(101, 1, 50.0, RoomType.SINGLE));
        hotel.addRoom(new Room(102, 1, 80.0, RoomType.DOUBLE));
        hotel.addRoom(new Room(201, 2, 150.0, RoomType.SUITE));

        Worker cleaner = new Cleaner("Amine", "amine@hotel.com");
        Worker waiter = new RoomServiceWorker("Sara", "sara@hotel.com");
        Manager manager = new Manager("Karim", "karim@hotel.com");
        hotel.addWorker(cleaner);
        hotel.addWorker(waiter);
        hotel.addWorker(manager);

        for (int d = 0; d < 7; d++) {
            LocalDate day = LocalDate.now().plusDays(d);
            cleaner.addShift(new Shift(cleaner, day, LocalTime.MIN, LocalTime.MAX));
            waiter.addShift(new Shift(waiter, day, LocalTime.of(12, 0), LocalTime.of(22, 0)));
        }

        // ----- Controllers -----
        BookingController bookingController = new BookingController(hotel);
        PaymentController paymentController = new PaymentController(
                new PaymentService(new PaymentGatewayAdapter(new ExternalPaymentGateway())));
        ShiftController shiftController = new ShiftController();
        RequestController requestController = new RequestController(hotel);

        // ----- Views for the staff -----
        WorkerView cleanerView = new WorkerView(cleaner, shiftController, requestController);
        WorkerView waiterView = new WorkerView(waiter, shiftController, requestController);
        PricingController pricingController = new PricingController(hotel);
        ManagerView managerView = new ManagerView(manager, requestController, pricingController);

        // ----- Observer: subscribers of different kinds join the Hotel -----
        hotel.subscribe(cleanerView);
        hotel.subscribe(waiterView);
        hotel.subscribe(managerView);
        hotel.subscribe(new ActivityLogger("activity.log"));

        // Guests are not known in advance: each new guest gets a View and subscribes at login.
        Map<String, GuestView> guestViews = new HashMap<>();

        boolean running = true;
        while (running) {
            System.out.println("\n=== Hotel Management ===");
            System.out.println("1. Guest (log in with a name)");
            System.out.println("2. Cleaner (Amine)");
            System.out.println("3. Room service (Sara)");
            System.out.println("4. Manager (Karim)");
            System.out.println("0. Exit");
            int choice = ConsoleHelper.readInt("Choose a number: ");
            switch (choice) {
                case 1 -> {
                    String name = ConsoleHelper.readLine("Guest name: ");
                    if (name.isEmpty()) {
                        System.out.println("A name is required.");
                        break;
                    }
                    String key = name.toLowerCase();
                    GuestView view = guestViews.get(key);
                    if (view == null) {
                        Guest guest = new Guest(name, "n/a");
                        view = new GuestView(guest, bookingController, paymentController, requestController);
                        hotel.subscribe(view);
                        guestViews.put(key, view);
                        System.out.println("New guest registered: " + name);
                    }
                    view.show();
                }
                case 2 -> cleanerView.show();
                case 3 -> waiterView.show();
                case 4 -> managerView.show();
                case 0 -> running = false;
                default -> System.out.println("Unknown choice.");
            }
        }
        System.out.println("Goodbye.");
    }
}