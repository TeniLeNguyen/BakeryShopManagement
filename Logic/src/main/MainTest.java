package main;

import bus.*;
import dao.mock.*;
import dto.*;
import exception.BakeryException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MainTest {
    public static void main(String[] args) {
        MockUserDAO userDAO = new MockUserDAO();
        MockCakeDAO cakeDAO = new MockCakeDAO();
        MockOrderDAO orderDAO = new MockOrderDAO();

        AuthBUS authBUS = new AuthBUS(userDAO);
        CakeBUS cakeBUS = new CakeBUS(cakeDAO);
        OrderBUS orderBUS = new OrderBUS(orderDAO, cakeDAO);
        ManagementBUS managementBUS = new ManagementBUS(userDAO, orderDAO);

        try {
            System.out.println("================ TEST CUSTOMER FLOW ================");

            // 1. Customer Log in
            User customer = authBUS.login("customer1", "123");
            System.out.println("1. Customer Login: " + (customer != null ? "Success (" + customer.getProfileSummary() + ")" : "Failed"));

            // 2. Filter cake (Method Overloading)
            System.out.println("\n2. Filter cakes (Category: Pastry, Max Price: $7.00):");
            List<Cake> filteredCakes = cakeBUS.filterCakes(null, "Pastry", null, 7.00);
            for (Cake c : filteredCakes) {
                System.out.println("   - " + c.getName() + " | Price: $" + c.getPrice() + " | Stock: " + c.getStock());
            }

            // 3. View product details
            Cake detail = cakeBUS.getProductDetails(1);
            System.out.println("\n3. Product Details (ID 1): " + detail.getName() + " - " + detail.getDescription());

            // 4. Cart Management (Add, Update, Remove items) & Place Order
            System.out.println("\n4. Cart Management & Place Order:");
            List<OrderDetail> cart = new ArrayList<>();

            // Add items
            orderBUS.addItemToCart(cart, 1, 2); // Add 2 Strawberry Shortcakes ($25.00 each)
            orderBUS.addItemToCart(cart, 3, 1); // Add 1 Salted Egg Croissant ($4.50)
            orderBUS.addItemToCart(cart, 2, 1); // Add 1 Classic Tiramisu ($6.50)
            System.out.println("   - Added 3 types of cakes. Cart total: $" + orderBUS.calculateCartTotal(cart));

            // Update quantity & Remove item
            orderBUS.updateItemQuantity(cart, 1, 3); // Update Strawberry Shortcake to 3
            orderBUS.removeItemFromCart(cart, 2);    // Remove Classic Tiramisu
            System.out.println("   - Updated Shortcake qty to 3 & removed Tiramisu. New cart total: $" + orderBUS.calculateCartTotal(cart));

            // Place Order #1 (Will be confirmed & paid by Cashier later)
            int orderId1 = orderBUS.placeOrder(cart);
            System.out.println("   -> Placed Order #" + orderId1 + " successfully! Cart size after order: " + cart.size());

            // Place Order #2 & Test Customer Cancel Order
            orderBUS.addItemToCart(cart, 5, 2); // 2 Passion Fruit Mousse
            int orderId2 = orderBUS.placeOrder(cart);
            System.out.println("   -> Placed Order #" + orderId2 + ". Now testing Customer Cancel Order #" + orderId2 + "...");
            boolean isCancelled = orderBUS.cancelOrder(orderId2);
            System.out.println("   -> Order #" + orderId2 + " cancelled: " + isCancelled);

            // 5. View order history
            System.out.println("\n5. Order History for " + customer.getFullName() + ":");
            List<Order> myOrders = orderBUS.getMyOrderHistory();
            for (Order o : myOrders) {
                System.out.println("   - Order #" + o.getId() + " | Total: $" + o.getTotalAmount() + " | Status: " + o.getStatus());
            }

            // 6. Customer Log out
            authBUS.logout();
            System.out.println("\n6. Customer logged out. Is Logged In: " + AuthBUS.isLoggedIn());


            System.out.println("\n================ TEST CASHIER FLOW ================");

            // 7. Cashier Log in
            User cashier = authBUS.login("cashier1", "123");
            System.out.println("7. Cashier Login: " + (cashier != null ? "Success (" + cashier.getProfileSummary() + ")" : "Failed"));

            // 8. Check stock
            System.out.println("\n8. Check Low Stock (<= 5 units):");
            List<Cake> lowStock = cakeBUS.getLowStockCakes(5);
            for (Cake c : lowStock) {
                System.out.println("   - " + c.getName() + ": " + c.getStock() + " left");
            }

            // 9. View customer profile
            User profile = managementBUS.viewCustomerProfile(1);
            System.out.println("\n9. View Customer Profile (ID 1): " + profile.getProfileSummary());

            // 10. Confirm orders & Process transactions
            System.out.println("\n10. Cashier confirms order and processes payment:");
            List<Order> pendingOrders = orderBUS.getPendingOrders();
            System.out.println("   - Pending orders count: " + pendingOrders.size());

            if (!pendingOrders.isEmpty()) {
                Order orderToProcess = pendingOrders.get(pendingOrders.size() - 1); // Order #1

                // Confirm order (deducts stock)
                boolean confirmed = orderBUS.confirmOrder(orderToProcess);
                System.out.println("   - Confirm Order #" + orderToProcess.getId() + ": " + confirmed);
                System.out.println("   - Strawberry Shortcake stock after confirm (was 10, bought 3): " + cakeBUS.checkStock(1));

                // Calculate change & Process payment
                double customerPaid = 100.00;
                double change = orderBUS.calculateChange(orderToProcess.getTotalAmount(), customerPaid);
                System.out.println("   - Total: $" + orderToProcess.getTotalAmount() + " | Paid: $" + customerPaid + " | Change: $" + change);

                boolean paid = orderBUS.processTransaction(orderToProcess, customerPaid);
                System.out.println("   - Payment Status: " + (paid ? "PAID" : "FAILED"));
            }

            // 11. Daily revenue
            double todayRevenue = managementBUS.calculateDailyRevenue(LocalDate.now());
            System.out.println("\n11. Daily Revenue (" + LocalDate.now() + "): $" + todayRevenue);

            // 12. Cashier Log out
            authBUS.logout();
            System.out.println("\n12. Cashier logged out.");

        } catch (BakeryException e) {
            System.err.println("BUSINESS LOGIC ERROR: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
