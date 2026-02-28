# 🏋️ FitLife Gym Management System

A Java console application simulating a gym management platform built for advanced OOP practice.
Members join the gym, book fitness classes, and manage their memberships. Trainers oversee their
class schedules and track revenue. An admin monitors the full operation and generates reports.
The project focuses on a **double Strategy pattern** — one for membership pricing, one for payment
— with a clean three-state booking lifecycle.

---

## 📁 Project Structure

```
├── Main.java                        # Entry point — login loop and all menus
├── GymSystem.java                   # Central controller — manages all data
│
├── model/users
│   ├── User.java                    # Abstract base class for all users
│   ├── Member.java                  # Member role — books classes, holds membership
│   ├── Trainer.java                 # Trainer role — manages classes, tracks revenue
│   └── Admin.java                   # Admin role — reports, booking completion
│
├── model/
│   ├── FitnessClass.java            # A class session with trainer, schedule, capacity
│   ├── Booking.java                 # Member-to-class booking with payment
│   └── Membership.java              # Subscription with pricing and payment strategies
│
├── enums/
│   ├── MembershipType.java          # BASIC, PREMIUM, VIP (with price multipliers)
│   └── BookingStatus.java           # CONFIRMED, COMPLETED, CANCELLED
│
├── strategy/payment
│   ├── PaymentStrategy.java         # Interface — pay(), getMethodName()
│   ├── CashPayment.java             # Cash at front desk
│   └── CardPayment.java             # Card with 16-digit validation
│
├── strategy/pricing
│   ├── MembershipPricingStrategy.java  # Interface — calculatePrice(), getStrategyName()
│   ├── MonthlyPricing.java          # Base rate x tier multiplier per month
│   └── AnnualPricing.java           # 12 months x tier multiplier x annual discount
│
└── exceptions/
    ├── ClassFullException.java
    ├── BookingNotFoundException.java
    ├── InvalidLoginException.java
    ├── InactiveMembershipException.java
    └── InvalidPaymentException.java
```

> **Note:** All files are in the default package (same folder). The structure above reflects logical grouping only.

---

## ▶️ How to Run

### Requirements
- Java 11 or higher (uses `LocalDate` from `java.time`)

### Compile
```bash
javac *.java
```

### Run
```bash
java Main
```

---

## 🔐 Sample Login Credentials

| Username       | Password   | Role    | Membership |
|----------------|------------|---------|------------|
| `alice`        | `pass111`  | Member  | Premium    |
| `bob`          | `pass222`  | Member  | Basic      |
| `carol`        | `pass333`  | Member  | VIP        |
| `yoga_anna`    | `pass123`  | Trainer | —          |
| `hiit_nick`    | `pass456`  | Trainer | —          |
| `pilates_mary` | `pass789`  | Trainer | —          |
| `admin`        | `admin123` | Admin   | —          |

---

## ✅ Features

### Member
- View all available fitness classes with occupancy info
- Book a class — membership validity is checked before confirming
- View full booking history
- Cancel a confirmed booking (spot is freed immediately)
- View active membership details
- Renew membership — choose pricing plan and payment method

### Trainer
- View assigned classes with live occupancy rates
- View total revenue from completed sessions

### Admin
- View all members with tier and status info
- View all classes with trainer and occupancy
- View all bookings across the system
- Mark a booking as completed (triggers revenue tracking)
- Generate full gym report

---

## 🧱 OOP Concepts Demonstrated

| Concept | Where Applied |
|---|---|
| **Inheritance** | `Member`, `Trainer`, `Admin` extend `User` |
| **Abstract Classes** | `User` |
| **Interfaces** | `PaymentStrategy`, `MembershipPricingStrategy` |
| **Polymorphism** | `pay()`, `calculatePrice()`, `getRole()`, `toString()` overridden per subclass |
| **Encapsulation** | All fields `private`, accessed via getters/setters |
| **Double Strategy Pattern** | `Booking` uses `PaymentStrategy`; `Membership` uses both `MembershipPricingStrategy` and `PaymentStrategy` independently |
| **Enums with logic** | `MembershipType` carries `priceMultiplier` used directly by pricing strategies |
| **Composition** | `Trainer` owns `List<FitnessClass>`; `Member` owns `List<Booking>` |
| **Association** | `Booking` links `Member` to `FitnessClass`; `Membership` references `Member` |
| **Exception Handling** | 5 custom exceptions covering login, payment, booking, capacity, and membership |
| **java.time API** | `LocalDate` on `Booking` and `Membership` for date tracking and expiry checks |

---

## 🔄 Double Strategy Pattern

Two completely independent strategy slots exist in the system:

### Booking → PaymentStrategy
When a member books a class, they choose how to pay the **session fee**:
```
Booking ──► PaymentStrategy  (CashPayment | CardPayment)
```

### Membership → MembershipPricingStrategy + PaymentStrategy
When a membership is created, two separate strategies are set:
```
Membership ──► MembershipPricingStrategy  (MonthlyPricing | AnnualPricing)
Membership ──► PaymentStrategy            (CashPayment    | CardPayment)
```
Changing the pricing plan (monthly vs annual) has no effect on how payment is processed, and vice versa.

---

## 💰 Pricing Logic

### MembershipType multipliers
| Tier    | Multiplier | Effect on base rate (50.00 EUR) |
|---------|------------|----------------------------------|
| Basic   | 1.00       | 50.00 EUR/month                 |
| Premium | 0.90       | 45.00 EUR/month                 |
| VIP     | 0.80       | 40.00 EUR/month                 |

### AnnualPricing (10% annual discount stacked on top)
| Tier    | Calculation                          | Annual Total |
|---------|--------------------------------------|--------------|
| Basic   | 50 x 12 x 1.00 x 0.90               | 540.00 EUR   |
| Premium | 50 x 12 x 0.90 x 0.90               | 486.00 EUR   |
| VIP     | 50 x 12 x 0.80 x 0.90               | 432.00 EUR   |

---

## 📋 Booking Lifecycle

```
CONFIRMED ──► (complete) ──► COMPLETED
     │
     └──────► (cancel)  ──► CANCELLED
```

- Booking is created in CONFIRMED status and payment is charged immediately
- Admin calls complete() after the session takes place — this enables revenue tracking
- Member or admin can cancel a CONFIRMED booking — the spot is freed in FitnessClass

---

## 🔍 Exception Handling

| Exception | Triggered When |
|---|---|
| `InvalidLoginException` | Wrong username or password |
| `InvalidPaymentException` | Payment amount is zero or negative |
| `ClassFullException` | Class has reached its capacity limit |
| `InactiveMembershipException` | Member tries to book without an active membership |
| `BookingNotFoundException` | Booking lookup by ID fails |

---

## 📌 Notes

- The system runs entirely in-memory — no database or file I/O.
- `Trainer.getRevenue()` only counts COMPLETED bookings — revenue is earned when sessions are marked done by admin.
- `Admin` receives live references to members, classes, and bookings — reports always reflect current state.
- Payment is processed immediately inside `Booking` and `Membership` constructors — if payment fails, the object is never created and no state changes.
- `%n` in `String.format()` is avoided throughout — `\n` is used instead for Windows JVM compatibility.


Created by Georgios Foteinopoulos. Athens 2026.