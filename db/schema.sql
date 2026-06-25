CREATE DATABASE IF NOT EXISTS cpgfinals;
USE cpgfinals;

CREATE TABLE IF NOT EXISTS flights (
    flight_no VARCHAR(20) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    flight_type VARCHAR(30) NOT NULL,
    flight_date DATE NOT NULL,
    flight_time TIME NOT NULL,
    available_seats TEXT NOT NULL,
    PRIMARY KEY (flight_no, flight_date)
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id VARCHAR(30) NOT NULL,
    flight_no VARCHAR(20) NOT NULL,
    passenger_name VARCHAR(120),
    passenger_age INT,
    passenger_contact VARCHAR(60),
    passenger_email VARCHAR(120),
    booking_type VARCHAR(20),
    flight_type VARCHAR(30),
    destination VARCHAR(100),
    travel_date DATE,
    trip_type VARCHAR(20),
    return_date DATE NULL,
    return_destination VARCHAR(100) NULL,
    seat_no VARCHAR(20),
    travel_class VARCHAR(30),
    baggage_count INT DEFAULT 0,
    has_baggage TINYINT(1) DEFAULT 0,
    has_insurance TINYINT(1) DEFAULT 0,
    discount_type VARCHAR(30),
    discount_code VARCHAR(60),
    payment_method VARCHAR(40),
    booking_schedule VARCHAR(20),
    base_fare DECIMAL(10,2) DEFAULT 0.00,
    baggage_fee DECIMAL(10,2) DEFAULT 0.00,
    insurance_fee DECIMAL(10,2) DEFAULT 0.00,
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    total_amount DECIMAL(10,2) DEFAULT 0.00,
    status VARCHAR(20) DEFAULT 'CONFIRMED',
    PRIMARY KEY (booking_id),
    KEY idx_bookings_flight_date (flight_no, travel_date),
    KEY idx_bookings_status (status)
);
