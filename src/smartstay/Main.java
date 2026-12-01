package smartstay;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static HotelService hotel = new HotelService();

    public static void main(String[] args) {
        addSampleRooms();
        System.out.println("===== SMARTSTAY HOTEL BOOKING SYSTEM =====");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Administrator");
            System.out.println("2. Guest");
            System.out.println("0. Exit");
            String choice = ask("Choose");

            if (choice.equals("1")) {
                adminMenu();
            } else if (choice.equals("2")) {
                guestMenu();
            } else if (choice.equals("0")) {
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }
        System.out.println("Goodbye!");
    }

    // ---------- admin menu ----------
    private static void adminMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Add room");
            System.out.println("2. Update room");
            System.out.println("3. Remove room");
            System.out.println("4. Change room availability");
            System.out.println("5. View all rooms");
            System.out.println("0. Back");
            String choice = ask("Choose");

            try {
                if (choice.equals("1")) {
                    hotel.addRoom(ask("Room ID"), chooseRoomType(), chooseBedType());
                    System.out.println("Room added.");
                } else if (choice.equals("2")) {
                    hotel.updateRoom(ask("Room ID"), chooseRoomType(), chooseBedType());
                    System.out.println("Room updated.");
                } else if (choice.equals("3")) {
                    hotel.removeRoom(ask("Room ID"));
                    System.out.println("Room removed.");
                } else if (choice.equals("4")) {
                    hotel.setRoomStatus(ask("Room ID"), chooseStatus());
                    System.out.println("Status updated.");
                } else if (choice.equals("5")) {
                    showRooms(hotel.getAllRooms());
                } else if (choice.equals("0")) {
                    back = true;
                } else {
                    System.out.println("Invalid option.");
                }
            } catch (BookingException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    // ---------- guest menu ----------
    private static void guestMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- GUEST MENU ---");
            System.out.println("1. Register");
            System.out.println("2. Search available rooms");
            System.out.println("3. Make a reservation");
            System.out.println("4. Search reservations (name or booking ID)");
            System.out.println("5. View reservations by check-in date");
            System.out.println("6. Cancel a reservation");
            System.out.println("7. View invoice");
            System.out.println("0. Back");
            String choice = ask("Choose");

            try {
                if (choice.equals("1")) {
                    registerGuest();
                } else if (choice.equals("2")) {
                    searchRooms();
                } else if (choice.equals("3")) {
                    makeReservation();
                } else if (choice.equals("4")) {
                    searchReservations();
                } else if (choice.equals("5")) {
                    showReservations(hotel.viewByCheckIn(askDate("Check-in date")));
                } else if (choice.equals("6")) {
                    hotel.cancelReservation(ask("Booking ID"));
                    System.out.println("Reservation cancelled. Your advance will be refunded.");
                } else if (choice.equals("7")) {
                    System.out.println(hotel.generateInvoice(ask("Booking ID")));
                } else if (choice.equals("0")) {
                    back = true;
                } else {
                    System.out.println("Invalid option.");
                }
            } catch (BookingException e) {
                System.out.println("ERROR: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("ERROR: please enter a valid number.");
            }
        }
    }

    private static void registerGuest() throws BookingException {
        String nic = ask("NIC/Passport");
        String name = ask("Full name");
        String phone = ask("Contact number");
        String email = ask("Email");
        hotel.registerGuest(nic, name, phone, email);
        System.out.println("Registered successfully.");
    }

    private static void searchRooms() throws BookingException {
        RoomType type = chooseRoomType();
        LocalDate checkIn = askDate("Check-in");
        LocalDate checkOut = askDate("Check-out");
        showRooms(hotel.searchAvailableRooms(type, checkIn, checkOut));
    }

    private static void makeReservation() throws BookingException {
        String nic = ask("Your NIC/Passport");
        hotel.findGuest(nic);   
        RoomType type = chooseRoomType();
        LocalDate checkIn = askDate("Check-in");
        LocalDate checkOut = askDate("Check-out");

        ArrayList<Room> freeRooms = hotel.searchAvailableRooms(type, checkIn, checkOut);
        if (freeRooms.isEmpty()) {
            System.out.println("No rooms available for those dates.");
            return;
        }
        showRooms(freeRooms);
        String roomId = ask("Room ID to book");
        int guestCount = Integer.parseInt(ask("Number of guests"));

        Reservation res = hotel.makeReservation(nic, roomId, guestCount, checkIn, checkOut);
        System.out.println("Booking confirmed! Booking ID: " + res.getBookingId());
        System.out.println("Refundable advance charged: LKR 10,000.00");
    }

    private static void searchReservations() throws BookingException {
        String how = ask("Search by 1=Guest name, 2=Booking ID");
        if (how.equals("1")) {
            showReservations(hotel.searchByGuestName(ask("Guest name")));
        } else if (how.equals("2")) {
            System.out.println(hotel.findByBookingId(ask("Booking ID")));
        } else {
            System.out.println("Invalid option.");
        }
    }

    // ---------- input helpers ----------

    
    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        return scanner.nextLine().trim();
    }

   
    private static LocalDate askDate(String prompt) throws BookingException {
        try {
            return LocalDate.parse(ask(prompt + " (yyyy-mm-dd)"));
        } catch (DateTimeParseException e) {
            throw new BookingException("Invalid date. Use the format yyyy-mm-dd.");
        }
    }

    private static RoomType chooseRoomType() throws BookingException {
        String c = ask("Room type (1=Standard 2=Deluxe 3=Suite 4=Family Suite)");
        if (c.equals("1")) return RoomType.STANDARD;
        if (c.equals("2")) return RoomType.DELUXE;
        if (c.equals("3")) return RoomType.SUITE;
        if (c.equals("4")) return RoomType.FAMILY_SUITE;
        throw new BookingException("Invalid room type.");
    }

    private static BedType chooseBedType() throws BookingException {
        String c = ask("Bed type (1=Single 2=Double 3=Queen 4=King)");
        if (c.equals("1")) return BedType.SINGLE;
        if (c.equals("2")) return BedType.DOUBLE;
        if (c.equals("3")) return BedType.QUEEN;
        if (c.equals("4")) return BedType.KING;
        throw new BookingException("Invalid bed type.");
    }

    private static RoomStatus chooseStatus() throws BookingException {
        String c = ask("Status (1=Available 2=Reserved 3=Under Maintenance)");
        if (c.equals("1")) return RoomStatus.AVAILABLE;
        if (c.equals("2")) return RoomStatus.RESERVED;
        if (c.equals("3")) return RoomStatus.UNDER_MAINTENANCE;
        throw new BookingException("Invalid status.");
    }

    private static void showRooms(ArrayList<Room> list) {
        if (list.isEmpty()) {
            System.out.println("No rooms to show.");
            return;
        }
        System.out.println("ID     Type          Bed     Daily Rate          Status");
        for (Room r : list) {
            System.out.printf("%-6s %-13s %-7s LKR %,9.2f  %s%n", r.getRoomId(),
                    r.getRoomType(), r.getBedType(), r.getDailyRate(), r.getStatus());
        }
    }

    private static void showReservations(ArrayList<Reservation> list) {
        if (list.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        for (Reservation r : list) {
            System.out.println(r);
        }
    }

  
  
    private static void addSampleRooms() {
        try {
            hotel.addRoom("S101", RoomType.STANDARD, BedType.DOUBLE);
            hotel.addRoom("S102", RoomType.STANDARD, BedType.SINGLE);
            hotel.addRoom("D201", RoomType.DELUXE, BedType.QUEEN);
            hotel.addRoom("D202", RoomType.DELUXE, BedType.KING);
            hotel.addRoom("U301", RoomType.SUITE, BedType.KING);
            hotel.addRoom("F401", RoomType.FAMILY_SUITE, BedType.QUEEN);
        } catch (BookingException e) {
            System.out.println("Could not add sample rooms: " + e.getMessage());
        }
    }
}