package dao.mock;

import dao.IOrderDAO;
import dto.Order;
import dto.OrderDetail;
import dto.OrderStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class MockOrderDAO implements IOrderDAO {
    private static final List<Order> orders = new ArrayList<>();
    private static int autoIncrementId = 100;

    static {
        List<OrderDetail> d1 = new ArrayList<>();
        d1.add(new OrderDetail(99, 1, "Strawberry Shortcake", 1, 25.00));
        Order paidOrder = new Order(99, 1, 3, LocalDateTime.now().minusHours(2), 25.00, OrderStatus.PAID, d1);
        orders.add(paidOrder);

        List<OrderDetail> d2 = new ArrayList<>();
        d2.add(new OrderDetail(100, 2, "Classic Tiramisu", 2, 6.50));
        Order pendingOrder = new Order(100, 2, null, LocalDateTime.now().minusMinutes(15), 13.00, OrderStatus.PENDING, d2);
        orders.add(pendingOrder);
    }

    @Override
    public int insertOrder(Order order) {
        autoIncrementId++;
        order.setId(autoIncrementId);
        if (order.getDetails() != null) {
            for (OrderDetail detail : order.getDetails()) {
                detail.setOrderId(autoIncrementId);
            }
        }
        orders.add(order);
        return autoIncrementId;
    }

    @Override
    public Order getOrderById(int orderId) {
        return orders.stream()
                .filter(o -> o.getId() == orderId)
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Order> getOrdersByCustomerId(int customerId) {
        return orders.stream()
                .filter(o -> o.getCustomerId() == customerId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orders.stream()
                .filter(o -> o.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public boolean updateOrderStatus(int orderId, OrderStatus status, int cashierId) {
        Order o = getOrderById(orderId);
        if (o != null) {
            o.setStatus(status);
            o.setCashierId(cashierId);
            return true;
        }
        return false;
    }

    @Override
    public List<Order> getPaidOrdersByDate(LocalDate date) {
        return orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .filter(o -> o.getOrderDate() != null && o.getOrderDate().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }

    @Override
    public Map<LocalDate, Double> getRevenueByDateRange(LocalDate from, LocalDate to) {
        Map<LocalDate, Double> result = new TreeMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            result.put(d, 0.0);
        }
        for (Order o : orders) {
            if (o.getStatus() == OrderStatus.PAID && o.getOrderDate() != null) {
                LocalDate d = o.getOrderDate().toLocalDate();
                if (result.containsKey(d)) {
                    result.merge(d, o.getTotalAmount(), Double::sum);
                }
            }
        }
        return result;
    }
}
