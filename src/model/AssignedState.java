package model;

public class AssignedState implements RequestState {

    @Override
    public void assign(Request request, Worker worker) {
        throw new IllegalStateException("Request is already assigned");
    }

    @Override
    public void complete(Request request) {
        request.setState(new DoneState());
    }

    @Override
    public RequestStatus getStatus() {
        return RequestStatus.ASSIGNED;
    }
}