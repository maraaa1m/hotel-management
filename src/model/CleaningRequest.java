package model;

public class CleaningRequest extends Request {

    public CleaningRequest(Guest guest, Room room) {
        super(guest, room);
    }

    @Override
    public double getCost() {
        return 0.0;
    }

    @Override
    public String getDescription() {
        return "Cleaning of room " + getRoom().getNumber();
    }
}