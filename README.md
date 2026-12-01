# FleetMS Pro – Vehicle Fleet & Rental Management Backend

FleetMS Pro is a backend REST API application built using **Java 17, Spring Boot and MySQL**. It is designed to manage vehicles, vendors and customer rental bookings through a secure, role-based system.

Vendors can register their business profiles and add vehicles to the platform. Customers can browse available vehicles and create rental bookings. The application manages booking requests, prevents overlapping reservations and automatically updates booking and vehicle statuses based on rental schedules.

## Features

### 1. User Authentication and Security
- User registration and login.
- Password encryption using BCrypt.
- JWT-based authentication.
- Role-based authorization.
- Three user roles:
    - `CUSTOMER`
    - `VENDOR_ADMIN`
    - `SYSTEM_ADMIN`
- Password change and password reset functionality.

### 2. Vendor Management
- Create and manage vendor business profiles.
- Store business name, address and contact information.
- Associate vendor accounts with their registered vehicles.

### 3. Vehicle Management
- Register and manage vehicles.
- Support for different vehicle categories:
    - Two-wheelers
    - Four-wheelers
    - Goods vehicles
- Store vehicle details such as brand, model and registration number.
- Configure hourly, daily and monthly rental rates.
- Optional driver information.
- Manage vehicle statuses:
    - `AVAILABLE`
    - `RENTED`
    - `MAINTENANCE`
- Browse vehicles and filter by category or status.

### 4. Booking Management
- Customers can create vehicle rental bookings.
- Calculate booking costs using hourly and daily rates.
- Validate booking dates and rental duration.
- Prevent overlapping bookings for the same vehicle.
- Support future reservations even when a vehicle is currently rented, provided the requested dates do not overlap.
- Vendors can confirm or reject booking requests.
- Customers, vendors and administrators can cancel eligible bookings.
- Role-based booking access.

### 5. Booking History and Filtering
- View booking history.
- Filter bookings by status.
- Filter bookings by date range.
- Combine multiple filters.
- Customers can view their own bookings.
- Vendors can view bookings for their vehicles.
- Administrators can view all bookings.

### 6. Automatic Booking and Vehicle Status Management
- Scheduled task checks confirmed bookings.
- Automatically marks bookings as completed after their rental end time.
- Automatically updates vehicles to rented during active confirmed bookings.
- Restores vehicle availability after completed rentals when no other active booking exists.

## Technology Stack

- **Programming Language:** Java 17
- **Backend Framework:** Spring Boot
- **Web Framework:** Spring Web
- **Security:** Spring Security
- **Authentication:** JWT
- **Password Encryption:** BCrypt
- **Database:** MySQL
- **ORM:** Spring Data JPA and Hibernate
- **Build Tool:** Maven
- **API Testing:** Postman
- **IDE:** IntelliJ IDEA

## Project Structure

```text
com.akashjadhav.fleetms
│
├── config
│   └── Application and security configuration
│
├── controller
│   └── REST API controllers
│
├── dto
│   └── Request and response objects
│
├── exception
│   └── Custom exception handling
│
├── model
│   └── JPA entities and enums
│
├── repository
│   └── Database access layer
│
└── service
    └── Business logic
```

## Database

FleetMS Pro uses MySQL for persistent data storage.

The application manages data related to:
- Users
- Vendor profiles
- Vehicles
- Bookings

## Running the Project Locally

### Prerequisites

- Java JDK 17
- MySQL Server
- Maven
- IntelliJ IDEA or another Java IDE
- Postman

### Steps

**1. Clone the repository**

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

**2. Open the project**

Open the cloned project in IntelliJ IDEA.

**3. Create the database**

```sql
CREATE DATABASE fleet_db;
```

**4. Configure database credentials**

Configure your MySQL connection and JWT secret through environment variables or your local application configuration.

Do not commit database passwords or JWT secrets to GitHub.

**5. Run the application**

Using Maven:

```bash
mvn spring-boot:run
```

Or run the main Spring Boot application class from IntelliJ IDEA.

**6. Test the APIs**

Use Postman to test authentication, vendor management, vehicle management and booking functionality.

## Current Project Scope

The current implementation focuses on authentication, vendor and vehicle management, booking operations, booking history and automatic booking status updates.

Payment processing and advanced business analytics are not included in the current working scope.

## Future Improvements

- Payment gateway integration.
- Vendor dashboard and business analytics.
- Improved reporting.
- Additional booking and rental management features.

---

**Project:** FleetMS Pro  
**Category:** Java Backend Development  
**Language:** Java 17  
**Framework:** Spring Boot  
**Database:** MySQL
