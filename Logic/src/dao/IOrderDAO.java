package dao;

import dto.Order;
import dto.OrderStatus;
import java.time.LocalDate;
import java.util.List;

public interface IOrderDAO {
    int insertOrder(Order order);
    Order getOrderById(int orderId);
    List<Order> getOrdersByCustomerId(int customerId);
    List<Order> getOrdersByStatus(OrderStatus status);
    boolean updateOrderStatus(int orderId, OrderStatus status, int cashierId);
    List<Order> getPaidOrdersByDate(LocalDate date);
}
