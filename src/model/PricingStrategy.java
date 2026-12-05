package model;

import java.time.LocalDate;

public interface PricingStrategy {
    double computeTotal(Room room, LocalDate checkIn, LocalDate checkOut);

    String getName();
}