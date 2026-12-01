package smartstay;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    
    public static final double BOOKING_ADVANCE = 10000;

   
    private String bookingId;     
    private Guest guest;            
    private Room room;             
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int numberOfGuests;
    private double advancePaid;     
    private boolean cancelled;

    
    public Reservation(String bookingId, Guest guest, Room room,
                       LocalDate checkIn, LocalDate checkOut, int numberOfGuests) {
        this.bookingId = bookingId;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numberOfGuests = numberOfGuests;
        this.advancePaid = BOOKING_ADVANCE;
        this.cancelled = false;
    }

   
    public int getNights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

   
    public boolean overlaps(LocalDate from, LocalDate to) {
        return checkIn.isBefore(to) && from.isBefore(checkOut);
    }

    public void cancel() {
        cancelled = true;
        advancePaid = 0;
    }

    
    public String getBookingId()   { return bookingId; }
    public Guest getGuest()        { return guest; }
    public Room getRoom()          { return room; }
    public LocalDate getCheckIn()  { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public double getAdvancePaid() { return advancePaid; }
    public boolean isCancelled()   { return cancelled; }

   
    public String toString() {
        String state = cancelled ? "CANCELLED" : "CONFIRMED";
        return bookingId + " | " + guest.getFullName() + " | Room " + room.getRoomId()
                + " | " + checkIn + " to " + checkOut + " (" + getNights() + " nights, "
                + numberOfGuests + " guests) | " + state;
    }
}