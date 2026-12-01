package smartstay;

/** A hotel room. */
public class Room {
   
    private String roomId;        
    private RoomType roomType;   
    private BedType bedType;      
    private RoomStatus status;   

    
    public Room(String roomId, RoomType roomType, BedType bedType, RoomStatus status) {
        this.roomId = roomId;
        this.roomType = roomType;
        this.bedType = bedType;
        this.status = status;
    }

    public String getRoomId()     { return roomId; }
    public RoomType getRoomType() { return roomType; }
    public BedType getBedType()   { return bedType; }
    public RoomStatus getStatus() { return status; }

    public void setRoomType(RoomType roomType) { this.roomType = roomType; }
    public void setBedType(BedType bedType)    { this.bedType = bedType; }
    public void setStatus(RoomStatus status)   { this.status = status; }
    

    public double getDailyRate() {
        switch (roomType) {
            case STANDARD: return 6000;
            case DELUXE:   return 9000;
            case SUITE:    return 14000;
            default:       return 18000;   
        }
    }

   
    public double getExtraGuestCharge() {
        switch (roomType) {
            case STANDARD: return 1000;
            case DELUXE:   return 1500;
            case SUITE:    return 2000;
            default:       return 2500;
        }
    }

   
    public double getTaxRate() {
        switch (roomType) {
            case STANDARD: return 0.10;
            case DELUXE:   return 0.12;
            default:       return 0.15;    
        }
    }

   
    public int getCapacity() {
        switch (roomType) {
            case STANDARD: return 2;
            case DELUXE:   return 2;
            case SUITE:    return 3;
            default:       return 4;
        }
    }

    public boolean isBreakfastIncluded() {
        return roomType != RoomType.STANDARD;
    }
}