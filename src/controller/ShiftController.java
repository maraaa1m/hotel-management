package controller;

import java.util.List;

import model.Shift;
import model.Worker;

public class ShiftController {

    public List<Shift> getShiftsOf(Worker worker) {
        return worker.getShifts();
    }
}