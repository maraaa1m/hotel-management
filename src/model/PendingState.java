package model;

public class PendingState implements RequestState {

    @Override
    public void assign(Request request, Worker worker) {
        request.setAssignedWorker(worker);
        request.setState(new AssignedState());
    }

    @Override
    public void complete(Request request) {
        throw new IllegalStateException("A request must be assigned before it can be done");
    }

    @Override
    public RequestStatus getStatus() {
        return RequestStatus.PENDING;
    }
}