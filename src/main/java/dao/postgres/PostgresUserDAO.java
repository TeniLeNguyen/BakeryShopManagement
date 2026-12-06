package dao.postgres;

import dao.IUserDAO;
import dto.Cashier;
import dto.Customer;
import dto.Role;
import dto.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresUserDAO implements IUserDAO {
    private static final String COLUMNS =
            "user_id, username, role, full_name, phone, email, loyalty_points, shift";
    // the password is verified inside PostgreSQL (bcrypt), it never comes back to Java
    private static final String LOGIN_SQL =
            "SELECT " + COLUMNS + " FROM users "
          + "WHERE username = ? AND password_hash = crypt(?, password_hash)";

    private static final String BY_ID_SQL =
            "SELECT " + COLUMNS + " FROM users WHERE user_id = ?";

    private static final String SEARCH_CUSTOMERS_SQL =
            "SELECT " + COLUMNS + " FROM users WHERE role = 'CUSTOMER' "
          + "AND (full_name ILIKE ? OR phone LIKE ?) ORDER BY full_name";

    @Override
    public User checkLogin(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(LOGIN_SQL)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs) : null;
            }
        } catch (SQLException e) {
            DBConnection.logError("checkLogin", e);
            return null;
        }
    }

    @Override
    public User getUserById(int userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BY_ID_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs) : null;
            }
        } catch (SQLException e) {
            DBConnection.logError("getUserById", e);
            return null;
        }
    }

    /** Searches customers by part of the full name or part of the phone number. */
    @Override
    public List<Customer> searchCustomers(String keyword) {
        List<Customer> result = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_CUSTOMERS_SQL)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add((Customer) mapUser(rs));
                }
            }
        } catch (SQLException e) {
            DBConnection.logError("searchCustomers", e);
            return new ArrayList<>();
        }
        return result;
    }

    // ---------------------------------------------------------------- helpers

    /** Creates a Customer or a Cashier depending on the role column. The password field stays null. */
    private User mapUser(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        int id = rs.getInt("user_id");
        String username = rs.getString("username");
        String fullName = rs.getString("full_name");
        String phone = rs.getString("phone");
        String email = rs.getString("email");
        User user = (role == Role.CASHIER)
                ? new Cashier(id, username, null, fullName, phone, rs.getString("shift"))
                : new Customer(id, username, null, fullName, phone, rs.getInt("loyalty_points"));
        user.setEmail(email);
        return user;
    }

    private static final String UPDATE_PROFILE_SQL =
            "UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?";

    @Override
    public boolean updateUserProfile(int userId, String fullName, String phone) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PROFILE_SQL)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DBConnection.logError("updateUserProfile", e);
            return false;
        }
    }

    private static final String UPDATE_PROFILE_WITH_EMAIL_SQL =
            "UPDATE users SET full_name = ?, phone = ?, email = ? WHERE user_id = ?";

    public boolean updateUserProfile(int userId, String fullName, String phone, String email) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PROFILE_WITH_EMAIL_SQL)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, (email == null || email.isBlank()) ? null : email.trim());
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DBConnection.logError("updateUserProfile", e);
            return false;
        }
    }
}
