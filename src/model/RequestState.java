package model;

public interface RequestState {
    void assign(Request request, Worker worker);

    void complete(Request request);

    RequestStatus getStatus();
}