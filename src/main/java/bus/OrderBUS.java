package bus;

import dao.ICakeDAO;
import dao.IOrderDAO;
import dto.Cake;
import dto.Order;
import dto.OrderDetail;
import dto.OrderStatus;
import exception.BakeryException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderBUS {
    private final IOrderDAO orderDAO;
    private final ICakeDAO cakeDAO;

    public OrderBUS(IOrderDAO orderDAO, ICakeDAO cakeDAO) {
        this.orderDAO = orderDAO;
        this.cakeDAO = cakeDAO;
    }

    // Add item to cart (auto-merges quantity if item already exists in cart)
    public void addItemToCart(List<OrderDetail> cart, int cakeId, int quantity) throws BakeryException {
        if (cart == null) {
            throw new BakeryException("Cart is not initialized!");
        }
        if (quantity <= 0) {
            throw new BakeryException("Quantity must be greater than 0!");
        }

        Cake cake = cakeDAO.getCakeById(cakeId);
        if (cake == null) {
            throw new BakeryException("Cake ID " + cakeId + " does not exist!");
        }

        // Check if the cake is already in the cart
        for (OrderDetail item : cart) {
            if (item.getCakeId() == cakeId) {
                int updatedQty = item.getQuantity() + quantity;
                if (cake.getStock() < updatedQty) {
                    throw new BakeryException("Cannot add more. Only " + cake.getStock() + " unit(s) of '" + cake.getName() + "' available!");
                }
                item.setQuantity(updatedQty);
                item.setUnitPrice(cake.getPrice());
                return;
            }
        }

        // If not in cart, validate stock and add new item
        if (cake.getStock() < quantity) {
            throw new BakeryException("Only " + cake.getStock() + " unit(s) of '" + cake.getName() + "' left in stock!");
        }

        OrderDetail newItem = new OrderDetail(0, cake.getId(), cake.getName(), quantity, cake.getPrice());
        cart.add(newItem);
    }

    // Remove an item completely from the cart
    public boolean removeItemFromCart(List<OrderDetail> cart, int cakeId) throws BakeryException {
        if (cart == null || cart.isEmpty()) {
            throw new BakeryException("Your cart is already empty!");
        }
        boolean removed = cart.removeIf(item -> item.getCakeId() == cakeId);
        if (!removed) {
            throw new BakeryException("Item not found in your cart!");
        }
        return true;
    }

    // Update quantity of an item in the cart (removes item if newQuantity <= 0)
    public void updateItemQuantity(List<OrderDetail> cart, int cakeId, int newQuantity) throws BakeryException {
        if (cart == null) {
            throw new BakeryException("Cart is not initialized!");
        }
        if (newQuantity <= 0) {
            removeItemFromCart(cart, cakeId);
            return;
        }

        Cake cake = cakeDAO.getCakeById(cakeId);
        if (cake == null) {
            throw new BakeryException("Cake ID " + cakeId + " does not exist!");
        }
        if (cake.getStock() < newQuantity) {
            throw new BakeryException("Only " + cake.getStock() + " unit(s) of '" + cake.getName() + "' left in stock!");
        }

        for (OrderDetail item : cart) {
            if (item.getCakeId() == cakeId) {
                item.setQuantity(newQuantity);
                item.setUnitPrice(cake.getPrice());
                return;
            }
        }
        throw new BakeryException("Item not found in your cart!");
    }

    // Calculate current cart total before placing order
    public double calculateCartTotal(List<OrderDetail> cart) {
        if (cart == null || cart.isEmpty()) return 0.0;
        double total = 0.0;
        for (OrderDetail item : cart) {
            total += item.getUnitPrice() * item.getQuantity();
        }
        return total;
    }

    // =========================================================================
    // 2. PLACE ORDER & CANCEL ORDER
    // =========================================================================

    // Use case (Customer): Place order from cart items
    public int placeOrder(List<OrderDetail> cartItems) throws BakeryException {
        if (!AuthBUS.isCustomer()) {
            throw new BakeryException("Please log in with a Customer account!");
        }
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BakeryException("Your cart is empty!");
        }

        double totalAmount = 0;
        for (OrderDetail item : cartItems) {
            Cake cake = cakeDAO.getCakeById(item.getCakeId());
            if (cake == null) {
                throw new BakeryException("Cake ID " + item.getCakeId() + " does not exist!");
            }
            if (item.getQuantity() <= 0) {
                throw new BakeryException("Quantity for '" + cake.getName() + "' must be greater than 0!");
            }
            if (cake.getStock() < item.getQuantity()) {
                throw new BakeryException("Only " + cake.getStock() + " unit(s) of '" + cake.getName() + "' left in stock!");
            }
            item.setUnitPrice(cake.getPrice());
            item.setCakeName(cake.getName());
            totalAmount += item.getUnitPrice() * item.getQuantity();
        }

        Order newOrder = new Order();
        newOrder.setCustomerId(AuthBUS.currentUser.getId());
        newOrder.setCashierId(null);
        newOrder.setOrderDate(LocalDateTime.now());
        newOrder.setTotalAmount(totalAmount);
        newOrder.setStatus(OrderStatus.PENDING);
        newOrder.setDetails(new ArrayList<>(cartItems)); // Clone list to avoid reference issues

        int createdId = orderDAO.insertOrder(newOrder);
        if (createdId <= 0) {
            throw new BakeryException("System Error: Could not create order!");
        }
        cartItems.clear(); // Clear cart after successful order
        return createdId;
    }

    // Cancel an existing order (Customer can cancel PENDING orders; Cashier can cancel PENDING/CONFIRMED orders)
    public boolean cancelOrder(int orderId) throws BakeryException {
        if (!AuthBUS.isLoggedIn()) {
            throw new BakeryException("Please log in first!");
        }

        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new BakeryException("Order #" + orderId + " not found!");
        }
        if (order.getStatus() == OrderStatus.PAID) {
            throw new BakeryException("Cannot cancel an order that has already been paid!");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BakeryException("This order is already cancelled!");
        }

        if (AuthBUS.isCustomer()) {
            // Customer can only cancel their own PENDING orders
            if (order.getCustomerId() != AuthBUS.currentUser.getId()) {
                throw new BakeryException("You do not have permission to cancel this order!");
            }
            if (order.getStatus() != OrderStatus.PENDING) {
                throw new BakeryException("You can only cancel orders that are still PENDING!");
            }
            return orderDAO.updateOrderStatus(orderId, OrderStatus.CANCELLED, 0);
        }

        if (AuthBUS.isCashier()) {
            // If order was already CONFIRMED, restore deducted stock back to inventory
            if (order.getStatus() == OrderStatus.CONFIRMED && order.getDetails() != null) {
                for (OrderDetail item : order.getDetails()) {
                    Cake cake = cakeDAO.getCakeById(item.getCakeId());
                    if (cake != null) {
                        cakeDAO.updateStock(cake.getId(), cake.getStock() + item.getQuantity());
                    }
                }
            }
            return orderDAO.updateOrderStatus(orderId, OrderStatus.CANCELLED, AuthBUS.currentUser.getId());
        }

        throw new BakeryException("Unauthorized action!");
    }

    // Use case (Customer): View order history
    public List<Order> getMyOrderHistory() {
        if (!AuthBUS.isCustomer()) return new ArrayList<>();
        return orderDAO.getOrdersByCustomerId(AuthBUS.currentUser.getId());
    }

    public List<Order> getPendingOrders() {
        if (!AuthBUS.isCashier()) return new ArrayList<>();
        return orderDAO.getOrdersByStatus(OrderStatus.PENDING);
    }

    // Overloading Method 1: Confirm order by Order ID
    public boolean confirmOrder(int orderId) throws BakeryException {
        Order order = orderDAO.getOrderById(orderId);
        return confirmOrder(order);
    }

    // Overloading Method 2: Confirm order by Order object
    public boolean confirmOrder(Order order) throws BakeryException {
        if (!AuthBUS.isCashier()) {
            throw new BakeryException("Only a Cashier can confirm orders!");
        }
        if (order == null || order.getStatus() != OrderStatus.PENDING) {
            throw new BakeryException("Invalid order or order has already been processed!");
        }

        for (OrderDetail item : order.getDetails()) {
            Cake cake = cakeDAO.getCakeById(item.getCakeId());
            if (cake == null || cake.getStock() < item.getQuantity()) {
                throw new BakeryException("Insufficient stock for item '" + item.getCakeName() + "'!");
            }
        }

        for (OrderDetail item : order.getDetails()) {
            Cake cake = cakeDAO.getCakeById(item.getCakeId());
            cakeDAO.updateStock(cake.getId(), cake.getStock() - item.getQuantity());
        }

        return orderDAO.updateOrderStatus(order.getId(), OrderStatus.CONFIRMED, AuthBUS.currentUser.getId());
    }

    // Use case (Cashier): Calculate change
    public double calculateChange(double totalAmount, double customerPaid) {
        return customerPaid - totalAmount;
    }

    // Overloading Method 1: Process transaction by Order ID
    public boolean processTransaction(int orderId, double customerPaid) throws BakeryException {
        Order order = orderDAO.getOrderById(orderId);
        return processTransaction(order, customerPaid);
    }

    // Overloading Method 2: Process transaction by Order object
    public boolean processTransaction(Order order, double customerPaid) throws BakeryException {
        if (!AuthBUS.isCashier()) {
            throw new BakeryException("Unauthorized access!");
        }
        if (order == null) {
            throw new BakeryException("Order not found!");
        }
        if (order.getStatus() == OrderStatus.PAID) {
            throw new BakeryException("This order has already been paid!");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BakeryException("Cannot pay for a cancelled order!");
        }
        if (customerPaid < order.getTotalAmount()) {
            throw new BakeryException("Insufficient payment amount!");
        }

        if (order.getStatus() == OrderStatus.PENDING) {
            confirmOrder(order);
        }

        return orderDAO.updateOrderStatus(order.getId(), OrderStatus.PAID, AuthBUS.currentUser.getId());
    }
}
