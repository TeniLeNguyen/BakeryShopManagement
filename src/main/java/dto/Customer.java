package dto;

public class Customer extends User {
    private int loyaltyPoints;

    public Customer() {
        super();
    }

    public Customer(int id, String username, String password, String fullName, String phone, int loyaltyPoints) {
        super(id, username, password, fullName, phone);
        this.loyaltyPoints = loyaltyPoints;
    }

    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }

    @Override
    public String getProfileSummary() {
        return "Customer: " + getFullName() + " | Phone: " + getPhone() + " | Loyalty Points: " + loyaltyPoints;
    }

    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(int loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }
}
