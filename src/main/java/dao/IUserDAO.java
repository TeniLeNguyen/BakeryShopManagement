package dao;

import dto.Customer;
import dto.User;
import java.util.List;

public interface IUserDAO {
    User checkLogin(String username, String password);
    User getUserById(int userId);
    List<Customer> searchCustomers(String keyword);
    boolean updateUserProfile(int userId, String fullName, String phone);
}