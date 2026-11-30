package model;

public interface PaymentProcessor {
    boolean pay(double amount, String method);
}