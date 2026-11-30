package bus;

import dao.IOrderDAO;
import dao.IUserDAO;
import dto.Customer;
import dto.Order;
import dto.OrderStatus;
import dto.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ManagementBUS {
    private final IUserDAO userDAO;
    private final IOrderDAO orderDAO;

    public ManagementBUS(IUserDAO userDAO, IOrderDAO orderDAO) {
        this.userDAO = userDAO;
        this.orderDAO = orderDAO;
    }

    public Customer viewCustomerProfile(int customerId) {
        if (!AuthBUS.isCashier()) return null;
        User user = userDAO.getUserById(customerId);
        if (user instanceof Customer) {
            return (Customer) user;
        }
        return null;
    }

    public List<Customer> getAllCustomers() {
        return searchCustomers("");
    }

    public List<Customer> searchCustomers(String keyword) {
        if (!AuthBUS.isCashier()) return new ArrayList<>();
        return userDAO.searchCustomers(keyword == null ? "" : keyword.trim());
    }

    public double calculateDailyRevenue() {
        return calculateDailyRevenue(LocalDate.now());
    }

    public double calculateDailyRevenue(LocalDate date) {
        if (!AuthBUS.isCashier() || date == null) return 0.0;

        List<Order> paidOrders = orderDAO.getPaidOrdersByDate(date);
        if (paidOrders == null || paidOrders.isEmpty()) return 0.0;

        double totalRevenue = 0.0;
        for (Order order : paidOrders) {
            if (order.getStatus() == OrderStatus.PAID) {
                totalRevenue += order.getTotalAmount();
            }
        }
        return totalRevenue;
    }

    public List<Order> getDailyPaidOrders(LocalDate date) {
        if (!AuthBUS.isCashier() || date == null) return new ArrayList<>();
        return orderDAO.getPaidOrdersByDate(date);
    }

    public Map<LocalDate, Double> getRevenueByDateRange(LocalDate from, LocalDate to) {
        if (!AuthBUS.isCashier() || from == null || to == null || to.isBefore(from)) {
            return new TreeMap<>();
        }
        return orderDAO.getRevenueByDateRange(from, to);
    }
}