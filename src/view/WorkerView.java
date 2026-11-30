package view;

import java.util.List;

import controller.RequestController;
import controller.ShiftController;
import model.HotelObserver;
import model.Request;
import model.RequestEvent;
import model.Shift;
import model.Worker;

public class WorkerView implements HotelObserver {
    private Worker worker;
    private ShiftController shiftController;
    private RequestController requestController;

    public WorkerView(Worker worker, ShiftController shiftController, RequestController requestController) {
        this.worker = worker;
        this.shiftController = shiftController;
        this.requestController = requestController;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Worker menu (" + worker.getName() + ") ---");
            System.out.println("1. My shifts");
            System.out.println("2. My assigned requests");
            System.out.println("3. Mark a request as done");
            System.out.println("0. Back");
            int choice = ConsoleHelper.readInt("Choice: ");
            try {
                switch (choice) {
                    case 1 -> showShifts();
                    case 2 -> showAssignedRequests();
                    case 3 -> completeRequest();
                    case 0 -> running = false;
                    default -> System.out.println("Unknown choice.");
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showShifts() {
        List<Shift> shifts = shiftController.getShiftsOf(worker);
        if (shifts.isEmpty()) {
            System.out.println("You have no shift.");
            return;
        }
        for (Shift shift : shifts) {
            System.out.println(shift.getDay() + " | " + shift.getStartTime() + " -> " + shift.getEndTime());
        }
    }

    private void showAssignedRequests() {
        List<Request> requests = requestController.getRequestsAssignedTo(worker);
        if (requests.isEmpty()) {
            System.out.println("No request assigned to you.");
            return;
        }
        for (int i = 0; i < requests.size(); i++) {
            System.out.println((i + 1) + ". " + requests.get(i).getDescription());
        }
    }

    private void completeRequest() {
        List<Request> requests = requestController.getRequestsAssignedTo(worker);
        if (requests.isEmpty()) {
            System.out.println("No request assigned to you.");
            return;
        }
        for (int i = 0; i < requests.size(); i++) {
            System.out.println((i + 1) + ". " + requests.get(i).getDescription());
        }
        int index = ConsoleHelper.readInt("Request done: ") - 1;
        if (index < 0 || index >= requests.size()) {
            System.out.println("Invalid choice.");
            return;
        }
        requestController.complete(requests.get(index));
        System.out.println("Marked as done.");
    }

    // Observer: a worker is told when a request is assigned to them.
    @Override
    public void onRequestEvent(Request request, RequestEvent event) {
        if (event == RequestEvent.ASSIGNED && request.getAssignedWorker() == worker) {
            System.out.println("   [Notification to " + worker.getName() + "] New task: "
                    + request.getDescription());
        }
    }
}