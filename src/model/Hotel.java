package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hotel {
    private List<Room> rooms = new ArrayList<>();
    private List<Worker> workers = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private List<Request> requests = new ArrayList<>();
    private List<HotelObserver> observers = new ArrayList<>();
    private PricingStrategy pricingStrategy = new StandardPricing();

    // ----- Observer: the subscription mechanism -----

    public void subscribe(HotelObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(HotelObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(Request request, RequestEvent event) {
        for (HotelObserver observer : observers) {
            observer.onRequestEvent(request, event);
        }
    }

    // ----- Rooms, workers, bookings -----
    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }
    public void addRoom(Room room) {
        rooms.add(room);
    }

    public void addWorker(Worker worker) {
        workers.add(worker);
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public List<Worker> getWorkers() {
        return Collections.unmodifiableList(workers);
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    public boolean isRoomFree(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Booking booking : bookings) {
            if (booking.getRoom() == room
                    && checkIn.isBefore(booking.getCheckOut())
                    && checkOut.isAfter(booking.getCheckIn())) {
                return false;
            }
        }
        return true;
    }

    public List<Room> getAvailableRooms(LocalDate checkIn, LocalDate checkOut) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if (isRoomFree(room, checkIn, checkOut)) {
                result.add(room);
            }
        }
        return result;
    }

    public Booking bookRoom(Guest guest, Room room, LocalDate checkIn, LocalDate checkOut) {
        if (!isRoomFree(room, checkIn, checkOut)) {
            throw new IllegalStateException("Room " + room.getNumber() + " is not free on these dates");
        }
        Booking booking = new Booking(guest, room, checkIn, checkOut, pricingStrategy);
        bookings.add(booking);
        return booking;
    }
    // ----- Requests (each change notifies the subscribers) -----

    public List<Request> getRequests() {
        return Collections.unmodifiableList(requests);
    }

    public void addRequest(Request request) {
        requests.add(request);
        notifyObservers(request, RequestEvent.CREATED);
    }

    public void assignRequest(Request request, Worker worker, LocalDateTime when) {
        if (!worker.isOnShift(when)) {
            throw new IllegalStateException("Worker " + worker.getName() + " is not on shift");
        }
        request.assignTo(worker);
        notifyObservers(request, RequestEvent.ASSIGNED);
    }

    public void completeRequest(Request request) {
        request.markAsDone();
        notifyObservers(request, RequestEvent.DONE);
    }
}
