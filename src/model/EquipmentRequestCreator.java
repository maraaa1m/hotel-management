package model;

public class EquipmentRequestCreator extends RequestCreator {
    private String item;
    private int quantity;

    public EquipmentRequestCreator(String item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    @Override
    protected Request createRequest(Guest guest, Room room) {
        return new EquipmentRequest(guest, room, item, quantity);
    }
}