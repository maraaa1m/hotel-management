# Hotel Management

TP01 MCLDP: design patterns (GoF) applied to a Java application structured as **MVC**.
University Abdelhamid Mehri Constantine 2, Master 1 Software Engineering.

Authors : Boudebiza Maha Maram, Bendjaballah Adem, Hobar assia



## Overview

A console application that manages a small hotel. Guests look at available rooms, book and pay online, and request room service. Workers see their shifts and handle the requests assigned to them. A manager assigns requests to workers who are on shift and chooses the pricing rule.

## Features

| Role | What they can do |
|---|---|
| Guest | See available rooms by dates, book a room, pay a booking, request room service (cleaning, food, equipment), follow their requests |
| Worker | See their shifts, see the requests assigned to them, mark a request as done |
| Manager | See pending requests, assign a request to a worker who is on shift, change the pricing rule |

## Architecture (MVC)

| Layer | Package | Role |
|---|---|---|
| Model | `model` | Business data and rules. It never imports a View or a Controller. |
| View | `view` | Console screens (menus, input, display, notifications). |
| Controller | `controller` | Receives actions from the Views and calls the Model. |

Dependencies go one way: View -> Controller -> Model. The Views also implement `HotelObserver`, an interface that lives in the Model, so the Model never knows a concrete View.

## Design patterns

| Pattern | Family | Where | Why |
|---|---|---|---|
| Factory Method | Creational | `RequestCreator` and its three concrete creators, producing `Request` subclasses | Each request type needs different data. Creation is moved out of the controller, so a new type means new classes and no edits to existing code. |
| Adapter | Structural | `PaymentProcessor`, `PaymentGatewayAdapter`, `external.ExternalPaymentGateway` | The payment service has an incompatible interface (cents, token, status code) and cannot be modified. The adapter translates. |
| Observer | Behavioral | `Hotel` (publisher), `HotelObserver`, `GuestView`, `WorkerView`, `ManagerView`, `log.ActivityLogger` | Any number of subscribers must be told when a request changes, without the Model knowing them. One `GuestView` per guest subscribes at login, and the logger subscribes without any change to `Hotel`. |
| Strategy | Behavioral | `PricingStrategy`, `StandardPricing`, `WeekendPricing`, `LongStayPricing`, used by `Booking` | Several pricing rules that can be swapped at runtime. Each booking keeps the rule it was created with. |
| State | Behavioral | `RequestState`, `PendingState`, `AssignedState`, `DoneState`, used by `Request` | The lifecycle of a request (pending, assigned, done): each stage knows what is allowed and what comes next. |

## Project structure

```text
src/
  model/        Hotel, Room, Booking, Payment, Shift, Person, Guest, Worker (Cleaner,
                RoomServiceWorker, Manager), Request (Cleaning, Food, Equipment),
                RequestCreator + concrete creators, HotelObserver, RequestEvent,
                PaymentProcessor, PaymentGatewayAdapter, PaymentService,
                PricingStrategy + 3 rules, RequestState + 3 states, enums
  view/         GuestView, WorkerView, ManagerView, ConsoleHelper
  controller/   BookingController, PaymentController, ShiftController,
                RequestController, PricingController
  external/     ExternalPaymentGateway (stands for third-party code)
  log/          ActivityLogger (an Observer that writes events to activity.log)
  Main.java     Wiring: sample data, controllers, views, subscriptions
```

## Build and run

Requires a JDK (17 or later, tested with 21).

```bash
javac -d out src/model/*.java src/external/*.java src/controller/*.java src/view/*.java src/log/*.java src/Main.java
java -cp out Main
```

Sample data: three rooms (101, 102, 201), a cleaner who works all day (Amine), a room service worker who works 12:00 to 22:00 (Sara) and a manager (Karim). Guests are created by typing a name at login.

## Quick walkthrough

1. Log in as a guest, book a room, then request room service (food, for example). The guest and the manager are notified.
2. As the manager, assign the request to a worker on shift. The worker and the guest are notified. Assigning Sara outside 12:00 to 22:00 is refused.
3. As the worker, mark the request as done.
4. Check `activity.log`: one line per event, written by a subscriber the Hotel does not know about.
5. As the manager, change the pricing rule, then book again to see the new total. Earlier bookings keep their price.

## Design decisions and limits

- Room types are an enum (they differ by data only); requests and worker roles use inheritance (they differ by behavior).
- Availability is computed from dates; bookings in the past are refused.
- Payment is simulated; the external gateway is a fake class standing for third-party code.
- One console simulates all roles, there is no login, and data is kept in memory only.
- Possible improvements: a graphical interface (only the Views and `Main` would change), more pricing rules, persistence.

## Diagrams

UML class diagrams (global and one per pattern) and the Observer sequence diagram are in the `docs/` folder.