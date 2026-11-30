package model;

import java.time.LocalDateTime;

public abstract class Request {
    private Guest guest;
    private Room room;
    private LocalDateTime time;
    private RequestStatus status;
    private Worker assignedWorker;

    public Request(Guest guest, Room room) {
        this.guest = guest;
        this.room = room;
        this.time = LocalDateTime.now();
        this.status = RequestStatus.PENDING;
    }

    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public LocalDateTime getTime() { return time; }
    public RequestStatus getStatus() { return status; }
    public Worker getAssignedWorker() { return assignedWorker; }

    public void assignTo(Worker worker) {
        this.assignedWorker = worker;
        this.status = RequestStatus.ASSIGNED;
    }

    public void markAsDone() {
        if (assignedWorker == null) {
            throw new IllegalStateException("A request must be assigned before it can be done");
        }
        this.status = RequestStatus.DONE;
    }

    public abstract double getCost();

    public abstract String getDescription();
}