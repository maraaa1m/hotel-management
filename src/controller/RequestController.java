package controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.CleaningRequestCreator;
import model.EquipmentRequestCreator;
import model.FoodRequestCreator;
import model.Guest;
import model.Hotel;
import model.Request;
import model.RequestStatus;
import model.Room;
import model.Worker;
import model.Manager;

public class RequestController {
    private Hotel hotel;

    public RequestController(Hotel hotel) {
        this.hotel = hotel;
    }

    // The concrete creator is chosen here, once, at the edge of the app.
    public Request requestCleaning(Guest guest, Room room) {
        return new CleaningRequestCreator().submit(hotel, guest, room);
    }

    public Request requestFood(Guest guest, Room room, List<String> items, double cost) {
        return new FoodRequestCreator(items, cost).submit(hotel, guest, room);
    }

    public Request requestEquipment(Guest guest, Room room, String item, int quantity) {
        return new EquipmentRequestCreator(item, quantity).submit(hotel, guest, room);
    }

    public List<Request> getPendingRequests() {
        List<Request> result = new ArrayList<>();
        for (Request request : hotel.getRequests()) {
            if (request.getStatus() == RequestStatus.PENDING) {
                result.add(request);
            }
        }
        return result;
    }

    public List<Request> getRequestsAssignedTo(Worker worker) {
        List<Request> result = new ArrayList<>();
        for (Request request : hotel.getRequests()) {
            if (request.getAssignedWorker() == worker
                    && request.getStatus() == RequestStatus.ASSIGNED) {
                result.add(request);
            }
        }
        return result;
    }

    public List<Request> getRequestsOf(Guest guest) {
        List<Request> result = new ArrayList<>();
        for (Request request : hotel.getRequests()) {
            if (request.getGuest() == guest) {
                result.add(request);
            }
        }
        return result;
    }

    public void assign(Request request, Worker worker) {
        hotel.assignRequest(request, worker, LocalDateTime.now());
    }

    public void complete(Request request) {
        hotel.completeRequest(request);
    }
        public List<Worker> getAssignableWorkers() {
        List<Worker> result = new ArrayList<>();
        for (Worker worker : hotel.getWorkers()) {
            if (!(worker instanceof Manager)) {
                result.add(worker);
            }
        }
        return result;
    }
}