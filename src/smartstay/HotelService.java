package smartstay;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;

public class HotelService {
   
    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Reservation> reservations = new ArrayList<>();
    private ArrayList<Guest> guests = new ArrayList<>();
    private HashMap<String, Reservation> reservationById = new HashMap<>();
    private int nextBookingNumber = 1;
    private BillingCalculator billing = new BillingCalculator();

    // ---------- rooms (admin) ----------

   
    public void addRoom(String id, RoomType type, BedType bed) throws BookingException {
        if (id.isEmpty()) {
            throw new BookingException("Room ID cannot be empty.");
        }
        if (findRoomOrNull(id) != null) {
            throw new BookingException("Room ID already exists: " + id);
        }
        rooms.add(new Room(id, type, bed, RoomStatus.AVAILABLE));
    }

   
    public void updateRoom(String id, RoomType type, BedType bed) throws BookingException {
        Room room = findRoom(id);
        room.setRoomType(type);
        room.setBedType(bed);
    }

    
    public void removeRoom(String id) throws BookingException {
        Room room = findRoom(id);
        for (Reservation r : reservations) {
            if (r.getRoom() == room && !r.isCancelled()) {
                throw new BookingException("Room " + id + " has active reservations.");
            }
        }
        rooms.remove(room);
    }

   
    public void setRoomStatus(String id, RoomStatus status) throws BookingException {
        findRoom(id).setStatus(status);
    }

   
    public ArrayList<Room> getAllRooms() {
        return rooms;
    }

   
    private Room findRoomOrNull(String id) {
        for (Room r : rooms) {
            if (r.getRoomId().equals(id)) {
                return r;
            }
        }
        return null;
    }

   
    public Room findRoom(String id) throws BookingException {
        Room room = findRoomOrNull(id);
        if (room == null) {
            throw new BookingException("Room not found: " + id);
        }
        return room;
    }

    // ---------- guests ----------

    public Guest registerGuest(String nic, String name, String phone, String email)
            throws BookingException {
       
        if (nic.isEmpty() || name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            throw new BookingException("All guest details are required.");
        }
       
        if (phone.length() < 9 || phone.length() > 12 || !isDigitsOnly(phone)) {
            throw new BookingException("Contact number must be 9-12 digits.");
        }
       
        if (!email.contains("@") || !email.contains(".")) {
            throw new BookingException("Invalid email address.");
        }
        
        if (findGuestOrNull(nic) != null) {
            throw new BookingException("This NIC/Passport is already registered.");
        }
        Guest guest = new Guest(nic, name, phone, email);
        guests.add(guest);
        return guest;
    }

   
    public Guest findGuest(String nic) throws BookingException {
        Guest guest = findGuestOrNull(nic);
        if (guest == null) {
            throw new BookingException("Guest not registered: " + nic);
        }
        return guest;
    }

    
    private Guest findGuestOrNull(String nic) {
        for (Guest g : guests) {
            if (g.getNicOrPassport().equals(nic)) {
                return g;
            }
        }
        return null;
    }

    
    private boolean isDigitsOnly(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // ---------- reservations ----------

   
    private boolean isRoomFree(Room room, LocalDate checkIn, LocalDate checkOut) {
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            return false;
        }
        for (Reservation r : reservations) {
            if (r.getRoom() == room && !r.isCancelled() && r.overlaps(checkIn, checkOut)) {
                return false;
            }
        }
        return true;
    }

   
    public ArrayList<Room> searchAvailableRooms(RoomType type, LocalDate checkIn,
            LocalDate checkOut) throws BookingException {
        checkDates(checkIn, checkOut);
        ArrayList<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if (room.getRoomType() == type && isRoomFree(room, checkIn, checkOut)) {
                result.add(room);
            }
        }
        return result;
    }

    public Reservation makeReservation(String nic, String roomId, int numberOfGuests,
            LocalDate checkIn, LocalDate checkOut) throws BookingException {
        Guest guest = findGuest(nic);
        Room room = findRoom(roomId);

        if (numberOfGuests < 1) {
            throw new BookingException("At least 1 guest is required.");
        }
        checkDates(checkIn, checkOut);

        
        if (checkIn.isBefore(LocalDate.now().plusDays(2))) {
            throw new BookingException("Bookings must be made at least 2 days in advance.");
        }
       
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            throw new BookingException("Room " + roomId + " is not available ("
                    + room.getStatus() + ").");
        }
       
        if (!isRoomFree(room, checkIn, checkOut)) {
            throw new BookingException("Room " + roomId + " is already booked for those dates.");
        }

       
        String bookingId = String.format("BK-%04d", nextBookingNumber);
        nextBookingNumber++;

        Reservation res = new Reservation(bookingId, guest, room, checkIn, checkOut,
                numberOfGuests);
        reservations.add(res);
        reservationById.put(bookingId, res);
        return res;
    }

   
    private void checkDates(LocalDate checkIn, LocalDate checkOut) throws BookingException {
        if (!checkOut.isAfter(checkIn)) {
            throw new BookingException("Check-out must be after check-in.");
        }
        
    }
    
    public ArrayList<Reservation> searchByGuestName(String name) {
        ArrayList<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getGuest().getFullName().toLowerCase().contains(name.toLowerCase())) {
                result.add(r);
            }
        }
        return result;
    }

   
    public Reservation findByBookingId(String id) throws BookingException {
        Reservation res = reservationById.get(id.toUpperCase());
        if (res == null) {
            throw new BookingException("Booking not found: " + id);
        }
        return res;
    }

   
    public ArrayList<Reservation> viewByCheckIn(LocalDate date) {
        ArrayList<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getCheckIn().equals(date)) {
                result.add(r);
            }
        }
        return result;
    }

    public boolean isCancellationAllowed(Reservation res, LocalDateTime now) {
        LocalDateTime checkInTime = res.getCheckIn().atTime(14, 0);
        LocalDateTime lastChance = checkInTime.minusHours(24);
        return !now.isAfter(lastChance);
    }

    public void cancelReservation(String bookingId) throws BookingException {
        Reservation res = findByBookingId(bookingId);
        if (res.isCancelled()) {
            throw new BookingException("Reservation is already cancelled.");
        }
        if (!isCancellationAllowed(res, LocalDateTime.now())) {
            throw new BookingException("Cannot cancel within 24 hours of check-in.");
        }
        res.cancel();
    }

    public Invoice generateInvoice(String bookingId) throws BookingException {
        Reservation res = findByBookingId(bookingId);
        if (res.isCancelled()) {
            throw new BookingException("Cannot invoice a cancelled reservation.");
        }
        return billing.calculate(res);
    }
}