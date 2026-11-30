package controller;

import model.Booking;
import model.Payment;
import model.PaymentService;

public class PaymentController {
    private PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public Payment pay(Booking booking, String method) {
        return paymentService.pay(booking, method);
    }
}