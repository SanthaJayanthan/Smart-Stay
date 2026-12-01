package smartstay;

public class BillingCalculator {

    public Invoice calculate(Reservation res) {
        Room room = res.getRoom();
        int nights = res.getNights();

        
        double base = room.getDailyRate() * nights;

        
        int extraGuests = res.getNumberOfGuests() - room.getCapacity();
        double extra = 0;
        if (extraGuests > 0) {
            extra = extraGuests * room.getExtraGuestCharge() * nights;
        }

       
        double discount = 0;
        if (nights >= 5) {
            discount = base * 0.12;
        }

      
        double taxableAmount = base + extra - discount;
        double tax = taxableAmount * room.getTaxRate();

       
        double advance = res.getAdvancePaid();
        double finalPayable = taxableAmount + tax - advance;

        return new Invoice(res, round(base), round(extra), round(discount),
                round(tax), round(advance), round(finalPayable));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}