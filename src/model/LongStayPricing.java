package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LongStayPricing implements PricingStrategy {
    private static final long MIN_NIGHTS = 7;
    private static final double DISCOUNT_FACTOR = 0.9;

    @Override
    public double computeTotal(Room room, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * room.getPricePerNight();
        if (nights >= MIN_NIGHTS) {
            total = total * DISCOUNT_FACTOR;
        }
        return total;
    }

    @Override
    public String getName() {
        return "Long stay (10% off from 7 nights)";
    }
}