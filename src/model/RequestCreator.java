package model;

public abstract class RequestCreator {

    // The factory method: each concrete creator decides which request to build.
    protected abstract Request createRequest(Guest guest, Room room);

    // The shared logic, written once: create, then store.
    public Request submit(Hotel hotel, Guest guest, Room room) {
        Request request = createRequest(guest, room);
        hotel.addRequest(request);
        return request;
    }
}