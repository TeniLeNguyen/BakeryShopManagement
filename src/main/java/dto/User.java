package dto;

public abstract class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String phone;

    public User() {
    }

    public User(int id, String username, String password, String fullName, String phone) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
    }

    // Abstract methods (Polymorphism & Abstraction)
    public abstract Role getRole();
    public abstract String getProfileSummary();

    // Concrete method shared by subclasses
    public boolean checkPassword(String inputPassword) {
        return this.password != null && this.password.equals(inputPassword);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    private String email;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
