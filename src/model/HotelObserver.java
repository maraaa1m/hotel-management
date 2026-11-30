package model;

public interface HotelObserver {
    void onRequestEvent(Request request, RequestEvent event);
}