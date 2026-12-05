package model;

import java.time.LocalDateTime;

public abstract class Request {
    private Guest guest;
    private Room room;
    private LocalDateTime time;
    private Worker assignedWorker;
    private RequestState state = new PendingState();

    public Request(Guest guest, Room room) {
        this.guest = guest;
        this.room = room;
        this.time = LocalDateTime.now();
    }

    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public LocalDateTime getTime() { return time; }
    public Worker getAssignedWorker() { return assignedWorker; }

    public RequestStatus getStatus() {
        return state.getStatus();
    }

    // The request no longer checks its own status: it delegates to its current state.
    void assignTo(Worker worker) {
        state.assign(this, worker);
    }

    void markAsDone() {
        state.complete(this);
    }

    // Used only by the states, which live in the same package.
    void setState(RequestState state) {
        this.state = state;
    }

    void setAssignedWorker(Worker worker) {
        this.assignedWorker = worker;
    }

    public abstract double getCost();

    public abstract String getDescription();
}