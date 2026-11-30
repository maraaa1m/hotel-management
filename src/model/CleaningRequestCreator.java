package model;

public class CleaningRequestCreator extends RequestCreator {

    @Override
    protected Request createRequest(Guest guest, Room room) {
        return new CleaningRequest(guest, room);
    }
}