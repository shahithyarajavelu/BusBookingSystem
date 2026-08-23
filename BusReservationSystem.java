package com.jbdc;

import java.sql.*;
import java.util.Scanner;

public class BusReservationSystem {

    private static final String URL =
            "jdbc:mysql://localhost:3306/bus_reservation";

    private static final String USER = "root";

    private static final String PASSWORD = "****";


    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con =
                    DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println(
                    "Database Connected Successfully!");


            while (true) {

                System.out.println(
                        "\n===== BUS RESERVATION SYSTEM =====");

                System.out.println("1. Add Bus");
                System.out.println("2. Search Buses");
                System.out.println("3. Add Passenger");
                System.out.println("4. Book Seat");
                System.out.println("5. View Bookings");
                System.out.println("6. Cancel Ticket");
                System.out.println("7. Exit");

                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();
                sc.nextLine();


                switch (choice) {

                    // ===============================
                    // ADD BUS
                    // ===============================

                    case 1:

                        System.out.print("Enter bus number: ");
                        String busNumber = sc.nextLine();

                        System.out.print("Enter source: ");
                        String source = sc.nextLine();

                        System.out.print("Enter destination: ");
                        String destination = sc.nextLine();

                        System.out.print("Enter total seats: ");
                        int totalSeats = sc.nextInt();

                        addBus(
                                con,
                                busNumber,
                                source,
                                destination,
                                totalSeats
                        );

                        break;


                    // ===============================
                    // SEARCH BUSES
                    // ===============================

                    case 2:

                        System.out.print("Enter source: ");
                        String searchSource = sc.nextLine();

                        System.out.print("Enter destination: ");
                        String searchDestination = sc.nextLine();

                        searchBuses(
                                con,
                                searchSource,
                                searchDestination
                        );

                        break;


                    // ===============================
                    // ADD PASSENGER
                    // ===============================

                    case 3:

                        System.out.print("Enter passenger name: ");
                        String passengerName = sc.nextLine();

                        System.out.print("Enter age: ");
                        int age = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter gender: ");
                        String gender = sc.nextLine();

                        System.out.print("Enter phone: ");
                        String phone = sc.nextLine();

                        addPassenger(
                                con,
                                passengerName,
                                age,
                                gender,
                                phone
                        );

                        break;


                    // ===============================
                    // BOOK SEAT
                    // ===============================

                    case 4:

                        System.out.print("Enter bus ID: ");
                        int busId = sc.nextInt();

                        System.out.print("Enter passenger ID: ");
                        int passengerId = sc.nextInt();

                        System.out.print("Enter seat number: ");
                        int seatNumber = sc.nextInt();

                        bookSeat(
                                con,
                                busId,
                                passengerId,
                                seatNumber
                        );

                        break;


                    // ===============================
                    // VIEW BOOKINGS
                    // ===============================

                    case 5:

                        viewBookings(con);

                        break;


                    // ===============================
                    // CANCEL TICKET
                    // ===============================

                    case 6:

                        System.out.print("Enter booking ID: ");
                        int bookingId = sc.nextInt();

                        cancelTicket(
                                con,
                                bookingId
                        );

                        break;


                    // ===============================
                    // EXIT
                    // ===============================

                    case 7:

                        System.out.println(
                                "Program exited.");

                        sc.close();
                        con.close();

                        return;


                    default:

                        System.out.println(
                                "Invalid choice.");
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    // ==========================================
    // 1. ADD BUS
    // ==========================================

    public static void addBus(
            Connection con,
            String busNumber,
            String source,
            String destination,
            int totalSeats) {

        String sql =
                "INSERT INTO buses " +
                "(bus_number, source, destination, total_seats) " +
                "VALUES (?, ?, ?, ?)";


        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, busNumber);
            ps.setString(2, source);
            ps.setString(3, destination);
            ps.setInt(4, totalSeats);

            ps.executeUpdate();

            System.out.println(
                    "Bus added successfully.");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    // ==========================================
    // 2. SEARCH BUSES
    // ==========================================

    public static void searchBuses(
            Connection con,
            String source,
            String destination) {

        String sql =
                "SELECT b.bus_id, " +
                "b.bus_number, " +
                "b.source, " +
                "b.destination, " +
                "b.total_seats, " +

                "(b.total_seats - " +
                "COALESCE(SUM(" +
                "CASE WHEN bk.status = 'Booked' " +
                "THEN 1 ELSE 0 END), 0)) " +
                "AS available_seats " +

                "FROM buses b " +

                "LEFT JOIN bookings bk " +
                "ON b.bus_id = bk.bus_id " +

                "AND bk.status = 'Booked' " +

                "WHERE b.source = ? " +
                "AND b.destination = ? " +

                "GROUP BY b.bus_id, " +
                "b.bus_number, " +
                "b.source, " +
                "b.destination, " +
                "b.total_seats";


        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, source);
            ps.setString(2, destination);


            try (ResultSet rs =
                         ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println(
                            "\n----------------------------");

                    System.out.println(
                            "Bus ID          : "
                                    + rs.getInt("bus_id"));

                    System.out.println(
                            "Bus Number      : "
                                    + rs.getString("bus_number"));

                    System.out.println(
                            "Source          : "
                                    + rs.getString("source"));

                    System.out.println(
                            "Destination     : "
                                    + rs.getString("destination"));

                    System.out.println(
                            "Total Seats     : "
                                    + rs.getInt("total_seats"));

                    System.out.println(
                            "Available Seats : "
                                    + rs.getInt("available_seats"));
                }

                if (!found) {

                    System.out.println(
                            "No buses found.");
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    // ==========================================
    // 3. ADD PASSENGER
    // ==========================================

    public static void addPassenger(
            Connection con,
            String name,
            int age,
            String gender,
            String phone) {

        String sql =
                "INSERT INTO passengers " +
                "(passenger_name, age, gender, phone) " +
                "VALUES (?, ?, ?, ?)";


        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);

            ps.executeUpdate();

            System.out.println(
                    "Passenger added successfully.");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    // ==========================================
    // 4. BOOK SEAT
    // TRANSACTION + SEAT VALIDATION
    // ==========================================

    public static void bookSeat(
            Connection con,
            int busId,
            int passengerId,
            int seatNumber) {

        String checkBus =
                "SELECT total_seats " +
                "FROM buses " +
                "WHERE bus_id = ?";

        String checkSeat =
                "SELECT booking_id " +
                "FROM bookings " +
                "WHERE bus_id = ? " +
                "AND seat_number = ? " +
                "AND status = 'Booked'";

        String insertBooking =
                "INSERT INTO bookings " +
                "(bus_id, passenger_id, seat_number, " +
                "booking_date, status) " +
                "VALUES (?, ?, ?, CURDATE(), 'Booked')";


        try {

            // Start transaction
            con.setAutoCommit(false);


            // ---------------------------------
            // Check bus
            // ---------------------------------

            int totalSeats;

            try (PreparedStatement ps =
                         con.prepareStatement(checkBus)) {

                ps.setInt(1, busId);

                try (ResultSet rs =
                             ps.executeQuery()) {

                    if (!rs.next()) {

                        System.out.println(
                                "Bus not found.");

                        con.rollback();
                        return;
                    }

                    totalSeats =
                            rs.getInt("total_seats");
                }
            }


            // ---------------------------------
            // Validate seat number
            // ---------------------------------

            if (seatNumber < 1 ||
                    seatNumber > totalSeats) {

                System.out.println(
                        "Invalid seat number.");

                con.rollback();
                return;
            }


            // ---------------------------------
            // Check whether seat is booked
            // ---------------------------------

            try (PreparedStatement ps =
                         con.prepareStatement(checkSeat)) {

                ps.setInt(1, busId);
                ps.setInt(2, seatNumber);

                try (ResultSet rs =
                             ps.executeQuery()) {

                    if (rs.next()) {

                        System.out.println(
                                "Seat already booked.");

                        con.rollback();
                        return;
                    }
                }
            }


            // ---------------------------------
            // Book seat
            // ---------------------------------

            try (PreparedStatement ps =
                         con.prepareStatement(
                                 insertBooking)) {

                ps.setInt(1, busId);
                ps.setInt(2, passengerId);
                ps.setInt(3, seatNumber);

                ps.executeUpdate();
            }


            // Everything successful
            con.commit();

            System.out.println(
                    "Seat booked successfully.");


        } catch (Exception e) {

            try {

                con.rollback();

            } catch (SQLException ex) {

                ex.printStackTrace();
            }

            System.out.println(
                    "Booking failed. Transaction rolled back.");

        } finally {

            try {

                con.setAutoCommit(true);

            } catch (SQLException e) {

                e.printStackTrace();
            }
        }
    }


    // ==========================================
    // 5. VIEW BOOKINGS
    // JOIN BUSES + PASSENGERS
    // ==========================================

    public static void viewBookings(
            Connection con) {

        String sql =
                "SELECT bk.booking_id, " +
                "b.bus_number, " +
                "b.source, " +
                "b.destination, " +
                "p.passenger_name, " +
                "p.phone, " +
                "bk.seat_number, " +
                "bk.booking_date, " +
                "bk.status " +

                "FROM bookings bk " +

                "JOIN buses b " +
                "ON bk.bus_id = b.bus_id " +

                "JOIN passengers p " +
                "ON bk.passenger_id = p.passenger_id";


        try (PreparedStatement ps =
                     con.prepareStatement(sql);

             ResultSet rs =
                     ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println(
                        "\n----------------------------");

                System.out.println(
                        "Booking ID   : "
                                + rs.getInt("booking_id"));

                System.out.println(
                        "Bus Number   : "
                                + rs.getString("bus_number"));

                System.out.println(
                        "Route        : "
                                + rs.getString("source")
                                + " -> "
                                + rs.getString("destination"));

                System.out.println(
                        "Passenger    : "
                                + rs.getString("passenger_name"));

                System.out.println(
                        "Phone        : "
                                + rs.getString("phone"));

                System.out.println(
                        "Seat Number  : "
                                + rs.getInt("seat_number"));

                System.out.println(
                        "Booking Date : "
                                + rs.getDate("booking_date"));

                System.out.println(
                        "Status       : "
                                + rs.getString("status"));
            }

            if (!found) {

                System.out.println(
                        "No bookings found.");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    // ==========================================
    // 6. CANCEL TICKET
    // ==========================================

    public static void cancelTicket(
            Connection con,
            int bookingId) {

        String sql =
                "UPDATE bookings " +
                "SET status = 'Cancelled' " +
                "WHERE booking_id = ? " +
                "AND status = 'Booked'";


        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "Ticket cancelled successfully.");

            } else {

                System.out.println(
                        "Booking not found or already cancelled.");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}