package smartstay;

/** A registered customer. */
public class Guest {
    
    private String nicOrPassport;   
    private String fullName;
    private String contactNumber;
    private String email;

    
    public Guest(String nicOrPassport, String fullName, String contactNumber, String email) {
        this.nicOrPassport = nicOrPassport;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.email = email;
    }

    public String getNicOrPassport() { return nicOrPassport; }
    public String getFullName()      { return fullName; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail()         { return email; }
}