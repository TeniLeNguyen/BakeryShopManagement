package dto;

public class Cashier extends User {
    private String shift;

    public Cashier() {
        super();
    }

    public Cashier(int id, String username, String password, String fullName, String phone, String shift) {
        super(id, username, password, fullName, phone);
        this.shift = shift;
    }

    @Override
    public Role getRole() {
        return Role.CASHIER;
    }

    @Override
    public String getProfileSummary() {
        return "Cashier: " + getFullName() + " | Shift: " + shift;
    }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }
}
