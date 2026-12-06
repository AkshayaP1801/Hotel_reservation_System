
import java.io.*;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Scanner;

// ROOM CLASS
class Room {
    int roomNumber;
    String category;
    double price;
    boolean isAvailable;

    Room(int roomNumber, String category, double price) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.isAvailable = true;
    }

    void displayRoom() {
        System.out.println("Room: " + roomNumber);
        System.out.println("Category: " + category);
        System.out.println("Price: Rs." + price);
        System.out.println("Available: " + isAvailable);
    }
}

// CUSTOMER CLASS
class Customer {
    String name;
    String phone;

    Customer(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }
}

// BOOKING CLASS
class Booking {
    int bookingId;
    Customer customer;
    Room room;
    LocalDate checkIn;
    LocalDate checkOut;
    double amount;
    boolean paid;

    Booking(int bookingId, Customer customer, Room room,
            LocalDate checkIn, LocalDate checkOut,
            double amount, boolean paid) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.amount = amount;
        this.paid = paid;
    }

    void displayBooking() {
        System.out.println("\n-----------------------------");
        System.out.println("Booking ID: " + bookingId);
        System.out.println("Customer: " + customer.name);
        System.out.println("Phone: " + customer.phone);
        System.out.println("Room: " + room.roomNumber);
        System.out.println("Category: " + room.category);
        System.out.println("Check-in: " + checkIn);
        System.out.println("Check-out: " + checkOut);
        System.out.println("Amount: Rs." + amount);
        System.out.println("Payment: " + (paid ? "Paid" : "Pending"));
        System.out.println("-----------------------------");
    }
}

// HOTEL CLASS
class Hotel {
    ArrayList<Room> rooms = new ArrayList<>();
    ArrayList<Booking> bookings = new ArrayList<>();

    int nextBookingId = 1001;
    String fileName = "bookings.txt";

    Hotel() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));

        loadBookings();
    }

    void searchRooms(String category) {
        boolean found = false;

        System.out.println("\nAvailable Rooms:");

        for (Room room : rooms) {
            if (room.isAvailable &&
                (category.equalsIgnoreCase("All") ||
                 room.category.equalsIgnoreCase(category))) {

                room.displayRoom();
                found = true;
                System.out.println("----------------");
            }
        }

        if (!found) {
            System.out.println("No available rooms found.");
        }
    }

    void bookRoom(String name, String phone, int roomNumber,
                  LocalDate checkIn, LocalDate checkOut) {

        if (name.isEmpty() || phone.isEmpty()) {
            System.out.println("Name and phone cannot be empty.");
            return;
        }

        if (!checkOut.isAfter(checkIn)) {
            System.out.println("Invalid check-out date.");
            return;
        }

        Room selectedRoom = null;

        for (Room room : rooms) {
            if (room.roomNumber == roomNumber) {
                selectedRoom = room;
                break;
            }
        }

        if (selectedRoom == null || !selectedRoom.isAvailable) {
            System.out.println("Room unavailable or not found.");
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double amount = nights * selectedRoom.price;

        Customer customer = new Customer(name, phone);

        Booking booking = new Booking(
            nextBookingId++, customer, selectedRoom,
            checkIn, checkOut, amount, false
        );

        bookings.add(booking);
        selectedRoom.isAvailable = false;

        System.out.println("\nRoom booked successfully!");
        System.out.println("Booking ID: " + booking.bookingId);
        System.out.println("Total Amount: Rs." + amount);

        System.out.print("Proceed with payment? (yes/no): ");
        String answer = Main.readLine();

        if (answer.equalsIgnoreCase("yes")) {
            booking.paid = true;
            System.out.println("Payment successful! Status: Paid.");
        } else {
            System.out.println("Payment pending.");
        }

        saveBookings();
    }

    void cancelBooking(int bookingId) {
        Booking selected = null;

        for (Booking booking : bookings) {
            if (booking.bookingId == bookingId) {
                selected = booking;
                break;
            }
        }

        if (selected == null) {
            System.out.println("Booking not found.");
            return;
        }

        selected.room.isAvailable = true;
        bookings.remove(selected);

        saveBookings();

        System.out.println("Booking cancelled successfully!");
    }

    void viewBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No bookings available.");
            return;
        }

        for (Booking booking : bookings) {
            booking.displayBooking();
        }
    }

    void saveBookings() {
        try (PrintWriter writer =
             new PrintWriter(new FileWriter(fileName))) {

            for (Booking b : bookings) {
                writer.println(
                    b.bookingId + "|" +
                    b.customer.name.replace("|", "/") + "|" +
                    b.customer.phone.replace("|", "/") + "|" +
                    b.room.roomNumber + "|" +
                    b.checkIn + "|" +
                    b.checkOut + "|" +
                    b.amount + "|" +
                    b.paid
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving bookings.");
        }
    }

    void loadBookings() {
        File file = new File(fileName);

        if (!file.exists()) return;

        try (BufferedReader reader =
             new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");

                if (data.length != 8) continue;

                int id = Integer.parseInt(data[0]);
                String name = data[1];
                String phone = data[2];
                int roomNo = Integer.parseInt(data[3]);

                LocalDate in = LocalDate.parse(data[4]);
                LocalDate out = LocalDate.parse(data[5]);

                double amount = Double.parseDouble(data[6]);
                boolean paid = Boolean.parseBoolean(data[7]);

                Room room = null;

                for (Room r : rooms) {
                    if (r.roomNumber == roomNo) {
                        room = r;
                        break;
                    }
                }

                if (room != null) {
                    room.isAvailable = false;

                    Customer customer = new Customer(name, phone);

                    bookings.add(new Booking(
                        id, customer, room, in, out, amount, paid
                    ));

                    if (id >= nextBookingId) {
                        nextBookingId = id + 1;
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading bookings.");
        }
    }
}

// MAIN CLASS
public class Main {

    static Scanner sc = new Scanner(System.in);

    static String readLine() {
        return sc.nextLine().trim();
    }

    public static void main(String[] args) {

        Hotel hotel = new Hotel();
        boolean running = true;

        System.out.println("================================");
        System.out.println("    HOTEL RESERVATION SYSTEM");
        System.out.println("================================");

        while (running) {

            System.out.println("\n1. Search Available Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Cancel Booking");
            System.out.println("4. View Booking Details");
            System.out.println("5. Exit");

            System.out.print("\nEnter your choice: ");

            String choice = readLine();

            switch (choice) {

                case "1":
                    System.out.print(
                        "Enter category (Standard/Deluxe/Suite/All): "
                    );
                    hotel.searchRooms(readLine());
                    break;

                case "2":
                    try {
                        System.out.print("Customer Name: ");
                        String name = readLine();

                        System.out.print("Phone Number: ");
                        String phone = readLine();

                        System.out.print("Room Number: ");
                        int roomNo = Integer.parseInt(readLine());

                        System.out.print(
                            "Check-in Date (YYYY-MM-DD): "
                        );
                        LocalDate in = LocalDate.parse(readLine());

                        System.out.print(
                            "Check-out Date (YYYY-MM-DD): "
                        );
                        LocalDate out = LocalDate.parse(readLine());

                        hotel.bookRoom(name, phone, roomNo, in, out);

                    } catch (NumberFormatException e) {
                        System.out.println("Invalid room number.");
                    } catch (DateTimeException e) {
                        System.out.println("Invalid date format.");
                    }
                    break;

                case "3":
                    System.out.print("Enter Booking ID: ");

                    try {
                        int id = Integer.parseInt(readLine());
                        hotel.cancelBooking(id);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid Booking ID.");
                    }
                    break;

                case "4":
                    hotel.viewBookings();
                    break;

                case "5":
                    running = false;
                    System.out.println(
                        "Thank you for using Hotel Reservation System!"
                    );
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }

        sc.close();
    }
}
