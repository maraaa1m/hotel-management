package controller;

import model.Hotel;
import model.LongStayPricing;
import model.StandardPricing;
import model.WeekendPricing;

public class PricingController {
    private Hotel hotel;

    public PricingController(Hotel hotel) {
        this.hotel = hotel;
    }

    public String getCurrentRule() {
        return hotel.getPricingStrategy().getName();
    }

    // The concrete strategy is chosen here, at the edge of the app.
    public void useStandard() {
        hotel.setPricingStrategy(new StandardPricing());
    }

    public void useWeekend() {
        hotel.setPricingStrategy(new WeekendPricing());
    }

    public void useLongStay() {
        hotel.setPricingStrategy(new LongStayPricing());
    }
}