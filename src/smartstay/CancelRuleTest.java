package smartstay;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class CancelRuleTest {

    public static void main(String[] args) throws BookingException {
        HotelService hotel = new HotelService();
        hotel.addRoom("T1", RoomType.STANDARD, BedType.SINGLE);
        hotel.registerGuest("999", "Test Guest", "0771234567", "test@mail.com");

        
        LocalDate checkIn = LocalDate.now().plusDays(5);
        Reservation res = hotel.makeReservation("999", "T1", 2, checkIn, checkIn.plusDays(2));

        
        LocalDateTime checkInTime = checkIn.atTime(14, 0);

        System.out.println("Check-in time: " + checkInTime);

        check("48 hours before check-in", hotel.isCancellationAllowed(res, checkInTime.minusHours(48)), true);
        check("24 hours 1 minute before", hotel.isCancellationAllowed(res, checkInTime.minusHours(24).minusMinutes(1)), true);

       
        check("23 hours 59 minutes before", hotel.isCancellationAllowed(res, checkInTime.minusHours(23).minusMinutes(59)), false);
        check("2 hours before check-in", hotel.isCancellationAllowed(res, checkInTime.minusHours(2)), false);
    }

    
    static void check(String name, boolean actual, boolean expected) {
        if (actual == expected) {
            System.out.println("PASS - " + name + " (allowed = " + actual + ")");
        } else {
            System.out.println("FAIL - " + name + " (allowed = " + actual + ")");
        }
    }
}