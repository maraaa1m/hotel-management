package model;

import java.util.List;

public class FoodRequest extends Request {
    private List<String> items;
    private double cost;

    public FoodRequest(Guest guest, Room room, List<String> items, double cost) {
        super(guest, room);
        this.items = List.copyOf(items);
        this.cost = cost;
    }

    public List<String> getItems() { return items; }

    @Override
    public double getCost() {
        return cost;
    }

    @Override
    public String getDescription() {
        return "Food order for room " + getRoom().getNumber() + ": " + items;
    }
}