package com.bakery.bakerymanagementsystem;

import java.util.List;

/**
 * Demo data provider. Replace this provider with a service/DAO-backed provider
 * when the database team is ready; the JavaFX controller does not need redesign.
 */
public final class SampleDataProvider implements BakeryDataProvider {

    @Override
    public List<ManagerDashboardController.OrderRecord> orders() {
        return List.of(
                new ManagerDashboardController.OrderRecord("#1024", "Nguyen Hoa", "17 Oct 2026",
                        "3 units", "₫102,600", "09:15", "BAKING",
                        "Customer C001 · Membership card MC-0001 · Cashier K001")
        );
    }

    @Override
    public List<ManagerDashboardController.EmployeeRecord> employees() {
        return List.of(
                new ManagerDashboardController.EmployeeRecord("E001", "Nguyen Van Khuong", "Management",
                        "Manager", "Not provided in assignment", "0901 234 567",
                        "Not provided in assignment", "Not specified"),
                new ManagerDashboardController.EmployeeRecord("K001", "Le Thi Binh", "Front of House",
                        "Cashier", "Not provided in assignment", "0902 345 678",
                        "Not provided in assignment", "Not specified"),
                new ManagerDashboardController.EmployeeRecord("B001", "Pham Minh Chau", "Pâtisserie",
                        "Baker", "Not provided in assignment", "0903 456 789",
                        "Not provided in assignment", "Not specified"),
                new ManagerDashboardController.EmployeeRecord("B002", "Hoang Gia Huy", "Pâtisserie",
                        "Baker", "Not provided in assignment", "0906 265 444",
                        "Not provided in assignment", "Not specified"),
                new ManagerDashboardController.EmployeeRecord("L001", "Tran Thi Mai", "Operations",
                        "Cleaner", "Not provided in assignment", "0909 123 456",
                        "Not provided in assignment", "Not specified")
        );
    }

    @Override
    public List<ManagerDashboardController.InventoryRecord> inventory() {
        return List.of(
                new ManagerDashboardController.InventoryRecord("I001", "Bread flour", "Dry goods", 40, "kg", 15),
                new ManagerDashboardController.InventoryRecord("I002", "Cake flour", "Dry goods", 25, "kg", 10),
                new ManagerDashboardController.InventoryRecord("I003", "All-purpose flour", "Dry goods", 30, "kg", 10),
                new ManagerDashboardController.InventoryRecord("I004", "White sugar", "Dry goods", 30, "kg", 10),
                new ManagerDashboardController.InventoryRecord("I005", "Powdered sugar", "Dry goods", 8, "kg", 3),
                new ManagerDashboardController.InventoryRecord("I006", "Brown sugar", "Dry goods", 6, "kg", 2),
                new ManagerDashboardController.InventoryRecord("I007", "Salt", "Dry goods", 5, "kg", 1),
                new ManagerDashboardController.InventoryRecord("I008", "Baking powder", "Dry goods", 2, "kg", 0.5),
                new ManagerDashboardController.InventoryRecord("I009", "Baking soda", "Dry goods", 1, "kg", 0.3),
                new ManagerDashboardController.InventoryRecord("I010", "Instant yeast", "Dry goods", 2, "kg", 0.5),
                new ManagerDashboardController.InventoryRecord("I011", "Cornstarch", "Dry goods", 3, "kg", 1),
                new ManagerDashboardController.InventoryRecord("I012", "Cocoa powder", "Dry goods", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I013", "Matcha powder", "Dry goods", 2, "kg", 0.5),
                new ManagerDashboardController.InventoryRecord("I014", "Rolled oats", "Dry goods", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I015", "Instant coffee powder", "Dry goods", 1, "kg", 0.3),
                new ManagerDashboardController.InventoryRecord("I016", "Graham cracker crumbs", "Dry goods", 5, "kg", 2),
                new ManagerDashboardController.InventoryRecord("I017", "Oreo crumbs", "Dry goods", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I018", "Almond flour", "Dry goods", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I019", "Almond slices", "Dry goods", 3, "kg", 1),
                new ManagerDashboardController.InventoryRecord("I020", "Unsalted butter", "Dairy & eggs", 20, "kg", 8),
                new ManagerDashboardController.InventoryRecord("I021", "Laminating butter sheet", "Dairy & eggs", 15, "kg", 6),
                new ManagerDashboardController.InventoryRecord("I022", "Eggs", "Dairy & eggs", 300, "piece", 100),
                new ManagerDashboardController.InventoryRecord("I023", "Fresh milk", "Dairy & eggs", 25, "litre", 10),
                new ManagerDashboardController.InventoryRecord("I024", "Whipping cream", "Dairy & eggs", 15, "litre", 5),
                new ManagerDashboardController.InventoryRecord("I025", "Cream cheese", "Dairy & eggs", 12, "kg", 4),
                new ManagerDashboardController.InventoryRecord("I026", "Sour cream", "Dairy & eggs", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I027", "Cheddar cheese", "Dairy & eggs", 5, "kg", 2),
                new ManagerDashboardController.InventoryRecord("I028", "Vegetable oil", "Oils & extracts", 10, "litre", 3),
                new ManagerDashboardController.InventoryRecord("I029", "Vanilla extract", "Oils & extracts", 1, "litre", 0.3),
                new ManagerDashboardController.InventoryRecord("I030", "Dark chocolate", "Chocolate", 8, "kg", 3),
                new ManagerDashboardController.InventoryRecord("I031", "White chocolate", "Chocolate", 5, "kg", 2),
                new ManagerDashboardController.InventoryRecord("I032", "Chocolate chips", "Chocolate", 6, "kg", 2),
                new ManagerDashboardController.InventoryRecord("I033", "Strawberries", "Fruit & fillings", 6, "kg", 2.5),
                new ManagerDashboardController.InventoryRecord("I034", "Strawberry jam", "Fruit & fillings", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I035", "Blueberries", "Fruit & fillings", 5, "kg", 2),
                new ManagerDashboardController.InventoryRecord("I036", "Blueberry filling", "Fruit & fillings", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I037", "Oranges", "Fruit & fillings", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I038", "Lemons", "Fruit & fillings", 4, "kg", 1.5),
                new ManagerDashboardController.InventoryRecord("I039", "Bananas", "Fruit & fillings", 5, "kg", 2),
                new ManagerDashboardController.InventoryRecord("I040", "Red bean paste", "Fruit & fillings", 5, "kg", 2),
                new ManagerDashboardController.InventoryRecord("I041", "Desiccated coconut", "Fruit & fillings", 3, "kg", 1),
                new ManagerDashboardController.InventoryRecord("I042", "Raisins", "Fruit & fillings", 3, "kg", 1),
                new ManagerDashboardController.InventoryRecord("I043", "Cake boxes", "Packaging", 150, "piece", 40),
                new ManagerDashboardController.InventoryRecord("I044", "Gift boxes", "Packaging", 100, "piece", 30),
                new ManagerDashboardController.InventoryRecord("I045", "Paper bags", "Packaging", 500, "piece", 150),
                new ManagerDashboardController.InventoryRecord("I046", "Muffin cups", "Packaging", 600, "piece", 200),
                new ManagerDashboardController.InventoryRecord("I047", "Floor cleaner", "Cleaning supplies", 10, "litre", 3),
                new ManagerDashboardController.InventoryRecord("I048", "Dish soap", "Cleaning supplies", 8, "litre", 3),
                new ManagerDashboardController.InventoryRecord("I049", "Sanitizer", "Cleaning supplies", 6, "litre", 2),
                new ManagerDashboardController.InventoryRecord("I050", "Trash bags", "Cleaning supplies", 200, "piece", 50)
        );
    }

    @Override
    public List<ManagerDashboardController.CustomerRecord> customers() {
        return List.of(
                new ManagerDashboardController.CustomerRecord("C001", "Nguyen Hoa",
                        "Not provided in assignment", "0904 567 890", "Gold", 560,
                        "Not provided in assignment"),
                new ManagerDashboardController.CustomerRecord("C002", "Tran Minh Tuan",
                        "Not provided in assignment", "0907 285 916", "Silver", 230,
                        "Not provided in assignment"),
                new ManagerDashboardController.CustomerRecord("C003", "Le Van Phuc",
                        "Not provided in assignment", "0908 428 823", "Guest", 0,
                        "Not provided in assignment")
        );
    }

}