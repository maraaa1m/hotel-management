package model;

public class EquipmentRequest extends Request {
    private String item;
    private int quantity;

    public EquipmentRequest(Guest guest, Room room, String item, int quantity) {
        super(guest, room);
        this.item = item;
        this.quantity = quantity;
    }

    @Override
    public double getCost() {
        return 0.0;
    }

    @Override
    public String getDescription() {
        return "Equipment for room " + getRoom().getNumber() + ": " + quantity + " x " + item;
    }
}