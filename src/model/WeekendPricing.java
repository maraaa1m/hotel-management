package model;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class WeekendPricing implements PricingStrategy {
    private static final double WEEKEND_FACTOR = 1.2;

    @Override
    public double computeTotal(Room room, LocalDate checkIn, LocalDate checkOut) {
        double total = 0;
        for (LocalDate night = checkIn; night.isBefore(checkOut); night = night.plusDays(1)) {
            double price = room.getPricePerNight();
            DayOfWeek day = night.getDayOfWeek();
            if (day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY) {
                price = price * WEEKEND_FACTOR;
            }
            total += price;
        }
        return total;
    }

    @Override
    public String getName() {
        return "Weekend rate (+20% on Friday and Saturday nights)";
    }
}