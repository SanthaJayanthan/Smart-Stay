package smartstay;

public class Invoice {
    
    private Reservation reservation;
    private double baseCharge;
    private double extraGuestCharge;
    private double discount;
    private double tax;
    private double advanceDeducted;
    private double finalPayable;

    
    public Invoice(Reservation reservation, double baseCharge, double extraGuestCharge,
                   double discount, double tax, double advanceDeducted, double finalPayable) {
        this.reservation = reservation;
        this.baseCharge = baseCharge;
        this.extraGuestCharge = extraGuestCharge;
        this.discount = discount;
        this.tax = tax;
        this.advanceDeducted = advanceDeducted;
        this.finalPayable = finalPayable;
    }

   
    public double getBaseCharge()       { return baseCharge; }
    public double getExtraGuestCharge() { return extraGuestCharge; }
    public double getDiscount()         { return discount; }
    public double getTax()              { return tax; }
    public double getAdvanceDeducted()  { return advanceDeducted; }
    public double getFinalPayable()     { return finalPayable; }

   
    public String toString() {
        Room r = reservation.getRoom();
        Guest g = reservation.getGuest();
        String line = "----------------------------------------------------";
        String text = "";
        text += line + "\n";
        text += "          SMARTSTAY HOTELS - INVOICE\n";
        text += line + "\n";
        text += "Booking ID   : " + reservation.getBookingId() + "\n";
        text += "Guest        : " + g.getFullName() + " (" + g.getNicOrPassport() + ")\n";
        text += "Contact      : " + g.getContactNumber() + " | " + g.getEmail() + "\n";
        text += "Room         : " + r.getRoomId() + " - " + r.getRoomType() + ", " + r.getBedType() + " bed\n";
        text += String.format("Daily rate   : LKR %,.2f\n", r.getDailyRate());
        text += "Check-in     : " + reservation.getCheckIn() + "\n";
        text += "Check-out    : " + reservation.getCheckOut() + "\n";
        text += "Nights       : " + reservation.getNights() + "\n";
        text += "Guests       : " + reservation.getNumberOfGuests() + "\n";
        text += line + "\n";
        text += String.format("Base room charge    : LKR %,12.2f\n", baseCharge);
        text += String.format("Extra guest charges : LKR %,12.2f\n", extraGuestCharge);
        double shownDiscount = 0;
        if (discount > 0) {
            shownDiscount = -discount;     
        }
        text += String.format("Discount            : LKR %,12.2f\n", shownDiscount);
        text += String.format("Tax added           : LKR %,12.2f\n", tax);
        text += String.format("Booking advance     : LKR %,12.2f\n", -advanceDeducted);
        text += line + "\n";
        text += String.format("FINAL PAYABLE       : LKR %,12.2f\n", finalPayable);
        text += line;
        return text;
    }
}