package model;

import java.util.List;

public class FoodRequestCreator extends RequestCreator {
    private List<String> items;
    private double cost;

    public FoodRequestCreator(List<String> items, double cost) {
        this.items = items;
        this.cost = cost;
    }

    @Override
    protected Request createRequest(Guest guest, Room room) {
        return new FoodRequest(guest, room, items, cost);
    }
}