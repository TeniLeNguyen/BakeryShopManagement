package bus;

import dao.IUserDAO;
import dto.Role;
import dto.User;

public class AuthBUS {
    private final IUserDAO userDAO;
    public static User currentUser = null;

    public AuthBUS(IUserDAO userDAO) {
        this.userDAO = userDAO;
    }

    // Use case: Log in
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            return null;
        }
        User user = userDAO.checkLogin(username.trim(), password);
        if (user != null) {
            currentUser = user;
        }
        return user;
    }

    // Use case: Log out
    public void logout() {
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isCashier() {
        return currentUser != null && currentUser.getRole() == Role.CASHIER;
    }

    public static boolean isCustomer() {
        return currentUser != null && currentUser.getRole() == Role.CUSTOMER;
    }

    public boolean updateProfile(String fullName, String phone, String email) {
        if (currentUser == null || fullName == null || fullName.trim().isEmpty()) {
            return false;
        }
        boolean updated = (userDAO instanceof dao.postgres.PostgresUserDAO pgUserDAO)
                ? pgUserDAO.updateUserProfile(currentUser.getId(), fullName.trim(), phone, email)
                : userDAO.updateUserProfile(currentUser.getId(), fullName.trim(), phone);
        if (updated) {
            currentUser.setFullName(fullName.trim());
            currentUser.setPhone(phone);
            currentUser.setEmail(email);
        }
        return updated;
    }
}
