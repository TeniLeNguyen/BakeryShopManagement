package dao;

import dto.Order;
import dto.OrderStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface IOrderDAO {
    int insertOrder(Order order);
    Order getOrderById(int orderId);
    List<Order> getOrdersByCustomerId(int customerId);
    List<Order> getOrdersByStatus(OrderStatus status);
    boolean updateOrderStatus(int orderId, OrderStatus status, int cashierId);
    List<Order> getPaidOrdersByDate(LocalDate date);
    Map<LocalDate, Double> getRevenueByDateRange(LocalDate from, LocalDate to);
}
