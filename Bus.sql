CREATE DATABASE bus_reservation;
USE bus_reservation;

CREATE TABLE buses (
    bus_id INT PRIMARY KEY AUTO_INCREMENT,
    bus_number VARCHAR(20) NOT NULL UNIQUE,
    source VARCHAR(50) NOT NULL,
    destination VARCHAR(50) NOT NULL,
    total_seats INT NOT NULL,
    
    CHECK (total_seats > 0)
); desc buses;

CREATE TABLE passengers (
    passenger_id INT PRIMARY KEY AUTO_INCREMENT,
    passenger_name VARCHAR(50) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(10) NOT NULL,
    phone VARCHAR(15) NOT NULL,

    CHECK (age > 0 AND age <= 120),
    CHECK (gender IN ('Male', 'Female', 'Other')),
    CHECK (CHAR_LENGTH(phone) BETWEEN 10 AND 15)
); desc passengers;

CREATE TABLE bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    bus_id INT NOT NULL,
    passenger_id INT NOT NULL,
    seat_number INT NOT NULL,
    booking_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,

    FOREIGN KEY (bus_id)
        REFERENCES buses(bus_id),

    FOREIGN KEY (passenger_id)
        REFERENCES passengers(passenger_id),

    CHECK (seat_number > 0),
    CHECK (status IN ('Booked', 'Cancelled'))
); desc bookings;