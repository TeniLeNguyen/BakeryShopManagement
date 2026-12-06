package dao.postgres;

import dao.IOrderDAO;
import dto.Order;
import dto.OrderDetail;
import dto.OrderStatus;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class PostgresOrderDAO implements IOrderDAO {
    private static final String SELECT_ORDERS =
            "SELECT order_id, customer_id, cashier_id, order_date, total_amount, status FROM orders ";

    private static final String INSERT_ORDER =
            "INSERT INTO orders (customer_id, cashier_id, order_date, total_amount, status) "
          + "VALUES (?, ?, ?, ?, ?) RETURNING order_id";

    private static final String INSERT_ITEM =
            "INSERT INTO order_items (order_id, cake_id, quantity, unit_price) VALUES (?, ?, ?, ?)";

    private static final String SELECT_DETAILS =
            "SELECT oi.order_id, oi.cake_id, c.name, oi.quantity, oi.unit_price "
          + "FROM order_items oi JOIN cakes c ON c.cake_id = oi.cake_id "
          + "WHERE oi.order_id = ANY (?) ORDER BY oi.order_id, c.name";

    // cashier_id < 1 means "no cashier" (a customer cancels): the stored cashier is kept
    private static final String UPDATE_STATUS =
            "UPDATE orders SET status = ?, cashier_id = COALESCE(?, cashier_id), "
          + "confirmed_at = CASE WHEN ?::text = 'CONFIRMED' THEN NOW() ELSE confirmed_at END, "
          + "paid_at = CASE WHEN ?::text = 'PAID' THEN NOW() ELSE paid_at END "
          + "WHERE order_id = ?";


    private static final String ADD_LOYALTY_POINTS =
            "UPDATE users SET loyalty_points = loyalty_points + COALESCE(("
                    + "  SELECT SUM(oi.quantity * CASE "
                    + "    WHEN cat.name ILIKE '%Sponge%' OR cat.name ILIKE '%Cheesecake%' THEN 3 "
                    + "    WHEN cat.name ILIKE '%Croissant%' OR cat.name ILIKE '%Muffin%' OR cat.name ILIKE '%Tart%' THEN 2 "
                    + "    ELSE 1 "
                    + "  END) "
                    + "  FROM order_items oi "
                    + "  JOIN cakes c ON c.cake_id = oi.cake_id "
                    + "  JOIN categories cat ON cat.category_id = c.category_id "
                    + "  WHERE oi.order_id = ?"
                    + "), 0) "
                    + "WHERE user_id = (SELECT customer_id FROM orders WHERE order_id = ?)";


    private static final String REVENUE_BY_DAY =
            "SELECT paid_at::date AS day, SUM(total_amount) AS revenue FROM orders "
          + "WHERE status = 'PAID' AND paid_at >= ? AND paid_at < ? "
          + "GROUP BY paid_at::date ORDER BY day";

    /** Sets the parameters of a prepared statement. */
    private interface ParamSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    // ------------------------------------------------------------------ insert

    /** Inserts the order and all its details in one transaction. Returns the new id, or -1 on failure. */
    @Override
    public int insertOrder(Order order) {
        if (order == null || order.getDetails() == null || order.getDetails().isEmpty()) {
            return -1;
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = conn.prepareStatement(INSERT_ORDER)) {
                    ps.setInt(1, order.getCustomerId());
                    if (order.getCashierId() == null) {
                        ps.setNull(2, Types.INTEGER);
                    } else {
                        ps.setInt(2, order.getCashierId());
                    }
                    LocalDateTime when = order.getOrderDate() != null ? order.getOrderDate() : LocalDateTime.now();
                    ps.setTimestamp(3, Timestamp.valueOf(when));
                    ps.setDouble(4, order.getTotalAmount());
                    OrderStatus status = order.getStatus() != null ? order.getStatus() : OrderStatus.PENDING;
                    ps.setString(5, status.name());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        orderId = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(INSERT_ITEM)) {
                    for (OrderDetail d : order.getDetails()) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, d.getCakeId());
                        ps.setInt(3, d.getQuantity());
                        ps.setDouble(4, d.getUnitPrice());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
                order.setId(orderId);
                for (OrderDetail d : order.getDetails()) {
                    d.setOrderId(orderId);
                }
                return orderId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            DBConnection.logError("insertOrder", e);
            return -1;
        }
    }

    // ------------------------------------------------------------------- reads

    @Override
    public Order getOrderById(int orderId) {
        List<Order> orders = queryOrders("getOrderById", "WHERE order_id = ?", ps -> ps.setInt(1, orderId));
        return orders.isEmpty() ? null : orders.get(0);
    }

    /** Order history of a customer, newest first, each order with its details. */
    @Override
    public List<Order> getOrdersByCustomerId(int customerId) {
        return queryOrders("getOrdersByCustomerId",
                "WHERE customer_id = ? ORDER BY order_date DESC, order_id DESC",
                ps -> ps.setInt(1, customerId));
    }

    /** Orders with the given status, oldest first (the cashier serves them in order). */
    @Override
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return queryOrders("getOrdersByStatus",
                "WHERE status = ? ORDER BY order_date ASC, order_id ASC",
                ps -> ps.setString(1, status.name()));
    }

    /** Orders that were paid on the given day (by paid_at). */
    @Override
    public List<Order> getPaidOrdersByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        return queryOrders("getPaidOrdersByDate",
                "WHERE status = 'PAID' AND paid_at >= ? AND paid_at < ? ORDER BY paid_at",
                ps -> {
                    ps.setTimestamp(1, Timestamp.valueOf(start));
                    ps.setTimestamp(2, Timestamp.valueOf(start.plusDays(1)));
                });
    }

    /** Revenue of every day from..to (inclusive); days without sales have the value 0.0. */
    @Override
    public Map<LocalDate, Double> getRevenueByDateRange(LocalDate from, LocalDate to) {
        Map<LocalDate, Double> result = new TreeMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            result.put(d, 0.0);
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(REVENUE_BY_DAY)) {
            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getDate("day").toLocalDate(), rs.getDouble("revenue"));
                }
            }
        } catch (SQLException e) {
            DBConnection.logError("getRevenueByDateRange", e);
        }
        return result;
    }

    // ------------------------------------------------------------------ update

    /**
     * Changes the status. CONFIRMED stores confirmed_at and PAID stores paid_at.
     * cashierId < 1 (customer action) keeps the cashier that is already stored.
     */
    @Override
    public boolean updateOrderStatus(int orderId, OrderStatus status, int cashierId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, status.name());
            if (cashierId > 0) {
                ps.setInt(2, cashierId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, status.name());
            ps.setString(4, status.name());
            ps.setInt(5, orderId);

            boolean updated = ps.executeUpdate() == 1;
            if (updated && status == OrderStatus.PAID) {
                try (PreparedStatement ptsPs = conn.prepareStatement(ADD_LOYALTY_POINTS)) {
                    ptsPs.setInt(1, orderId);
                    ptsPs.setInt(2, orderId);
                    ptsPs.executeUpdate();
                }
            }
            return updated;
        } catch (SQLException e) {
            DBConnection.logError("updateOrderStatus", e);
            return false;
        }
    }

    // ----------------------------------------------------------------- helpers

    /** Runs SELECT_ORDERS + suffix, then loads the details of all found orders with one extra query. */
    private List<Order> queryOrders(String method, String suffix, ParamSetter setter) {
        Map<Integer, Order> orders = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(SELECT_ORDERS + suffix)) {
                setter.set(ps);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Order o = mapOrder(rs);
                        orders.put(o.getId(), o);
                    }
                }
            }
            loadDetails(conn, orders);
        } catch (SQLException e) {
            DBConnection.logError(method, e);
            return new ArrayList<>();
        }
        return new ArrayList<>(orders.values());
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        int cashier = rs.getInt("cashier_id");
        Integer cashierId = rs.wasNull() ? null : cashier;
        return new Order(
                rs.getInt("order_id"),
                rs.getInt("customer_id"),
                cashierId,
                rs.getTimestamp("order_date").toLocalDateTime(),
                rs.getDouble("total_amount"),
                OrderStatus.valueOf(rs.getString("status")),
                new ArrayList<>());
    }

    private void loadDetails(Connection conn, Map<Integer, Order> orders) throws SQLException {
        if (orders.isEmpty()) {
            return;
        }
        Array ids = conn.createArrayOf("integer", orders.keySet().toArray(new Integer[0]));
        try (PreparedStatement ps = conn.prepareStatement(SELECT_DETAILS)) {
            ps.setArray(1, ids);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderDetail d = new OrderDetail(
                            rs.getInt("order_id"),
                            rs.getInt("cake_id"),
                            rs.getString("name"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price"));
                    orders.get(d.getOrderId()).getDetails().add(d);
                }
            }
        } finally {
            ids.free();
        }
    }
}
