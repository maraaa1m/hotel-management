package controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Booking;
import model.Guest;
import model.Hotel;
import model.Room;

public class BookingController {
    private Hotel hotel;

    public BookingController(Hotel hotel) {
        this.hotel = hotel;
    }

    public List<Room> getAvailableRooms(LocalDate checkIn, LocalDate checkOut) {
        return hotel.getAvailableRooms(checkIn, checkOut);
    }

    public Room findRoom(int number) {
        for (Room room : hotel.getRooms()) {
            if (room.getNumber() == number) {
                return room;
            }
        }
        return null;
    }

    public Booking book(Guest guest, Room room, LocalDate checkIn, LocalDate checkOut) {
        return hotel.bookRoom(guest, room, checkIn, checkOut);
    }

    public List<Booking> getBookingsOf(Guest guest) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : hotel.getBookings()) {
            if (booking.getGuest() == guest) {
                result.add(booking);
            }
        }
        return result;
    }
}