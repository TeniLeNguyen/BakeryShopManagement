package main;

import bus.AuthBUS;
import bus.CakeBUS;
import bus.ManagementBUS;
import bus.OrderBUS;
import dao.postgres.PostgresCakeDAO;
import dao.postgres.PostgresOrderDAO;
import dao.postgres.PostgresUserDAO;
import dto.Cake;
import dto.Customer;
import dto.Order;
import dto.OrderDetail;
import dto.OrderStatus;
import dto.User;
import exception.BakeryException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Terminal demo: runs the Controller tier (BUS classes) on top of the PostgreSQL DAOs,
 * prints what each use case returns and checks the results.
 *
 * Before every run reset the data:
 *   psql -U postgres -d bakery_db -f database/schema.sql -f database/seed.sql
 */
public class PostgresDemoTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  [PASS] " + name);
        } else {
            failed++;
            System.out.println("  [FAIL] " + name);
        }
    }

    private static String vnd(double value) {
        return String.format(Locale.US, "%,.0f VND", value);
    }

    private static void title(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }

    private static void printCakes(List<Cake> cakes, boolean showStock) {
        for (Cake c : cakes) {
            System.out.println(String.format(Locale.US, "   #%-2d %-32s %-14s %10s%s   %s",
                    c.getId(), c.getName(), c.getCategory(), vnd(c.getPrice()),
                    showStock ? "   stock: " + c.getStock() : "", c.getImagePath().replace("images/products/", "")));
        }
    }

    private static void printOrder(Order o) {
        System.out.println("   Order #" + o.getId() + " | " + o.getOrderDate().toLocalDate()
                + " | " + o.getStatus() + " | total " + vnd(o.getTotalAmount()));
        for (OrderDetail d : o.getDetails()) {
            System.out.println("        - " + d.getQuantity() + " x " + d.getCakeName() + " (" + vnd(d.getUnitPrice()) + ")");
        }
    }

    public static void main(String[] args) throws Exception {
        PostgresUserDAO userDAO = new PostgresUserDAO();
        PostgresCakeDAO cakeDAO = new PostgresCakeDAO();
        PostgresOrderDAO orderDAO = new PostgresOrderDAO();

        AuthBUS authBUS = new AuthBUS(userDAO);
        CakeBUS cakeBUS = new CakeBUS(cakeDAO);
        OrderBUS orderBUS = new OrderBUS(orderDAO, cakeDAO);
        ManagementBUS managementBUS = new ManagementBUS(userDAO, orderDAO);

        title("LOGIN");
        check("wrong password is rejected", authBUS.login("Customer", "0000") == null);
        check("unknown user is rejected", authBUS.login("nobody", "1234") == null);
        check("profile-only customer (alice) cannot log in", authBUS.login("alice", "") == null);
        User customer = authBUS.login("Customer", "1234");
        check("Customer / 1234 -> customer GUI", customer != null && AuthBUS.isCustomer());
        System.out.println("   " + customer.getProfileSummary());

        title("CUSTOMER: MENU, FILTER, DETAILS");
        List<Cake> menu = cakeBUS.getMenu();
        check("menu has 33 cakes (the menu of the GUI)", menu.size() == 33);
        check("images are the files of the GUI (images/products/M101..., M704...)",
                menu.get(0).getImagePath().startsWith("images/products/M101") && menu.get(32).getImagePath().startsWith("images/products/M704"));
        System.out.println("   First 5 cakes of the menu (customers do not see the stock):");
        printCakes(menu.subList(0, 5), false);

        System.out.println("   Filter: category = Croissant, max price 38,000:");
        List<Cake> croissants = cakeBUS.filterCakes(null, "Croissant", null, 38000.0);
        printCakes(croissants, false);
        check("category Croissant, price <= 38,000 -> 3 cakes", croissants.size() == 3);
        check("price range 15,000 - 18,000 -> 4 cookies", cakeBUS.filterCakes(15000.0, 18000.0).size() == 4);
        check("name contains 'matcha' -> 4 cakes", cakeBUS.filterCakes("matcha").size() == 4);
        List<Cake> oreo = cakeBUS.filterCakes(null, null, "oreo", null, null);
        check("ingredient 'oreo' -> Oreo Cheesecake Slice", oreo.size() == 1 && oreo.get(0).getName().equals("Oreo Cheesecake Slice"));
        check("ingredient 'almond' -> Almond croissant", cakeBUS.filterCakes(null, null, "almond", null, null).size() == 1);

        Cake detail = cakeBUS.getProductDetails(1);
        System.out.println("   Details of cake #1: " + detail.getName());
        System.out.println("   Ingredients: " + detail.getIngredients());
        check("cake #1 has 10 ingredients", detail.getIngredients().size() == 10);

        title("CUSTOMER: CART, PLACE ORDER, CANCEL");
        List<OrderDetail> cart = new ArrayList<>();
        orderBUS.addItemToCart(cart, 1, 2);
        orderBUS.addItemToCart(cart, 12, 1);
        orderBUS.addItemToCart(cart, 7, 1);
        orderBUS.updateItemQuantity(cart, 1, 3);
        orderBUS.removeItemFromCart(cart, 7);
        System.out.println("   Cart total: " + vnd(orderBUS.calculateCartTotal(cart)));
        check("cart total = 3 x 35,000 + 32,000 = 137,000", orderBUS.calculateCartTotal(cart) == 137000.0);
        int order1 = orderBUS.placeOrder(cart);
        check("order #" + order1 + " placed (status PENDING)", order1 > 12);
        check("placing an order does NOT change the stock", cakeBUS.checkStock(1) == 20 && cakeBUS.checkStock(12) == 25);

        orderBUS.addItemToCart(cart, 2, 2);
        int order2 = orderBUS.placeOrder(cart);
        check("customer cancels own PENDING order #" + order2, orderBUS.cancelOrder(order2));
        check("cancelled order keeps the stock", cakeBUS.checkStock(2) == 18);

        boolean tooMany = false;
        try {
            orderBUS.addItemToCart(new ArrayList<>(), 5, 13);
        } catch (BakeryException e) {
            tooMany = true;
            System.out.println("   Expected error: " + e.getMessage());
        }
        check("cannot put more than the stock (12) in the cart", tooMany);

        System.out.println("   Order history of " + customer.getFullName() + " (newest first):");
        List<Order> history = orderBUS.getMyOrderHistory();
        for (Order o : history) {
            printOrder(o);
        }
        check("history has 7 orders with their cakes", history.size() == 7 && history.get(0).getDetails().size() == 1);
        authBUS.logout();

        title("CASHIER: STOCK, CUSTOMER PROFILE");
        check("a customer cannot use cashier features", managementBUS.searchCustomers("09").isEmpty());
        User cashier = authBUS.login("Cashier", "5678");
        check("Cashier / 5678 -> cashier GUI", cashier != null && AuthBUS.isCashier());
        System.out.println("   " + cashier.getProfileSummary());

        System.out.println("   Low stock (<= 12 units):");
        List<Cake> low = cakeBUS.getLowStockCakes(12);
        printCakes(low, true);
        check("2 cakes have 12 units or less", low.size() == 2);

        List<Customer> byPhone = managementBUS.searchCustomers("0901112222");
        System.out.println("   Search customer by phone 0901112222: " + byPhone.get(0).getProfileSummary());
        check("search by phone -> Alice Johnson", byPhone.size() == 1 && byPhone.get(0).getFullName().equals("Alice Johnson"));
        check("search by name part 'bob'", managementBUS.searchCustomers("bob").size() == 1);
        check("view customer profile by id", managementBUS.viewCustomerProfile(3) != null);

        title("CASHIER: CONFIRM ORDER AND PAYMENT");
        List<Order> pending = orderBUS.getPendingOrders();
        System.out.println("   Pending orders:");
        for (Order o : pending) {
            printOrder(o);
        }
        check("2 pending orders (#12 from the sample data and the new #" + order1 + ")", pending.size() == 2);

        Order toProcess = orderDAO.getOrderById(order1);
        check("confirm order #" + order1, orderBUS.confirmOrder(toProcess));
        System.out.println("   Stock of cake #1: 20 -> " + cakeBUS.checkStock(1) + ", cake #12: 25 -> " + cakeBUS.checkStock(12));
        check("stock deducted after confirm (cake 1 = 17, cake 12 = 24)", cakeBUS.checkStock(1) == 17 && cakeBUS.checkStock(12) == 24);
        check("status is CONFIRMED", orderDAO.getOrderById(order1).getStatus() == OrderStatus.CONFIRMED);

        double paidAmount = 200000.0;
        double change = orderBUS.calculateChange(toProcess.getTotalAmount(), paidAmount);
        System.out.println("   Total " + vnd(toProcess.getTotalAmount()) + " | customer paid " + vnd(paidAmount) + " | change " + vnd(change));
        check("change = 63,000", change == 63000.0);
        boolean paid = orderBUS.processTransaction(toProcess, paidAmount);
        Order paidOrder = orderDAO.getOrderById(order1);
        check("payment processed -> PAID by the cashier", paid && paidOrder.getStatus() == OrderStatus.PAID
                && paidOrder.getCashierId() != null && paidOrder.getCashierId() == cashier.getId());

        System.out.println("   Cashier confirms sample order #12, then cancels it (stock must come back):");
        check("confirm order #12", orderBUS.confirmOrder(12));
        check("stock deducted (cake 16 = 14, cake 23 = 33)", cakeBUS.checkStock(16) == 14 && cakeBUS.checkStock(23) == 33);
        check("cashier cancels the CONFIRMED order #12", orderBUS.cancelOrder(12));
        check("stock restored (cake 16 = 15, cake 23 = 35)", cakeBUS.checkStock(16) == 15 && cakeBUS.checkStock(23) == 35);
        check("order #12 is CANCELLED", orderDAO.getOrderById(12).getStatus() == OrderStatus.CANCELLED);

        title("CASHIER: REVENUE (7 DAYS)");
        double today = managementBUS.calculateDailyRevenue(LocalDate.now());
        System.out.println("   Revenue today: " + vnd(today));
        check("today's revenue = 137,000", today == 137000.0);

        Map<LocalDate, Double> week = managementBUS.getRevenueByDateRange(LocalDate.now().minusDays(6), LocalDate.now());
        double max = week.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        double total = 0;
        for (Map.Entry<LocalDate, Double> e : week.entrySet()) {
            int bar = (int) Math.round(e.getValue() / max * 40);
            System.out.println(String.format(Locale.US, "   %s | %-40s %12s", e.getKey(), "#".repeat(bar), vnd(e.getValue())));
            total += e.getValue();
        }
        check("7 days in the range", week.size() == 7);
        check("revenue 6 days ago = 162,000", week.get(LocalDate.now().minusDays(6)) == 162000.0);
        check("revenue 3 days ago = 95,000", week.get(LocalDate.now().minusDays(3)) == 95000.0);
        check("total of 7 days = 990,000 (cancelled orders not counted)", total == 990000.0);
        authBUS.logout();

        title("RULES AFTER PAYMENT");
        authBUS.login("Customer", "1234");
        boolean blocked = false;
        try {
            orderBUS.cancelOrder(order1);
        } catch (BakeryException e) {
            blocked = true;
            System.out.println("   Expected error: " + e.getMessage());
        }
        check("customer cannot cancel a paid order", blocked);
        authBUS.logout();

        System.out.println();
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
