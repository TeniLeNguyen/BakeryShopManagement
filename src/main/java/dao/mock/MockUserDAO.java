package dao.mock;

import dao.IUserDAO;
import dto.Cashier;
import dto.Customer;
import dto.User;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MockUserDAO implements IUserDAO {
    private static final List<User> users = new ArrayList<>();

    static {
        users.add(new Customer(1, "customer1", "123", "Alice Johnson", "0901112222", 120));
        users.add(new Customer(2, "customer2", "123", "Bob Smith", "0903334444", 50));
        users.add(new Cashier(3, "cashier1", "123", "Charlie Brown", "0905556666", "Morning Shift"));
    }

    @Override
    public User checkLogin(String username, String password) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username) && u.checkPassword(password))
                .findFirst()
                .orElse(null);
    }

    @Override
    public User getUserById(int userId) {
        return users.stream()
                .filter(u -> u.getId() == userId)
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Customer> searchCustomers(String keyword) {
        String kw = keyword.toLowerCase();
        return users.stream()
                .filter(u -> u instanceof Customer)
                .map(u -> (Customer) u)
                .filter(c -> c.getFullName().toLowerCase().contains(kw) || c.getPhone().contains(kw))
                .collect(Collectors.toList());
    }

    @Override
    public boolean updateUserProfile(int userId, String fullName, String phone) {
        return true;
    }
}
