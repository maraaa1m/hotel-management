package view;

import java.util.List;

import controller.PricingController;
import controller.RequestController;
import model.HotelObserver;
import model.Manager;
import model.Request;
import model.RequestEvent;
import model.Worker;

public class ManagerView implements HotelObserver {
    private Manager manager;
    private RequestController requestController;
    private PricingController pricingController;

    public ManagerView(Manager manager, RequestController requestController,
                       PricingController pricingController) {
        this.manager = manager;
        this.requestController = requestController;
        this.pricingController = pricingController;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Manager menu (" + manager.getName() + ") ---");
            System.out.println("1. Pending requests");
            System.out.println("2. Assign a request to a worker");
            System.out.println("3. Change the pricing rule");
            System.out.println("0. Back");
            int choice = ConsoleHelper.readInt("Choice: ");
            try {
                switch (choice) {
                    case 1 -> showPending();
                    case 2 -> assignRequest();
                    case 3 -> changePricing();
                    case 0 -> running = false;
                    default -> System.out.println("Unknown choice.");
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showPending() {
        List<Request> pending = requestController.getPendingRequests();
        if (pending.isEmpty()) {
            System.out.println("No pending request.");
            return;
        }
        for (int i = 0; i < pending.size(); i++) {
            System.out.println((i + 1) + ". " + pending.get(i).getDescription());
        }
    }

    private void assignRequest() {
        List<Request> pending = requestController.getPendingRequests();
        if (pending.isEmpty()) {
            System.out.println("No pending request.");
            return;
        }
        for (int i = 0; i < pending.size(); i++) {
            System.out.println((i + 1) + ". " + pending.get(i).getDescription());
        }
        int requestIndex = ConsoleHelper.readInt("Request to assign: ") - 1;
        if (requestIndex < 0 || requestIndex >= pending.size()) {
            System.out.println("Invalid choice.");
            return;
        }

        List<Worker> workers = requestController.getAssignableWorkers();
        for (int i = 0; i < workers.size(); i++) {
            System.out.println((i + 1) + ". " + workers.get(i).getName());
        }
        int workerIndex = ConsoleHelper.readInt("Worker: ") - 1;
        if (workerIndex < 0 || workerIndex >= workers.size()) {
            System.out.println("Invalid choice.");
            return;
        }

        requestController.assign(pending.get(requestIndex), workers.get(workerIndex));
        System.out.println("Request assigned.");
    }

    private void changePricing() {
        System.out.println("Current rule: " + pricingController.getCurrentRule());
        System.out.println("1. Standard");
        System.out.println("2. Weekend rate");
        System.out.println("3. Long stay");
        int choice = ConsoleHelper.readInt("New rule: ");
        switch (choice) {
            case 1 -> pricingController.useStandard();
            case 2 -> pricingController.useWeekend();
            case 3 -> pricingController.useLongStay();
            default -> {
                System.out.println("Invalid choice.");
                return;
            }
        }
        System.out.println("Pricing rule is now: " + pricingController.getCurrentRule());
    }

    // Observer: the manager is told about new and completed requests.
    @Override
    public void onRequestEvent(Request request, RequestEvent event) {
        if (event == RequestEvent.CREATED) {
            System.out.println("   [Notification to " + manager.getName() + "] New pending request: "
                    + request.getDescription());
        } else if (event == RequestEvent.DONE) {
            System.out.println("   [Notification to " + manager.getName() + "] Completed: "
                    + request.getDescription());
        }
    }
}