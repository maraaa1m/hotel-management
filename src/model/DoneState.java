package model;

public class DoneState implements RequestState {

    @Override
    public void assign(Request request, Worker worker) {
        throw new IllegalStateException("Request is already done");
    }

    @Override
    public void complete(Request request) {
        throw new IllegalStateException("Request is already done");
    }

    @Override
    public RequestStatus getStatus() {
        return RequestStatus.DONE;
    }
}