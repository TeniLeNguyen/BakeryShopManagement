package com.bakery.bakerymanagementsystem;


import bus.AuthBUS;
import bus.ManagementBUS;
import bus.OrderBUS;
import dao.ICakeDAO;
import dao.IOrderDAO;
import dao.IUserDAO;
import bus.CakeBUS;
import dao.postgres.PostgresCakeDAO;
import dao.postgres.PostgresOrderDAO;
import dao.postgres.PostgresUserDAO;
import dto.Customer;
import dto.Order;
import dto.OrderDetail;
import dto.OrderStatus;
import dto.Cake;
import exception.BakeryException;


import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ProgressBar;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;




import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;


import java.net.URL;
import java.util.Locale;




public class ManagerDashboardController {




    // Swap SampleDataProvider for a database-backed implementation later.
    private final BakeryDataProvider dataProvider = new SampleDataProvider();
    private final IUserDAO userDAO = new PostgresUserDAO();
    private final IOrderDAO orderDAO = new PostgresOrderDAO();
    private final ICakeDAO cakeDAO = new PostgresCakeDAO();
    private final OrderBUS orderBUS = new OrderBUS(orderDAO, cakeDAO);
    private final CakeBUS cakeBUS = new CakeBUS(cakeDAO);
    private final ManagementBUS managementBUS = new ManagementBUS(userDAO, orderDAO);


    private final Map<String, Order> dbOrderByDisplayId = new HashMap<>();


    // ------------------------------------------
    // MAIN PAGE CONTROLS
    // ------------------------------------------




    @FXML private BorderPane root;
    @FXML private StackPane pageContainer;




    @FXML private ScrollPane dashboardPage;
    @FXML private ScrollPane productsPage;
    @FXML private ScrollPane detailPage;
    @FXML private ScrollPane ordersPage;
    @FXML private ScrollPane orderViewPage;
    @FXML private ScrollPane employeesPage;
    @FXML private ScrollPane employeeProfilePage;
    @FXML private ScrollPane inventoryPage;
    @FXML private ScrollPane customersPage;
    @FXML private ScrollPane membershipPage;
    @FXML private ScrollPane revenuePage;
    @FXML private ScrollPane reportsPage;




    @FXML private Button dashboardButton;
    @FXML private Button productsButton;
    @FXML private Button ordersButton;
    @FXML private Button employeesButton;
    @FXML private Button inventoryButton;
    @FXML private Button customersButton;
    @FXML private Button membershipButton;
    @FXML private Button revenueButton;
    @FXML private Button reportsButton;




    @FXML private Label dashboardDate;
    @FXML private LineChart<String, Number> revenueChart;
    @FXML private Label kpiDailyOrdersValue;
    @FXML private Label kpiRevenueTodayValue;
    @FXML private Label kpiConfirmedTodayValue;
    @FXML private Label kpiPaidTodayValue;
    @FXML private Label kpiDailyOrdersDelta;
    @FXML private Label kpiRevenueTodayDelta;
    @FXML private VBox dashboardInventoryAlertsContainer;
    @FXML private VBox dashboardRecentOrdersContainer;




    // ------------------------------------------
    // PRODUCT SEARCH CONTROLS
    // ------------------------------------------




    @FXML private TextField productSearch;
    @FXML private FlowPane productGrid;
    @FXML private Label noResultsMessage;




    // ------------------------------------------
    // PRODUCT DETAIL CONTROLS
    // ------------------------------------------




    @FXML private ImageView detailImage;




    @FXML private Label detailCode;
    @FXML private Label detailInfoCode;
    @FXML private Label detailName;
    @FXML private Label detailCount;
    @FXML private Label detailBonus;
    @FXML private Label detailDescription;




    @FXML private VBox variantsContainer;








    // ------------------------------------------
    // ORDERS MANAGEMENT CONTROLS (DATA SOURCE: SAMPLE PROVIDER)
    // ------------------------------------------




    @FXML private TextField orderSearch;
    @FXML private VBox orderRowsContainer;
    @FXML private Label noOrdersMessage;
    @FXML private VBox orderItemsContainer;
    @FXML private HBox orderTimeline;




    @FXML private Label totalOrdersValue;
    @FXML private Label pendingOrdersValue;
    @FXML private Label preparingOrdersValue;
    @FXML private Label deliveredOrdersValue;




    @FXML private Label orderDetailTitle;
    @FXML private Label orderDetailStatus;
    @FXML private Label orderDetailSubtotal;
    @FXML private Label orderDetailDeliveryFee;
    @FXML private Label orderDetailPayment;
    @FXML private Label orderDetailCustomer;
    @FXML private Label orderDetailDate;
    @FXML private Label orderDetailItems;
    @FXML private Label orderDetailTotal;
    @FXML private Label orderDetailNote;
    @FXML private ComboBox<String> orderStatusChoice;




    @FXML private Button filterAllButton;
    @FXML private Button filterPendingButton;
    @FXML private Button filterPreparingButton;
    @FXML private Button filterDeliveryButton;
    @FXML private Button filterDeliveredButton;
    @FXML private Button filterCancelledButton;




    private final List<OrderRecord> sampleOrders = new ArrayList<>();
    private String selectedOrderFilter = "All";
    private OrderRecord selectedOrder;




    static class OrderRecord {
        private final String id;
        private final String customer;
        private final String date;
        private final String items;
        private final String total;
        private final String time;
        private final String note;
        private String status;




        OrderRecord(String id, String customer, String date,
                    String items, String total, String time,
                    String status, String note) {
            this.id = id;
            this.customer = customer;
            this.date = date;
            this.items = items;
            this.total = total;
            this.time = time;
            this.status = status;
            this.note = note;
        }
    }








    // ------------------------------------------
    // EMPLOYEES MANAGEMENT (DATA SOURCE: SAMPLE PROVIDER)
    // ------------------------------------------
    @FXML private TextField employeeSearch;
    @FXML private ComboBox<String> employeeDepartmentFilter;
    @FXML private ComboBox<String> employeeStatusFilter;
    @FXML private VBox employeeRowsContainer;
    @FXML private Label noEmployeesMessage;
    @FXML private Label employeeTotalValue;
    @FXML private Label employeeActiveValue;
    @FXML private Label employeeLeaveValue;
    @FXML private Label employeeDepartmentValue;




    @FXML private Label employeeProfileName;
    @FXML private Label employeeProfileRole;
    @FXML private Label employeeProfileId;
    @FXML private Label employeeProfileEmail;
    @FXML private Label employeeProfilePhone;
    @FXML private Label employeeProfileDepartment;
    @FXML private Label employeeProfilePosition;
    @FXML private Label employeeProfileStartDate;
    @FXML private Label employeeProfileStatus;
    @FXML private Button editEmployeeButton;
    @FXML private VBox employeeEditForm;
    @FXML private TextField editEmployeeName;
    @FXML private TextField editEmployeeEmail;
    @FXML private TextField editEmployeePhone;
    @FXML private TextField editEmployeeStartDate;
    @FXML private TextField editEmployeePosition;
    @FXML private ComboBox<String> editEmployeeDepartment;
    @FXML private ComboBox<String> editEmployeeStatus;
    @FXML private Label employeeFormHeading;
    @FXML private Button employeeFormSaveButton;




    private boolean creatingEmployee = false;




    private final List<EmployeeRecord> sampleEmployees = new ArrayList<>();
    private EmployeeRecord selectedEmployee;




    static class EmployeeRecord {
        private final String id;
        private String name, department, role, email, phone, startDate, status;




        EmployeeRecord(String id, String name, String department, String role,
                       String email, String phone, String startDate, String status) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.role = role;
            this.email = email;
            this.phone = phone;
            this.startDate = startDate;
            this.status = status;
        }
    }








    // ------------------------------------------
    // INVENTORY MANAGEMENT (DATA SOURCE: SAMPLE PROVIDER)
    // ------------------------------------------
    @FXML private TextField inventorySearch;
    @FXML private ComboBox<String> inventoryCategoryFilter;
    @FXML private ComboBox<String> inventoryStatusFilter;
    @FXML private VBox inventoryRowsContainer;
    @FXML private Label noInventoryMessage;
    @FXML private Label inventoryTotalValue;
    @FXML private Label inventoryLowValue;
    @FXML private Label inventoryOutValue;
    @FXML private Label inventoryCategoryValue;




    private final List<InventoryRecord> inventoryItems = new ArrayList<>();




    static class InventoryRecord {
        private final String code;
        private String name;
        private String category;
        private double quantity;
        private String unit;
        private double reorderLevel;




        InventoryRecord(String code, String name, String category,
                        double quantity, String unit, double reorderLevel) {
            this.code = code;
            this.name = name;
            this.category = category;
            this.quantity = quantity;
            this.unit = unit;
            this.reorderLevel = reorderLevel;
        }




        private String getStatus() {
            if (quantity <= 0) return "Out of Stock";
            if (quantity <= reorderLevel) return "Low Stock";
            return "In Stock";
        }
    }












    // ------------------------------------------
    // REVENUE & REPORTS CONTROLS
    // ------------------------------------------
    @FXML private Label revenueTotalValue;
    @FXML private Label revenueOrdersValue;
    @FXML private Label revenueAverageValue;
    @FXML private Label revenueRefundValue;
    @FXML private VBox revenueBarsContainer;
    @FXML private VBox revenueCategoryContainer;
    @FXML private VBox revenuePaymentContainer;




    @FXML private ComboBox<String> reportTypeChoice;
    @FXML private ComboBox<String> reportPeriodChoice;
    @FXML private Label reportPeriodValue;
    @FXML private Label reportPreviewTitle;
    @FXML private VBox reportPreviewRows;




    private final List<String[]> currentReportRows = new ArrayList<>();




    // ------------------------------------------
    // CUSTOMER MANAGEMENT — DATA SOURCE: SAMPLE PROVIDER
    // ------------------------------------------
    @FXML private TextField customerSearch;
    @FXML private ComboBox<String> customerTierFilter;
    @FXML private ComboBox<String> customerTypeFilter;
    @FXML private VBox customerRowsContainer;
    @FXML private Label noCustomersMessage;
    @FXML private Label customersTotalValue;
    @FXML private Label customersMemberValue;
    @FXML private Label customersPointsValue;
    @FXML private Label customersVipValue;
    @FXML private Label membershipMembersValue;
    @FXML private Label membershipPointsValue;
    @FXML private Label membershipPremiumValue;
    @FXML private VBox membershipRowsContainer;




    private final List<CustomerRecord> customerRecords = new ArrayList<>();




    static class CustomerRecord {
        private final String id;
        private String name;
        private String email;
        private String phone;
        private String tier;
        private int points;
        private String lastVisit;




        CustomerRecord(String id, String name, String email, String phone,
                       String tier, int points, String lastVisit) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.tier = tier;
            this.points = points;
            this.lastVisit = lastVisit;
        }
    }




    // ------------------------------------------
    // INITIALIZE
    // ------------------------------------------




    @FXML
    public void initialize() {




        showDashboard();
        loadDashboardDate();

        loadSampleOrders();
        refreshOrders();
        updateDashboardKpis();
        loadRevenueChart();




        loadSampleEmployees();
        setupEmployeeFilters();
        if (editEmployeeDepartment != null) {
            editEmployeeDepartment.getItems().setAll(
                    "Management", "Pâtisserie", "Front of House", "Operations"
            );
        }
        if (editEmployeeStatus != null) {
            editEmployeeStatus.getItems().setAll("Not specified");
        }
        refreshEmployees();




        loadSampleInventory();
        setupInventoryFilters();
        refreshInventory();
        updateDashboardLowerPanels();




        loadSampleCustomers();
        setupCustomerFilters();
        refreshCustomers();
        refreshMembership();




        setupRevenuePage();
        setupReportsPage();
        renderRevenue();
        generateReport();




        if (inventorySearch != null) {
            inventorySearch.textProperty().addListener(
                    (observable, oldValue, newValue) -> refreshInventory()
            );
        }
        if (inventoryCategoryFilter != null) {
            inventoryCategoryFilter.valueProperty().addListener(
                    (observable, oldValue, newValue) -> refreshInventory()
            );
        }
        if (inventoryStatusFilter != null) {
            inventoryStatusFilter.valueProperty().addListener(
                    (observable, oldValue, newValue) -> refreshInventory()
            );
        }




        if (customerSearch != null) {
            customerSearch.textProperty().addListener(
                    (observable, oldValue, newValue) -> refreshCustomers()
            );
        }
        if (customerTierFilter != null) {
            customerTierFilter.valueProperty().addListener(
                    (observable, oldValue, newValue) -> refreshCustomers()
            );
        }
        if (customerTypeFilter != null) {
            customerTypeFilter.valueProperty().addListener(
                    (observable, oldValue, newValue) -> refreshCustomers()
            );
        }



        if (reportPeriodChoice != null) {
            reportPeriodChoice.valueProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) reportPeriodValue.setText(newValue);
                    }
            );
        }




        if (orderSearch != null) {
            orderSearch.textProperty().addListener((observable, oldValue, newValue) -> refreshOrders());
        }
        if (orderStatusChoice != null) {
            orderStatusChoice.getItems().setAll(
                    "PENDING", "CONFIRMED", "PAID", "CANCELLED"
            );
        }




        if (employeeSearch != null) {
            employeeSearch.textProperty().addListener(
                    (observable, oldValue, newValue) -> refreshEmployees()
            );
        }
        if (employeeDepartmentFilter != null) {
            employeeDepartmentFilter.valueProperty().addListener(
                    (observable, oldValue, newValue) -> refreshEmployees()
            );
        }
        if (employeeStatusFilter != null) {
            employeeStatusFilter.valueProperty().addListener(
                    (observable, oldValue, newValue) -> refreshEmployees()
            );
        }




        // Live product search
        if (productSearch != null) {
            productSearch.textProperty().addListener(
                    (observable, oldValue, newValue) ->
                            filterProducts(newValue)
            );
        }




        System.out.println("LVT Maison Dashboard initialized.");
    }




    // ------------------------------------------
    // LOAD DASHBOARD DATE
    // ------------------------------------------




    private void loadDashboardDate() {




        if (dashboardDate == null) {
            return;
        }




        dashboardDate.setText(
                java.time.LocalDate.now().format(
                        java.time.format.DateTimeFormatter.ofPattern(
                                "EEEE, dd MMMM yyyy",
                                Locale.ENGLISH
                        )
                ).toUpperCase(Locale.ENGLISH)
        );
    }

    // ------------------------------------------
    // UPDATE DASHBOARD KPIs
    // ------------------------------------------

    private void updateDashboardKpis() {
        java.time.LocalDate today = java.time.LocalDate.now();
        int dailyOrders = 0;
        int confirmedCount = 0;
        int paidCount = 0;

        if (AuthBUS.isCashier() && !dbOrderByDisplayId.isEmpty()) {
            for (Order o : dbOrderByDisplayId.values()) {
                boolean isToday = o.getOrderDate() != null && o.getOrderDate().toLocalDate().equals(today);
                if (isToday && o.getStatus() != OrderStatus.CANCELLED) {
                    dailyOrders++;
                }
                if (o.getStatus() == OrderStatus.CONFIRMED) {
                    confirmedCount++;
                } else if (o.getStatus() == OrderStatus.PAID && isToday) {
                    paidCount++;
                }
            }
        }

        double todayRevenue = AuthBUS.isCashier()
                ? managementBUS.calculateDailyRevenue(today)
                : 0.0;

        if (kpiDailyOrdersValue != null) {
            kpiDailyOrdersValue.setText(String.valueOf(dailyOrders));
        }
        if (kpiRevenueTodayValue != null) {
            if (todayRevenue >= 1_000_000) {
                kpiRevenueTodayValue.setText(String.format(Locale.ROOT, "₫%.2fM", todayRevenue / 1_000_000.0));
            } else {
                kpiRevenueTodayValue.setText("₫" + String.format(Locale.ROOT, "%,.0f", todayRevenue));
            }
        }
        if (kpiConfirmedTodayValue != null) {
            kpiConfirmedTodayValue.setText(String.valueOf(confirmedCount));
        }
        if (kpiPaidTodayValue != null) {
            kpiPaidTodayValue.setText(String.valueOf(paidCount));
        }

        java.time.LocalDate yesterday = today.minusDays(1);
        int yesterdayOrders = 0;

        if (AuthBUS.isCashier() && !dbOrderByDisplayId.isEmpty()) {
            for (Order o : dbOrderByDisplayId.values()) {
                if (o.getOrderDate() != null
                        && o.getOrderDate().toLocalDate().equals(yesterday)
                        && o.getStatus() != OrderStatus.CANCELLED) {
                    yesterdayOrders++;
                }
            }
        }

        double yesterdayRevenue = AuthBUS.isCashier()
                ? managementBUS.calculateDailyRevenue(yesterday)
                : 0.0;

        if (kpiDailyOrdersDelta != null) {
            kpiDailyOrdersDelta.setText(formatComparison(dailyOrders, yesterdayOrders));
        }
        if (kpiRevenueTodayDelta != null) {
            kpiRevenueTodayDelta.setText(formatComparison(todayRevenue, yesterdayRevenue));
        }

    }

    private String formatComparison(double todayVal, double yesterdayVal) {
        if (yesterdayVal <= 0) {
            return todayVal > 0 ? "↑ 100% compared with yesterday" : "0% compared with yesterday";
        }
        double diffPercent = ((todayVal - yesterdayVal) / yesterdayVal) * 100.0;
        if (Math.abs(diffPercent) < 0.5) {
            return "0% compared with yesterday";
        }
        String arrow = diffPercent > 0 ? "↑" : "↓";
        return String.format(Locale.ROOT, "%s %.0f%% compared with yesterday", arrow, Math.abs(diffPercent));
    }

    private void updateDashboardLowerPanels() {
        // 1. INVENTORY ALERTS (lấy từ inventoryItems
        if (dashboardInventoryAlertsContainer != null) {
            dashboardInventoryAlertsContainer.getChildren().clear();

            List<InventoryRecord> alertItems = inventoryItems.stream()
                    .filter(item -> !"In Stock".equals(item.getStatus()))
                    .sorted(java.util.Comparator.comparingDouble(item -> item.quantity))
                    .limit(3)
                    .toList();

            if (alertItems.isEmpty()) {
                Label okLabel = new Label("All cakes are well stocked (> 5 pcs).");
                okLabel.getStyleClass().add("best-seller-caption");
                dashboardInventoryAlertsContainer.getChildren().add(okLabel);
            } else {
                for (InventoryRecord item : alertItems) {
                    boolean isOut = item.quantity <= 0;

                    Label icon = new Label("◉");
                    icon.getStyleClass().add("inventory-alert-icon");

                    Label name = new Label(item.name);
                    name.getStyleClass().add("best-seller-name");

                    Label sub = new Label(isOut
                            ? "Out of stock"
                            : String.format(Locale.ROOT, "Low stock · %.0f %s remaining", item.quantity, item.unit));
                    sub.getStyleClass().add(isOut ? "inventory-danger" : "inventory-warning");

                    VBox info = new VBox(3, name, sub);
                    HBox.setHgrow(info, javafx.scene.layout.Priority.ALWAYS);

                    Label tag = new Label(isOut ? "OUT" : "LOW");
                    tag.getStyleClass().add(isOut ? "inventory-out-tag" : "inventory-low-tag");

                    HBox row = new HBox(10, icon, info, tag);
                    row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    row.getStyleClass().add("inventory-alert-row");
                    dashboardInventoryAlertsContainer.getChildren().add(row);
                }
            }
        }

        // 2. RECENT ORDERS
        if (dashboardRecentOrdersContainer != null) {
            dashboardRecentOrdersContainer.getChildren().clear();

            List<OrderRecord> latest4 = sampleOrders.stream().limit(4).toList();
            for (OrderRecord order : latest4) {
                Label idLbl = new Label(order.id);
                idLbl.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(idLbl, javafx.scene.layout.Priority.ALWAYS);

                Label custLbl = new Label(order.customer);
                custLbl.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(custLbl, javafx.scene.layout.Priority.ALWAYS);

                Label itemsLbl = new Label(order.items);
                itemsLbl.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(itemsLbl, javafx.scene.layout.Priority.ALWAYS);

                Label totalLbl = new Label(order.total);
                totalLbl.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(totalLbl, javafx.scene.layout.Priority.ALWAYS);

                Label statusLbl = new Label(order.status);
                statusLbl.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(statusLbl, javafx.scene.layout.Priority.ALWAYS);
                String statusCss = switch (order.status) {
                    case "PAID" -> "status-delivered";
                    case "CONFIRMED" -> "status-preparing";
                    default -> "status-pending-pill";
                };
                statusLbl.getStyleClass().add(statusCss);

                Label timeLbl = new Label(order.time);
                timeLbl.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(timeLbl, javafx.scene.layout.Priority.ALWAYS);

                HBox row = new HBox(8, idLbl, custLbl, itemsLbl, totalLbl, statusLbl, timeLbl);
                row.getStyleClass().add("orders-table-row");
                dashboardRecentOrdersContainer.getChildren().add(row);
            }
        }
    }


    // ------------------------------------------
    // REVENUE LINE CHART
    // ------------------------------------------




    private void loadRevenueChart() {
        if (revenueChart == null) return;
        revenueChart.getData().clear();
        revenueChart.setTitle(null);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Daily Revenue (₫M)");

        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate startDate = today.minusDays(6); // 6 ngày trước + hôm nay = 7 ngày gần nhất
        java.time.format.DateTimeFormatter labelFmt =
                java.time.format.DateTimeFormatter.ofPattern("dd/MM", Locale.ENGLISH);

        Map<java.time.LocalDate, Double> last7DaysMap = AuthBUS.isCashier()
                ? managementBUS.getRevenueByDateRange(startDate, today)
                : new HashMap<>();

        for (int i = 0; i < 7; i++) {
            java.time.LocalDate date = startDate.plusDays(i);
            double revenueVnd = last7DaysMap.getOrDefault(date, 0.0);
            double revenueMillion = revenueVnd / 1_000_000.0;
            series.getData().add(new XYChart.Data<>(date.format(labelFmt), revenueMillion));
        }

        revenueChart.getData().add(series);
    }




    // ------------------------------------------
    // LIVE PRODUCT SEARCH
    // ------------------------------------------




    private void filterProducts(String keyword) {




        if (productGrid == null || noResultsMessage == null) {
            return;
        }




        String searchText = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);




        int visibleCount = 0;




        for (Node node : productGrid.getChildren()) {




            if (node == noResultsMessage) {
                continue;
            }




            String searchableText = getNodeText(node)
                    .toLowerCase(Locale.ROOT);




            boolean matches = searchText.isEmpty()
                    || searchableText.contains(searchText);




            node.setVisible(matches);
            node.setManaged(matches);




            if (matches) {
                visibleCount++;
            }
        }




        boolean noResults = visibleCount == 0;




        noResultsMessage.setVisible(noResults);
        noResultsMessage.setManaged(noResults);
    }




    // Read every Label inside a product card.
    // This includes product name, code and flavours.




    private String getNodeText(Node node) {




        StringBuilder text = new StringBuilder();




        if (node instanceof Label label) {
            text.append(label.getText()).append(' ');
        }




        if (node instanceof Parent parent) {




            for (Node child : parent.getChildrenUnmodifiable()) {
                text.append(getNodeText(child)).append(' ');
            }
        }




        return text.toString();
    }




    // ------------------------------------------
    // PAGE NAVIGATION
    // ------------------------------------------




    private void hideAllPages() {
        dashboardPage.setVisible(false);
        dashboardPage.setManaged(false);




        productsPage.setVisible(false);
        productsPage.setManaged(false);




        detailPage.setVisible(false);
        detailPage.setManaged(false);




        ordersPage.setVisible(false);
        ordersPage.setManaged(false);




        orderViewPage.setVisible(false);
        orderViewPage.setManaged(false);




        employeesPage.setVisible(false);
        employeesPage.setManaged(false);




        employeeProfilePage.setVisible(false);
        employeeProfilePage.setManaged(false);




        inventoryPage.setVisible(false);
        inventoryPage.setManaged(false);




        customersPage.setVisible(false);
        customersPage.setManaged(false);




        membershipPage.setVisible(false);
        membershipPage.setManaged(false);




        revenuePage.setVisible(false);
        revenuePage.setManaged(false);




        reportsPage.setVisible(false);
        reportsPage.setManaged(false);
    }




    @FXML
    private void showDashboard() {
        hideAllPages();
        dashboardPage.setVisible(true);
        dashboardPage.setManaged(true);
        setActiveNavigation(dashboardButton);
        updateDashboardKpis();
        updateDashboardLowerPanels();
    }




    @FXML
    private void showProducts() {
        hideAllPages();
        productsPage.setVisible(true);
        productsPage.setManaged(true);
        setActiveNavigation(productsButton);
    }




    @FXML
    private void showOrders() {
        hideAllPages();
        ordersPage.setVisible(true);
        ordersPage.setManaged(true);
        ordersPage.setVvalue(0);
        setActiveNavigation(ordersButton);
        refreshOrders();
    }




    private void setActiveNavigation(Button activeButton) {
        dashboardButton.getStyleClass().remove("nav-active");
        productsButton.getStyleClass().remove("nav-active");
        ordersButton.getStyleClass().remove("nav-active");
        employeesButton.getStyleClass().remove("nav-active");
        inventoryButton.getStyleClass().remove("nav-active");
        customersButton.getStyleClass().remove("nav-active");
        membershipButton.getStyleClass().remove("nav-active");
        revenueButton.getStyleClass().remove("nav-active");
        reportsButton.getStyleClass().remove("nav-active");




        if (activeButton != null && !activeButton.getStyleClass().contains("nav-active")) {
            activeButton.getStyleClass().add("nav-active");
        }
    }








    @FXML
    private void showEmployees() {
        hideAllPages();
        employeesPage.setVisible(true);
        employeesPage.setManaged(true);
        employeesPage.setVvalue(0);
        setActiveNavigation(employeesButton);
        refreshEmployees();
    }




    @FXML
    private void backToEmployees() {
        hideAllPages();
        employeesPage.setVisible(true);
        employeesPage.setManaged(true);
        setActiveNavigation(employeesButton);
    }








    @FXML
    private void showInventory() {
        hideAllPages();
        inventoryPage.setVisible(true);
        inventoryPage.setManaged(true);
        inventoryPage.setVvalue(0);
        setActiveNavigation(inventoryButton);
        refreshInventory();
    }




    @FXML
    private void showCustomers() {
        hideAllPages();
        customersPage.setVisible(true);
        customersPage.setManaged(true);
        customersPage.setVvalue(0);
        setActiveNavigation(customersButton);
        refreshCustomers();
    }




    @FXML
    private void showMembership() {
        hideAllPages();
        membershipPage.setVisible(true);
        membershipPage.setManaged(true);
        membershipPage.setVvalue(0);
        setActiveNavigation(membershipButton);
        refreshMembership();
    }




    private void refreshMembership() {
        if (membershipRowsContainer == null) return;
        membershipRowsContainer.getChildren().clear();
        List<CustomerRecord> members = customerRecords.stream()
                .filter(customer -> !"Guest".equalsIgnoreCase(customer.tier))
                .toList();
        membershipMembersValue.setText(String.format(Locale.ROOT, "%02d", members.size()));
        membershipPointsValue.setText(String.format(Locale.ROOT, "%,d",
                members.stream().mapToInt(customer -> customer.points).sum()));
        membershipPremiumValue.setText(String.format(Locale.ROOT, "%02d",
                members.stream().filter(customer ->
                        "Gold".equalsIgnoreCase(customer.tier)
                                || "Diamond".equalsIgnoreCase(customer.tier)
                                || "Diamond".equalsIgnoreCase(customer.tier)).count()));




        for (CustomerRecord customer : members) {
            javafx.scene.layout.GridPane row = new javafx.scene.layout.GridPane();
            row.getStyleClass().add("membership-table-row");
            row.setHgap(8);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            double[] widths = {28, 25, 20, 27};
            for (double width : widths) {
                javafx.scene.layout.ColumnConstraints column = new javafx.scene.layout.ColumnConstraints();
                column.setPercentWidth(width);
                column.setHgrow(javafx.scene.layout.Priority.ALWAYS);
                row.getColumnConstraints().add(column);
            }
            Label name = new Label(customer.name + "  ·  " + customer.id);
            name.getStyleClass().add("membership-member-name");
            Label tier = new Label(customer.tier);
            tier.getStyleClass().addAll("customer-tier-pill", customerTierStyle(customer.tier));
            Label points = new Label(String.format(Locale.ROOT, "%,d pts", customer.points));
            points.getStyleClass().add("membership-points");
            String next;
            if (customer.points >= 1000) {
                next = "Diamond · top tier";
            } else if (customer.points >= 500) {
                next = String.format(Locale.ROOT, "%d pts to Diamond", 1000 - customer.points);
            } else if (customer.points >= 200) {
                next = String.format(Locale.ROOT, "%d pts to Gold", 500 - customer.points);
            } else {
                next = String.format(Locale.ROOT, "%d pts to Silver", 200 - customer.points);
            }
            Label progress = new Label(next);
            progress.getStyleClass().add("membership-next-step");
            row.add(name, 0, 0); row.add(tier, 1, 0); row.add(points, 2, 0); row.add(progress, 3, 0);
            membershipRowsContainer.getChildren().add(row);
        }
    }




    @FXML
    private void showRevenue() {
        hideAllPages();
        revenuePage.setVisible(true);
        revenuePage.setManaged(true);
        revenuePage.setVvalue(0);
        setActiveNavigation(revenueButton);
        renderRevenue();
    }




    @FXML
    private void showReports() {
        hideAllPages();
        reportsPage.setVisible(true);
        reportsPage.setManaged(true);
        reportsPage.setVvalue(0);
        setActiveNavigation(reportsButton);
        generateReport();
    }




    // ------------------------------------------
    // OPEN PRODUCT DETAILS
    // ------------------------------------------




    private void openProduct(
            String code,
            String name,
            String imagePath,
            String description,
            String[] variants,
            int bonusPoints
    ) {




        detailCode.setText(code);
        detailInfoCode.setText(code);
        detailName.setText(name);




        detailCount.setText(
                variants.length + " varieties"
        );




        detailBonus.setText(
                bonusPoints + " points"
        );




        detailDescription.setText(description);




        // Load product image
        URL imageUrl = getClass().getResource(imagePath);




        if (imageUrl != null) {




            detailImage.setImage(
                    new Image(imageUrl.toExternalForm())
            );




        } else {




            detailImage.setImage(null);




            System.err.println(
                    "Cannot find product image: " + imagePath
            );
        }




        // Clear previous variants
        variantsContainer.getChildren().clear();




        // Create variant rows
        for (int i = 0; i < variants.length; i++) {




            Label number = new Label(
                    String.format("%02d", i + 1)
            );




            number.getStyleClass().add(
                    "detail-variant-number"
            );




            Label variantName = new Label(variants[i]);




            variantName.getStyleClass().add(
                    "detail-variant-name"
            );




            variantName.setWrapText(true);




            HBox row = new HBox(
                    14,
                    number,
                    variantName
            );




            row.getStyleClass().add(
                    "detail-variant-row"
            );




            row.setMaxWidth(Double.MAX_VALUE);




            variantsContainer.getChildren().add(row);
        }




        // Switch to Product Details page
        hideAllPages();
        detailPage.setVisible(true);
        detailPage.setManaged(true);
        detailPage.setVvalue(0);
    }












    // ------------------------------------------
    // EMPLOYEES MANAGEMENT — DATA SOURCE: SAMPLE PROVIDER
    // ------------------------------------------




    private void loadSampleEmployees() {
        sampleEmployees.clear();
        sampleEmployees.addAll(dataProvider.employees());
    }




    private void setupEmployeeFilters() {
        if (employeeDepartmentFilter != null) {
            employeeDepartmentFilter.getItems().setAll(
                    "All departments", "Management", "Pâtisserie", "Front of House", "Operations"
            );
            employeeDepartmentFilter.setValue("All departments");
        }
        if (employeeStatusFilter != null) {
            employeeStatusFilter.getItems().setAll(
                    "All statuses", "Not specified"
            );
            employeeStatusFilter.setValue("All statuses");
        }
    }




    private void refreshEmployees() {
        if (employeeRowsContainer == null) return;
        employeeRowsContainer.getChildren().clear();




        String keyword = employeeSearch == null || employeeSearch.getText() == null
                ? "" : employeeSearch.getText().trim().toLowerCase(Locale.ROOT);
        String department = employeeDepartmentFilter == null
                || employeeDepartmentFilter.getValue() == null
                ? "All departments" : employeeDepartmentFilter.getValue();
        String status = employeeStatusFilter == null
                || employeeStatusFilter.getValue() == null
                ? "All statuses" : employeeStatusFilter.getValue();




        int count = 0;
        for (EmployeeRecord employee : sampleEmployees) {
            boolean matchesSearch = keyword.isEmpty()
                    || employee.id.toLowerCase(Locale.ROOT).contains(keyword)
                    || employee.name.toLowerCase(Locale.ROOT).contains(keyword)
                    || employee.role.toLowerCase(Locale.ROOT).contains(keyword);
            boolean matchesDepartment = department.equals("All departments")
                    || employee.department.equals(department);
            boolean matchesStatus = status.equals("All statuses")
                    || employee.status.equals(status);




            if (matchesSearch && matchesDepartment && matchesStatus) {
                employeeRowsContainer.getChildren().add(createEmployeeRow(employee));
                count++;
            }
        }




        if (noEmployeesMessage != null) {
            boolean empty = count == 0;
            noEmployeesMessage.setVisible(empty);
            noEmployeesMessage.setManaged(empty);
        }
        updateEmployeeStatistics();
    }




    private HBox createEmployeeRow(EmployeeRecord employee) {
        Label initials = new Label(employeeInitials(employee.name));
        initials.getStyleClass().add("employee-avatar");




        VBox nameBlock = new VBox(3);
        Label name = new Label(employee.name);
        name.getStyleClass().add("employee-row-name");
        Label email = new Label(employee.email);
        email.getStyleClass().add("employee-row-email");
        nameBlock.getChildren().addAll(name, email);
        nameBlock.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nameBlock, javafx.scene.layout.Priority.ALWAYS);




        HBox identity = new HBox(10, initials, nameBlock);
        identity.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        identity.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(identity, javafx.scene.layout.Priority.ALWAYS);




        Label id = new Label(employee.id);
        id.setMinWidth(105);
        Label department = new Label(employee.department);
        department.setMinWidth(125);
        Label role = new Label(employee.role);
        role.setMinWidth(125);
        Label status = new Label(employee.status);
        status.setMinWidth(95);
        status.getStyleClass().addAll("employee-status", employeeStatusStyle(employee.status));




        Button view = new Button("View");
        view.getStyleClass().add("order-view-button");
        view.setOnAction(event -> showEmployeeProfile(employee));




        HBox row = new HBox(10, identity, id, department, role, status, view);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        row.getStyleClass().add("employee-table-row");
        return row;
    }




    private String employeeInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                .toUpperCase(Locale.ROOT);
    }




    private String employeeStatusStyle(String status) {
        return switch (status) {
            case "Active" -> "employee-status-active";
            case "On Leave" -> "employee-status-leave";
            default -> "employee-status-neutral";
        };
    }




    private void updateEmployeeStatistics() {
        if (employeeTotalValue == null) return;
        employeeTotalValue.setText(String.format("%02d", sampleEmployees.size()));
        employeeActiveValue.setText(String.format("%02d",
                0));
        employeeLeaveValue.setText(String.format("%02d",
                0));
        employeeDepartmentValue.setText(String.format("%02d",
                sampleEmployees.stream().map(e -> e.department).distinct().count()));
    }




    private void showEmployeeProfile(EmployeeRecord employee) {
        selectedEmployee = employee;
        creatingEmployee = false;
        employeeProfileName.setText(employee.name);
        employeeProfileRole.setText(employee.role + " · " + employee.department);
        employeeProfileId.setText(employee.id);
        employeeProfileEmail.setText(employee.email);
        employeeProfilePhone.setText(employee.phone);
        employeeProfileDepartment.setText(employee.department);
        employeeProfilePosition.setText(employee.role);
        employeeProfileStartDate.setText(employee.startDate);
        employeeProfileStatus.setText(employee.status);
        employeeProfileStatus.getStyleClass().removeAll(
                "employee-status-active", "employee-status-leave", "employee-status-inactive"
        );
        employeeProfileStatus.getStyleClass().add(employeeStatusStyle(employee.status));




        if (employeeEditForm != null) {
            employeeEditForm.setVisible(false);
            employeeEditForm.setManaged(false);
        }
        if (editEmployeeButton != null) {
            editEmployeeButton.setVisible(true);
            editEmployeeButton.setManaged(true);
        }




        hideAllPages();
        employeeProfilePage.setVisible(true);
        employeeProfilePage.setManaged(true);
        employeeProfilePage.setVvalue(0);
        setActiveNavigation(employeesButton);
    }




    @FXML
    private void enableEmployeeProfileEdit() {
        if (selectedEmployee == null) return;




        editEmployeeName.setText(selectedEmployee.name);
        editEmployeeEmail.setText(selectedEmployee.email);
        editEmployeePhone.setText(selectedEmployee.phone);
        editEmployeeStartDate.setText(selectedEmployee.startDate);
        editEmployeePosition.setText(selectedEmployee.role);
        editEmployeeDepartment.setValue(selectedEmployee.department);
        editEmployeeStatus.setValue(selectedEmployee.status);
        creatingEmployee = false;
        employeeFormHeading.setText("EDIT EMPLOYEE");
        employeeFormSaveButton.setText("SAVE CHANGES");




        employeeEditForm.setVisible(true);
        employeeEditForm.setManaged(true);
        editEmployeeButton.setVisible(false);
        editEmployeeButton.setManaged(false);
    }




    @FXML
    private void cancelEmployeeProfileEdit() {
        employeeEditForm.setVisible(false);
        employeeEditForm.setManaged(false);




        if (creatingEmployee) {
            creatingEmployee = false;
            selectedEmployee = null;
            backToEmployees();
        } else {
            employeeFormHeading.setText("EDIT EMPLOYEE");
            employeeFormSaveButton.setText("SAVE CHANGES");
            editEmployeeButton.setVisible(true);
            editEmployeeButton.setManaged(true);
        }
    }




    @FXML
    private void saveEmployeeProfile() {
        String name = editEmployeeName.getText() == null ? "" : editEmployeeName.getText().trim();
        String email = editEmployeeEmail.getText() == null ? "" : editEmployeeEmail.getText().trim();
        String phone = editEmployeePhone.getText() == null ? "" : editEmployeePhone.getText().trim();
        String startDate = editEmployeeStartDate.getText() == null ? "" : editEmployeeStartDate.getText().trim();
        String role = editEmployeePosition.getText() == null ? "" : editEmployeePosition.getText().trim();
        String department = editEmployeeDepartment.getValue();
        String status = editEmployeeStatus.getValue();




        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()
                || startDate.isEmpty() || role.isEmpty()
                || department == null || status == null) {
            showEmployeeEditMessage("Please complete all employee fields.");
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showEmployeeEditMessage("Please enter a valid email address.");
            return;
        }




        if (creatingEmployee) {
            String newId = generateNextEmployeeId();
            EmployeeRecord newEmployee = new EmployeeRecord(
                    newId, name, department, role, email, phone, startDate, status
            );
            sampleEmployees.add(newEmployee);
            selectedEmployee = newEmployee;
            creatingEmployee = false;
            showEmployeeProfile(newEmployee);
            refreshEmployees();
            return;
        }




        if (selectedEmployee == null) return;




        selectedEmployee.name = name;
        selectedEmployee.email = email;
        selectedEmployee.phone = phone;
        selectedEmployee.startDate = startDate;
        selectedEmployee.role = role;
        selectedEmployee.department = department;
        selectedEmployee.status = status;




        employeeProfileName.setText(selectedEmployee.name);
        employeeProfileRole.setText(selectedEmployee.role + " · " + selectedEmployee.department);
        employeeProfileEmail.setText(selectedEmployee.email);
        employeeProfilePhone.setText(selectedEmployee.phone);
        employeeProfileDepartment.setText(selectedEmployee.department);
        employeeProfilePosition.setText(selectedEmployee.role);
        employeeProfileStartDate.setText(selectedEmployee.startDate);
        employeeProfileStatus.setText(selectedEmployee.status);
        employeeProfileStatus.getStyleClass().removeAll(
                "employee-status-active", "employee-status-leave", "employee-status-inactive"
        );
        employeeProfileStatus.getStyleClass().add(employeeStatusStyle(selectedEmployee.status));




        cancelEmployeeProfileEdit();
        refreshEmployees();
    }




    private String generateNextEmployeeId() {
        int highest = 0;
        for (EmployeeRecord employee : sampleEmployees) {
            try {
                highest = Math.max(highest, Integer.parseInt(employee.id.replaceAll("\\D", "")));
            } catch (NumberFormatException ignored) {
                // Ignore non-standard sample IDs.
            }
        }
        return String.format(Locale.ROOT, "EMP%03d", highest + 1);
    }




    private void showEmployeeEditMessage(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
        );
        alert.setTitle("Employee Profile");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }




    @FXML
    private void prepareNewEmployee() {
        creatingEmployee = true;
        selectedEmployee = null;




        employeeProfileName.setText("New Employee");
        employeeProfileRole.setText("Complete the form to create a team member");
        employeeProfileId.setText("Assigned after saving");
        employeeProfileEmail.setText("—");
        employeeProfilePhone.setText("—");
        employeeProfileDepartment.setText("—");
        employeeProfilePosition.setText("—");
        employeeProfileStartDate.setText("—");
        employeeProfileStatus.setText("Draft");




        editEmployeeName.clear();
        editEmployeeEmail.clear();
        editEmployeePhone.clear();
        editEmployeeStartDate.clear();
        editEmployeePosition.clear();
        editEmployeeDepartment.setValue(null);
        editEmployeeStatus.setValue("Active");




        employeeFormHeading.setText("ADD NEW EMPLOYEE");
        employeeFormSaveButton.setText("ADD EMPLOYEE");




        employeeEditForm.setVisible(true);
        employeeEditForm.setManaged(true);
        editEmployeeButton.setVisible(false);
        editEmployeeButton.setManaged(false);




        hideAllPages();
        employeeProfilePage.setVisible(true);
        employeeProfilePage.setManaged(true);
        employeeProfilePage.setVvalue(0);
        setActiveNavigation(employeesButton);
    }


    // ------------------------------------------
    // REVENUE ANALYTICS
    // ------------------------------------------




    private void setupRevenuePage() {
    }

    private void renderRevenue() {
        if (revenueBarsContainer == null) return;
        revenueBarsContainer.getChildren().clear();
        if (revenueCategoryContainer != null) revenueCategoryContainer.getChildren().clear();
        if (revenuePaymentContainer != null) revenuePaymentContainer.getChildren().clear();

        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate startDate = today.minusDays(6);
        java.time.format.DateTimeFormatter dayFmt =
                java.time.format.DateTimeFormatter.ofPattern("EEE, dd/MM", Locale.ENGLISH);

        Map<String, String> cakeCategoryMap = new HashMap<>();
        if (AuthBUS.isCashier()) {
            List<Cake> menu = cakeBUS.getMenu();
            if (menu != null) {
                for (Cake c : menu) {
                    cakeCategoryMap.put(c.getName(),
                            (c.getCategory() != null && !c.getCategory().isBlank()) ? c.getCategory() : "Other");
                }
            }
        }

        double[] dailyValues = new double[7];
        double totalRevenue7Days = 0;
        int paidCount7Days = 0;
        double cancelledTotal7Days = 0;
        Map<String, Double> categoryTotals = new HashMap<>();

        if (AuthBUS.isCashier() && !dbOrderByDisplayId.isEmpty()) {
            for (Order o : dbOrderByDisplayId.values()) {
                if (o.getOrderDate() == null) continue;
                java.time.LocalDate oDate = o.getOrderDate().toLocalDate();
                if (oDate.isBefore(startDate) || oDate.isAfter(today)) continue;

                if (o.getStatus() == OrderStatus.PAID) {
                    totalRevenue7Days += o.getTotalAmount();
                    paidCount7Days++;
                    int idx = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, oDate);
                    if (idx >= 0 && idx < 7) {
                        dailyValues[idx] += o.getTotalAmount();
                    }
                    if (o.getDetails() != null) {
                        for (OrderDetail d : o.getDetails()) {
                            String cat = cakeCategoryMap.getOrDefault(d.getCakeName(), "Pastries");
                            double lineVal = d.getQuantity() * d.getUnitPrice();
                            categoryTotals.merge(cat, lineVal, Double::sum);
                        }
                    }
                } else if (o.getStatus() == OrderStatus.CANCELLED) {
                    cancelledTotal7Days += o.getTotalAmount();
                }
            }
        }

        if (revenueTotalValue != null) {
            revenueTotalValue.setText("₫" + String.format(Locale.ROOT, "%,.0f", totalRevenue7Days));
        }
        if (revenueOrdersValue != null) {
            revenueOrdersValue.setText(String.format(Locale.ROOT, "%02d", paidCount7Days));
        }
        if (revenueAverageValue != null) {
            double avg = paidCount7Days > 0 ? totalRevenue7Days / paidCount7Days : 0;
            revenueAverageValue.setText("₫" + String.format(Locale.ROOT, "%,.0f", avg));
        }
        if (revenueRefundValue != null) {
            revenueRefundValue.setText("₫" + String.format(Locale.ROOT, "%,.0f", cancelledTotal7Days));
        }

        double maxVal = 1.0;
        for (double v : dailyValues) {
            if (v > maxVal) maxVal = v;
        }

        for (int i = 0; i < 7; i++) {
            java.time.LocalDate date = startDate.plusDays(i);
            HBox row = new HBox(12);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.getStyleClass().add("revenue-bar-row");

            Label dayLabel = new Label(date.format(dayFmt));
            dayLabel.setMinWidth(105);
            dayLabel.getStyleClass().add("inventory-cell-text");

            ProgressBar bar = new ProgressBar(dailyValues[i] / maxVal);
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.setPrefHeight(12);
            bar.setStyle("-fx-accent: #6B4423; -fx-control-inner-background: #EFE6DA; -fx-background-radius: 6;");
            HBox.setHgrow(bar, javafx.scene.layout.Priority.ALWAYS);

            Label valLabel = new Label("₫" + String.format(Locale.ROOT, "%,.0f", dailyValues[i]));
            valLabel.setMinWidth(105);
            valLabel.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            valLabel.getStyleClass().add("revenue-breakdown-value");

            row.getChildren().addAll(dayLabel, bar, valLabel);
            revenueBarsContainer.getChildren().add(row);
        }

        if (revenueCategoryContainer != null) {
            if (categoryTotals.isEmpty() || totalRevenue7Days <= 0) {
                addRevenueBreakdown(revenueCategoryContainer, new String[][]{{"No paid orders in last 7 days", "0%"}});
            } else {
                var sortedCats = new ArrayList<>(categoryTotals.entrySet());
                sortedCats.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
                String[][] catRows = new String[sortedCats.size()][2];
                for (int i = 0; i < sortedCats.size(); i++) {
                    double pct = (sortedCats.get(i).getValue() / totalRevenue7Days) * 100.0;
                    catRows[i][0] = sortedCats.get(i).getKey();
                    catRows[i][1] = String.format(Locale.ROOT, "%.0f%%", pct);
                }
                addRevenueBreakdown(revenueCategoryContainer, catRows);
            }
        }

        if (revenuePaymentContainer != null) {
            addRevenueBreakdown(revenuePaymentContainer, new String[][]{
                    {"Counter / POS Settlement", "100%"}
            });
        }
    }



    private void addRevenueBreakdown(VBox target, String[][] values) {
        for (String[] value : values) {
            HBox row = new HBox(10);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            Label name = new Label(value[0]);
            name.getStyleClass().add("inventory-cell-text");
            name.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(name, javafx.scene.layout.Priority.ALWAYS);
            Label percent = new Label(value[1]);
            percent.getStyleClass().add("revenue-breakdown-value");
            row.getChildren().addAll(name, percent);
            target.getChildren().add(row);
        }
    }




    @FXML
    private void exportRevenueCsv() {
        StringBuilder csv = new StringBuilder("Day,Revenue (VND million)\n");
        String[] days = {"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"};
        double[] values = {5.2,6.1,5.8,7.5,7.0,9.2,8.3};
        for (int i = 0; i < days.length; i++) {
            csv.append(days[i]).append(',').append(values[i]).append('\n');
        }
        saveCsvFile("LVT_Maison_Revenue.csv", csv.toString());
    }




    // ------------------------------------------
    // REPORT CENTRE — DATA SOURCE: SAMPLE PROVIDER ONLY
    // ------------------------------------------




    private void setupReportsPage() {
        reportTypeChoice.getItems().setAll(
                "Business Summary", "Sales & Orders", "Product Performance", "Inventory Status"
        );
        reportTypeChoice.setValue("Business Summary");
        reportPeriodChoice.getItems().setAll("This week", "This month", "This quarter", "This year");
        reportPeriodChoice.setValue("This month");
        reportPeriodValue.setText("This month");
    }




    @FXML
    private void generateReport() {
        if (reportPreviewRows == null) return;
        reportPreviewRows.getChildren().clear();
        currentReportRows.clear();




        String type = reportTypeChoice == null ? "Business Summary" : reportTypeChoice.getValue();
        String period = reportPeriodChoice == null ? "This month" : reportPeriodChoice.getValue();
        reportPreviewTitle.setText(type + " · " + period);
        reportPeriodValue.setText(period);




        String[][] rows;
        switch (type) {
            case "Sales & Orders" -> rows = new String[][]{
                    {"Total orders","326","298","+9.4%"},
                    {"Completed orders","284","261","+8.8%"},
                    {"Average order value","₫259K","₫247K","+4.9%"},
                    {"Cancelled orders","12","15","-20.0%"}
            };
            case "Product Performance" -> rows = new String[][]{
                    {"Butter Croissant","74 sold","68 sold","+8.8%"},
                    {"Chocolate Cake","62 sold","55 sold","+12.7%"},
                    {"Macaron Box","56 sold","51 sold","+9.8%"},
                    {"Fruit Tart","42 sold","45 sold","-6.7%"}
            };
            case "Inventory Status" -> rows = new String[][]{
                    {"Tracked stock items","8","8","—"},
                    {"In stock","4","5","-1 item"},
                    {"Low stock","3","2","+1 item"},
                    {"Out of stock","1","1","No change"}
            };
            default -> rows = new String[][]{
                    {"Total revenue","₫84.6M","₫78.2M","+8.2%"},
                    {"Total orders","326","298","+9.4%"},
                    {"Average order value","₫259K","₫247K","+4.9%"},
                    {"Refunds","₫1.2M","₫0.9M","+33.3%"}
            };
        }




        for (String[] row : rows) {
            currentReportRows.add(row);
            GridPane line = new GridPane();
            line.getStyleClass().add("report-preview-row");
            line.setHgap(8);
            double[] widths = {38,22,20,20};
            for (double width : widths) {
                javafx.scene.layout.ColumnConstraints column =
                        new javafx.scene.layout.ColumnConstraints();
                column.setPercentWidth(width);
                column.setHgrow(javafx.scene.layout.Priority.ALWAYS);
                line.getColumnConstraints().add(column);
            }
            for (int i = 0; i < row.length; i++) {
                Label cell = new Label(row[i]);
                cell.getStyleClass().add(i == 0 ? "report-metric-name" : "report-metric-value");
                cell.setWrapText(true);
                line.add(cell, i, 0);
            }
            reportPreviewRows.getChildren().add(line);
        }
    }




    @FXML
    private void exportReportCsv() {
        StringBuilder csv = new StringBuilder("Metric,Current,Previous,Change\n");
        for (String[] row : currentReportRows) {
            for (int i = 0; i < row.length; i++) {
                if (i > 0) csv.append(',');
                csv.append('"').append(row[i].replace("\"", "\"\"")).append('"');
            }
            csv.append('\n');
        }
        saveCsvFile("LVT_Maison_Report.csv", csv.toString());
    }




    private void saveCsvFile(String suggestedName, String content) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export LVT Maison Report");
        chooser.setInitialFileName(suggestedName);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV files (*.csv)", "*.csv")
        );
        File file = chooser.showSaveDialog(root.getScene().getWindow());
        if (file == null) return;
        try {
            Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.INFORMATION
            );
            alert.setTitle("Export complete");
            alert.setHeaderText(null);
            alert.setContentText("Your CSV file has been saved successfully.");
            alert.showAndWait();
        } catch (IOException ex) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR
            );
            alert.setTitle("Export failed");
            alert.setHeaderText("Could not save the CSV file.");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }




    // ------------------------------------------
    // CUSTOMER MANAGEMENT — DATA SOURCE: SAMPLE PROVIDER
    // ------------------------------------------




    private void loadSampleCustomers() {
        customerRecords.clear();
        if (AuthBUS.isCashier()) {
            List<Customer> dbCustomers = managementBUS.getAllCustomers();
            if (dbCustomers != null && !dbCustomers.isEmpty()) {
                for (Customer c : dbCustomers) {
                    String tier = c.getLoyaltyPoints() >= 1000 ? "Diamond"
                            : c.getLoyaltyPoints() >= 500 ? "Gold"
                            : c.getLoyaltyPoints() >= 200 ? "Silver" : "Standard";

                    String emailDisplay = (c.getEmail() != null && !c.getEmail().isBlank())
                            ? c.getEmail()
                            : ((c.getUsername() != null && !c.getUsername().isBlank())
                            ? (c.getUsername().contains("@") ? c.getUsername() : c.getUsername().toLowerCase(Locale.ROOT) + "@lvtmaison.com")
                            : "customer@lvtmaison.com");

                    customerRecords.add(new CustomerRecord(
                            String.format(Locale.ROOT, "C%03d", c.getId()),
                            c.getFullName(),
                            emailDisplay,
                            c.getPhone() != null ? c.getPhone() : "—",
                            tier,
                            c.getLoyaltyPoints(),
                            "—"
                    ));
                }
                return;
            }
        }
        customerRecords.addAll(dataProvider.customers());
    }




    private void setupCustomerFilters() {
        customerTierFilter.getItems().setAll(
                "All membership tiers", "Standard", "Silver", "Gold", "Diamond", "Guest"
        );
        customerTierFilter.setValue("All membership tiers");
        customerTypeFilter.getItems().setAll("All customers", "Members only", "Guests only");
        customerTypeFilter.setValue("All customers");
    }




    private void refreshCustomers() {
        if (customerRowsContainer == null) return;
        customerRowsContainer.getChildren().clear();




        String keyword = customerSearch == null || customerSearch.getText() == null
                ? "" : customerSearch.getText().trim().toLowerCase(Locale.ROOT);
        String tier = customerTierFilter == null || customerTierFilter.getValue() == null
                ? "All membership tiers" : customerTierFilter.getValue();
        String type = customerTypeFilter == null || customerTypeFilter.getValue() == null
                ? "All customers" : customerTypeFilter.getValue();




        int visibleCount = 0;
        for (CustomerRecord customer : customerRecords) {
            boolean searchMatch = keyword.isEmpty()
                    || customer.id.toLowerCase(Locale.ROOT).contains(keyword)
                    || customer.name.toLowerCase(Locale.ROOT).contains(keyword)
                    || customer.email.toLowerCase(Locale.ROOT).contains(keyword)
                    || customer.phone.toLowerCase(Locale.ROOT).contains(keyword);
            boolean tierMatch = tier.equals("All membership tiers") || customer.tier.equals(tier);
            boolean typeMatch = type.equals("All customers")
                    || (type.equals("Members only") && !customer.tier.equals("Guest"))
                    || (type.equals("Guests only") && customer.tier.equals("Guest"));




            if (searchMatch && tierMatch && typeMatch) {
                customerRowsContainer.getChildren().add(createCustomerRow(customer));
                visibleCount++;
            }
        }




        boolean empty = visibleCount == 0;
        noCustomersMessage.setVisible(empty);
        noCustomersMessage.setManaged(empty);
        updateCustomerStatistics();
        refreshMembership();
    }




    private javafx.scene.layout.GridPane createCustomerRow(CustomerRecord customer) {
        javafx.scene.layout.GridPane row = new javafx.scene.layout.GridPane();
        row.getStyleClass().add("inventory-table-row");
        row.setHgap(8);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);




        double[] widths = {23, 24, 15, 12, 13, 13};
        for (double width : widths) {
            javafx.scene.layout.ColumnConstraints column =
                    new javafx.scene.layout.ColumnConstraints();
            column.setPercentWidth(width);
            column.setHgrow(javafx.scene.layout.Priority.ALWAYS);
            column.setFillWidth(true);
            row.getColumnConstraints().add(column);
        }




        VBox identity = new VBox(3);
        Label name = new Label(customer.name);
        name.getStyleClass().add("inventory-row-name");
        Label id = new Label(customer.id);
        id.getStyleClass().add("inventory-row-code");
        identity.getChildren().addAll(name, id);




        VBox contact = new VBox(3);
        Label email = new Label(customer.email);
        email.getStyleClass().add("inventory-cell-text");
        Label phone = new Label(customer.phone);
        phone.getStyleClass().add("inventory-row-code");
        contact.getChildren().addAll(email, phone);




        Label tier = new Label(customer.tier);
        tier.getStyleClass().addAll("customer-tier-pill", customerTierStyle(customer.tier));
        tier.setWrapText(true);
        Label points = customerCell(String.format(Locale.ROOT, "%,d pts", customer.points));
        Label visit = customerCell(customer.lastVisit);
        Button view = new Button("View");
        view.getStyleClass().add("order-view-button");
        view.setMaxWidth(Double.MAX_VALUE);
        view.setOnAction(event -> showCustomerDetails(customer));




        row.add(identity, 0, 0);
        row.add(contact, 1, 0);
        row.add(tier, 2, 0);
        row.add(points, 3, 0);
        row.add(visit, 4, 0);
        row.add(view, 5, 0);
        return row;
    }




    private Label customerCell(String value) {
        Label label = new Label(value);
        label.getStyleClass().add("inventory-cell-text");
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }




    private String customerTierStyle(String tier) {
        return switch (tier) {
            case "Diamond" -> "customer-tier-vip";
            case "Gold" -> "customer-tier-gold";
            case "Silver" -> "customer-tier-silver";
            case "Standard" -> "customer-tier-member";
            default -> "customer-tier-guest";
        };
    }




    private void updateCustomerStatistics() {
        customersTotalValue.setText(String.format(Locale.ROOT, "%02d", customerRecords.size()));
        customersMemberValue.setText(String.format(Locale.ROOT, "%02d",
                customerRecords.stream().filter(c -> !c.tier.equals("Guest")).count()));
        customersPointsValue.setText(String.format(Locale.ROOT, "%,d",
                customerRecords.stream().mapToInt(c -> c.points).sum()));
        customersVipValue.setText(String.format(Locale.ROOT, "%02d",
                customerRecords.stream().filter(c -> c.tier.equals("Diamond")).count()));
    }




    private void showCustomerDetails(CustomerRecord customer) {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog =
                createCustomerDialog("Customer Profile",
                        "A closer look at this Maison customer.");
        VBox details = new VBox(11);
        details.getStyleClass().add("customer-dialog-content");




        Label name = new Label(customer.name);
        name.getStyleClass().add("inventory-dialog-title");
        Label id = new Label(customer.id + "  ·  " + customer.tier);
        id.getStyleClass().add("inventory-dialog-eyebrow");
        details.getChildren().addAll(
                name, id,
                customerDetailLine("EMAIL ADDRESS", customer.email),
                customerDetailLine("PHONE NUMBER", customer.phone),
                customerDetailLine("LOYALTY POINTS", String.format(Locale.ROOT, "%,d points", customer.points)),
                customerDetailLine("LAST VISIT", customer.lastVisit)
        );
        details.getChildren().add(customerDetailLine("CURRENT TIER BENEFIT", membershipBenefit(customer.tier)));
        dialog.getDialogPane().setContent(details);
        dialog.getDialogPane().getButtonTypes().setAll(javafx.scene.control.ButtonType.CLOSE);
        styleCustomerDialogButtons(dialog);
        dialog.showAndWait();
    }




    private VBox customerDetailLine(String labelText, String valueText) {
        Label label = new Label(labelText);
        label.getStyleClass().add("inventory-dialog-label");
        Label value = new Label(valueText);
        value.getStyleClass().add("customer-detail-value");
        VBox line = new VBox(4, label, value);
        line.getStyleClass().add("customer-detail-line");
        return line;
    }




    private String membershipBenefit(String tier) {
        return switch (tier) {
            case "Silver" -> "5% discount · points multiplier ×1.1";
            case "Gold" -> "10% discount · points multiplier ×1.2";
            case "Diamond" -> "15% discount · points multiplier ×1.5";
            case "Standard" -> "0% discount · points multiplier ×1.0";
            default -> "No membership card · no member discount";
        };
    }




    @FXML
    private void prepareNewCustomer() {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog =
                createCustomerDialog("Add Customer", "Create a new customer profile for LVT Maison.");




        javafx.scene.control.TextField name = customerInput("Full name");
        javafx.scene.control.TextField email = customerInput("Email address");
        javafx.scene.control.TextField phone = customerInput("Phone number");
        javafx.scene.control.ComboBox<String> tier = new javafx.scene.control.ComboBox<>();
        tier.getItems().setAll("Standard", "Silver", "Gold", "Diamond", "Guest");
        tier.setValue("Standard");
        tier.getStyleClass().add("inventory-dialog-field");
        tier.setMaxWidth(Double.MAX_VALUE);




        VBox fields = new VBox(11,
                customerFormField("FULL NAME", name),
                customerFormField("EMAIL ADDRESS", email),
                customerFormField("PHONE NUMBER", phone),
                customerFormField("MEMBERSHIP TIER", tier)
        );
        fields.getStyleClass().add("customer-dialog-content");
        dialog.getDialogPane().setContent(fields);




        javafx.scene.control.ButtonType addType = new javafx.scene.control.ButtonType(
                "ADD CUSTOMER", javafx.scene.control.ButtonBar.ButtonData.OK_DONE
        );
        dialog.getDialogPane().getButtonTypes().setAll(
                javafx.scene.control.ButtonType.CANCEL, addType
        );
        styleCustomerDialogButtons(dialog);




        dialog.showAndWait().filter(response -> response == addType).ifPresent(response -> {
            String cleanName = name.getText() == null ? "" : name.getText().trim();
            String cleanEmail = email.getText() == null ? "" : email.getText().trim();
            String cleanPhone = phone.getText() == null ? "" : phone.getText().trim();




            if (cleanName.isEmpty() || cleanEmail.isEmpty() || cleanPhone.isEmpty()) {
                showInventoryMessage("Please complete all customer fields.");
                return;
            }
            if (!cleanEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                showInventoryMessage("Please enter a valid email address.");
                return;
            }
            int highest = 0;
            for (CustomerRecord existing : customerRecords) {
                try {
                    highest = Math.max(highest,
                            Integer.parseInt(existing.id.replaceAll("\\D", "")));
                } catch (NumberFormatException ignored) {
                    // Ignore non-standard customer IDs.
                }
            }
            String id = String.format(Locale.ROOT, "CUS%03d", highest + 1);
            customerRecords.add(new CustomerRecord(
                    id, cleanName, cleanEmail, cleanPhone, tier.getValue(), 0, "—"
            ));
            refreshCustomers();
        });
    }




    private javafx.scene.control.TextField customerInput(String prompt) {
        javafx.scene.control.TextField field = new javafx.scene.control.TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("inventory-dialog-field");
        return field;
    }




    private VBox customerFormField(String labelText, javafx.scene.Node input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("inventory-dialog-label");
        return new VBox(6, label, input);
    }




    private javafx.scene.control.Dialog<javafx.scene.control.ButtonType> createCustomerDialog(
            String title, String subtitle) {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog =
                new javafx.scene.control.Dialog<>();
        dialog.setTitle(title);
        dialog.initOwner(root.getScene().getWindow());
        dialog.setResizable(false);
        javafx.scene.control.DialogPane pane = dialog.getDialogPane();
        pane.getStyleClass().add("inventory-dialog");
        pane.getStylesheets().add(
                getClass().getResource("manager-dashboard.css").toExternalForm()
        );
        VBox heading = new VBox(5);
        Label eyebrow = new Label("LVT MAISON  /  CUSTOMERS");
        eyebrow.getStyleClass().add("inventory-dialog-eyebrow");
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("inventory-dialog-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("inventory-dialog-subtitle");
        heading.getChildren().addAll(eyebrow, titleLabel, subtitleLabel);
        pane.setHeader(heading);
        pane.setGraphic(null);
        return dialog;
    }




    private void styleCustomerDialogButtons(
            javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog) {
        for (javafx.scene.control.ButtonType type : dialog.getDialogPane().getButtonTypes()) {
            javafx.scene.control.Button button =
                    (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(type);
            button.getStyleClass().add(type == javafx.scene.control.ButtonType.CANCEL
                    || type == javafx.scene.control.ButtonType.CLOSE
                    ? "inventory-dialog-cancel" : "inventory-dialog-primary");
        }
    }




    // ------------------------------------------
    // INVENTORY MANAGEMENT
    // ------------------------------------------




    private void loadSampleInventory() {
        inventoryItems.clear();
        if (AuthBUS.isCashier()) {
            List<Cake> dbCakes = cakeBUS.getMenu();
            if (dbCakes != null && !dbCakes.isEmpty()) {
                for (Cake c : dbCakes) {
                    inventoryItems.add(new InventoryRecord(
                            String.format(Locale.ROOT, "CAKE-%03d", c.getId()),
                            c.getName(),
                            c.getCategory() != null && !c.getCategory().isBlank() ? c.getCategory() : "Pastries",
                            c.getStock(),
                            "pcs",
                            5
                    ));
                }
                return;
            }
        }
        inventoryItems.addAll(dataProvider.inventory());
    }
    private void setupInventoryFilters() {
        List<String> categories = new ArrayList<>();
        categories.add("All categories");
        for (InventoryRecord item : inventoryItems) {
            if (item.category != null && !categories.contains(item.category)) {
                categories.add(item.category);
            }
        }
        inventoryCategoryFilter.getItems().setAll(categories);
        inventoryCategoryFilter.setValue("All categories");


        inventoryStatusFilter.getItems().setAll(
                "All stock levels", "In Stock", "Low Stock", "Out of Stock"
        );
        inventoryStatusFilter.setValue("All stock levels");
    }




    private void refreshInventory() {
        if (inventoryRowsContainer == null) return;
        inventoryRowsContainer.getChildren().clear();




        String keyword = inventorySearch == null || inventorySearch.getText() == null
                ? "" : inventorySearch.getText().trim().toLowerCase(Locale.ROOT);
        String category = inventoryCategoryFilter == null || inventoryCategoryFilter.getValue() == null
                ? "All categories" : inventoryCategoryFilter.getValue();
        String status = inventoryStatusFilter == null || inventoryStatusFilter.getValue() == null
                ? "All stock levels" : inventoryStatusFilter.getValue();




        int count = 0;
        for (InventoryRecord item : inventoryItems) {
            boolean matchesSearch = keyword.isEmpty()
                    || item.code.toLowerCase(Locale.ROOT).contains(keyword)
                    || item.name.toLowerCase(Locale.ROOT).contains(keyword);
            boolean matchesCategory = category.equals("All categories")
                    || item.category.equals(category);
            boolean matchesStatus = status.equals("All stock levels")
                    || item.getStatus().equals(status);




            if (matchesSearch && matchesCategory && matchesStatus) {
                inventoryRowsContainer.getChildren().add(createInventoryRow(item));
                count++;
            }
        }




        if (noInventoryMessage != null) {
            boolean empty = count == 0;
            noInventoryMessage.setVisible(empty);
            noInventoryMessage.setManaged(empty);
        }
        updateInventoryStatistics();
    }




    private javafx.scene.layout.GridPane createInventoryRow(InventoryRecord item) {
        javafx.scene.layout.GridPane row = new javafx.scene.layout.GridPane();
        row.getStyleClass().add("inventory-table-row");
        row.setHgap(8);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);




        double[] widths = {27, 18, 11, 8, 13, 13, 10};
        for (double width : widths) {
            javafx.scene.layout.ColumnConstraints column =
                    new javafx.scene.layout.ColumnConstraints();
            column.setPercentWidth(width);
            column.setHgrow(javafx.scene.layout.Priority.ALWAYS);
            column.setFillWidth(true);
            row.getColumnConstraints().add(column);
        }




        VBox itemInfo = new VBox(3);
        Label name = new Label(item.name);
        name.getStyleClass().add("inventory-row-name");
        name.setWrapText(true);
        Label code = new Label(item.code);
        code.getStyleClass().add("inventory-row-code");
        itemInfo.getChildren().addAll(name, code);
        itemInfo.setMinWidth(0);
        itemInfo.setMaxWidth(Double.MAX_VALUE);




        Label category = inventoryCell(item.category);
        Label quantity = inventoryCell(formatInventoryQuantity(item.quantity));
        Label unit = inventoryCell(item.unit);
        Label reorder = inventoryCell(formatInventoryQuantity(item.reorderLevel));




        Label status = new Label(item.getStatus());
        status.getStyleClass().addAll("inventory-status", inventoryStatusStyle(item.getStatus()));
        status.setWrapText(true);
        status.setMaxWidth(Double.MAX_VALUE);




        Button update = new Button("Adjust");
        update.getStyleClass().add("order-view-button");
        update.setMaxWidth(Double.MAX_VALUE);
        update.setOnAction(event -> adjustInventoryQuantity(item));




        row.add(itemInfo, 0, 0);
        row.add(category, 1, 0);
        row.add(quantity, 2, 0);
        row.add(unit, 3, 0);
        row.add(reorder, 4, 0);
        row.add(status, 5, 0);
        row.add(update, 6, 0);
        return row;
    }




    private Label inventoryCell(String value) {
        Label label = new Label(value);
        label.getStyleClass().add("inventory-cell-text");
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }




    private String formatInventoryQuantity(double value) {
        if (value == Math.rint(value)) return String.format(Locale.ROOT, "%.0f", value);
        return String.format(Locale.ROOT, "%.1f", value);
    }




    private String inventoryStatusStyle(String status) {
        return switch (status) {
            case "In Stock" -> "inventory-status-good";
            case "Low Stock" -> "inventory-status-low";
            default -> "inventory-status-out";
        };
    }




    private void updateInventoryStatistics() {
        inventoryTotalValue.setText(String.format("%02d", inventoryItems.size()));
        inventoryLowValue.setText(String.format("%02d",
                inventoryItems.stream().filter(i -> i.getStatus().equals("Low Stock")).count()));
        inventoryOutValue.setText(String.format("%02d",
                inventoryItems.stream().filter(i -> i.getStatus().equals("Out of Stock")).count()));
        inventoryCategoryValue.setText(String.format("%02d",
                inventoryItems.stream().map(i -> i.category).distinct().count()));
    }




    private void adjustInventoryQuantity(InventoryRecord item) {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog =
                createInventoryDialog("Adjust Stock", "Update the available quantity for this ingredient.");




        javafx.scene.control.TextField quantityField =
                new javafx.scene.control.TextField(formatInventoryQuantity(item.quantity));
        quantityField.setPromptText("Enter quantity");
        quantityField.getStyleClass().add("inventory-dialog-field");




        javafx.scene.control.Label itemName = new javafx.scene.control.Label(item.name);
        itemName.getStyleClass().add("inventory-dialog-item-name");




        javafx.scene.control.Label unitLabel =
                new javafx.scene.control.Label("New quantity  ·  Unit: " + item.unit);
        unitLabel.getStyleClass().add("inventory-dialog-label");




        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(
                9, itemName, unitLabel, quantityField
        );
        content.getStyleClass().add("inventory-dialog-content");
        dialog.getDialogPane().setContent(content);




        javafx.scene.control.ButtonType saveType = new javafx.scene.control.ButtonType(
                "SAVE CHANGES", javafx.scene.control.ButtonBar.ButtonData.OK_DONE
        );
        dialog.getDialogPane().getButtonTypes().setAll(
                javafx.scene.control.ButtonType.CANCEL, saveType
        );
        styleInventoryDialogButtons(dialog);




        dialog.showAndWait().filter(response -> response == saveType).ifPresent(response -> {
            try {
                double newQuantity = Double.parseDouble(quantityField.getText().trim());
                if (newQuantity < 0 || !Double.isFinite(newQuantity)) {
                    showInventoryMessage("Quantity must be zero or greater.");
                    return;
                }

                // Save to PostgreSQL via CakeBUS (3-Tier MVC)
                if (AuthBUS.isCashier() && item.code != null && item.code.startsWith("CAKE-")) {
                    int cakeId = Integer.parseInt(item.code.replace("CAKE-", "").trim());
                    boolean saved = cakeBUS.updateStock(cakeId, (int) Math.round(newQuantity));
                    if (!saved) {
                        showInventoryMessage("Could not update stock in database.");
                        return;
                    }
                }

                item.quantity = newQuantity;
                refreshInventory();
                updateDashboardLowerPanels();
            } catch (NumberFormatException ex) {
                showInventoryMessage("Please enter a valid number.");
            }
        });
    }




    @FXML
    private void prepareNewStockItem() {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog =
                createInventoryDialog("Add Stock Item", "Add a new ingredient or supply to your stock directory.");




        javafx.scene.control.TextField nameField = new javafx.scene.control.TextField();
        nameField.setPromptText("e.g. Almond Flour");
        nameField.getStyleClass().add("inventory-dialog-field");




        javafx.scene.control.ComboBox<String> categoryField =
                new javafx.scene.control.ComboBox<>();
        categoryField.getItems().setAll(
                "Flour & Grains", "Dairy", "Dairy & Eggs", "Chocolate",
                "Sweeteners", "Flavourings", "Fresh Produce", "Other Supplies"
        );
        categoryField.setValue("Other Supplies");
        categoryField.getStyleClass().add("inventory-dialog-field");
        categoryField.setMaxWidth(Double.MAX_VALUE);




        javafx.scene.control.TextField quantityField = new javafx.scene.control.TextField("0");
        quantityField.setPromptText("Opening quantity");
        quantityField.getStyleClass().add("inventory-dialog-field");




        javafx.scene.control.TextField unitField = new javafx.scene.control.TextField("units");
        unitField.setPromptText("kg, L, pcs...");
        unitField.getStyleClass().add("inventory-dialog-field");




        javafx.scene.control.TextField reorderField = new javafx.scene.control.TextField("1");
        reorderField.setPromptText("Minimum stock level");
        reorderField.getStyleClass().add("inventory-dialog-field");




        javafx.scene.layout.GridPane fields = new javafx.scene.layout.GridPane();
        fields.setHgap(12);
        fields.setVgap(11);
        fields.add(inventoryDialogField("ITEM NAME", nameField), 0, 0, 2, 1);
        fields.add(inventoryDialogField("CATEGORY", categoryField), 0, 1);
        fields.add(inventoryDialogField("UNIT", unitField), 1, 1);
        fields.add(inventoryDialogField("OPENING QUANTITY", quantityField), 0, 2);
        fields.add(inventoryDialogField("REORDER LEVEL", reorderField), 1, 2);
        javafx.scene.layout.ColumnConstraints leftColumn =
                new javafx.scene.layout.ColumnConstraints();
        leftColumn.setPercentWidth(50);
        leftColumn.setHgrow(javafx.scene.layout.Priority.ALWAYS);
        javafx.scene.layout.ColumnConstraints rightColumn =
                new javafx.scene.layout.ColumnConstraints();
        rightColumn.setPercentWidth(50);
        rightColumn.setHgrow(javafx.scene.layout.Priority.ALWAYS);
        fields.getColumnConstraints().setAll(leftColumn, rightColumn);




        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(13);
        content.getStyleClass().add("inventory-dialog-content");
        content.getChildren().add(fields);
        dialog.getDialogPane().setContent(content);




        javafx.scene.control.ButtonType addType = new javafx.scene.control.ButtonType(
                "ADD ITEM", javafx.scene.control.ButtonBar.ButtonData.OK_DONE
        );
        dialog.getDialogPane().getButtonTypes().setAll(
                javafx.scene.control.ButtonType.CANCEL, addType
        );
        styleInventoryDialogButtons(dialog);




        dialog.showAndWait().filter(response -> response == addType).ifPresent(response -> {
            String cleanName = nameField.getText() == null ? "" : nameField.getText().trim();
            String unit = unitField.getText() == null ? "" : unitField.getText().trim();
            if (cleanName.isEmpty() || unit.isEmpty()) {
                showInventoryMessage("Please complete the item name and unit.");
                return;
            }




            try {
                double quantity = Double.parseDouble(quantityField.getText().trim());
                double reorder = Double.parseDouble(reorderField.getText().trim());
                if (quantity < 0 || reorder < 0
                        || !Double.isFinite(quantity) || !Double.isFinite(reorder)) {
                    showInventoryMessage("Quantity and reorder level must be zero or greater.");
                    return;
                }




                int highestCode = 0;
                for (InventoryRecord existing : inventoryItems) {
                    try {
                        highestCode = Math.max(highestCode,
                                Integer.parseInt(existing.code.replaceAll("\\D", "")));
                    } catch (NumberFormatException ignored) {
                        // Ignore non-standard sample item codes.
                    }
                }
                String newCode = String.format(Locale.ROOT, "ING%03d", highestCode + 1);
                inventoryItems.add(new InventoryRecord(
                        newCode, cleanName, categoryField.getValue(),
                        quantity, unit, reorder
                ));
                setupInventoryFiltersWithOther();
                refreshInventory();
            } catch (NumberFormatException ex) {
                showInventoryMessage("Please enter valid numeric quantities.");
            }
        });
    }




    private javafx.scene.control.Dialog<javafx.scene.control.ButtonType> createInventoryDialog(
            String title, String subtitle) {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog =
                new javafx.scene.control.Dialog<>();
        dialog.setTitle(title);
        dialog.initOwner(root.getScene().getWindow());
        dialog.setResizable(false);




        javafx.scene.control.DialogPane pane = dialog.getDialogPane();
        pane.getStyleClass().add("inventory-dialog");
        pane.getStylesheets().add(
                getClass().getResource("manager-dashboard.css").toExternalForm()
        );




        javafx.scene.layout.VBox heading = new javafx.scene.layout.VBox(5);
        javafx.scene.control.Label eyebrow = new javafx.scene.control.Label("LVT MAISON  /  INVENTORY");
        eyebrow.getStyleClass().add("inventory-dialog-eyebrow");
        javafx.scene.control.Label titleLabel = new javafx.scene.control.Label(title);
        titleLabel.getStyleClass().add("inventory-dialog-title");
        javafx.scene.control.Label subtitleLabel = new javafx.scene.control.Label(subtitle);
        subtitleLabel.getStyleClass().add("inventory-dialog-subtitle");
        heading.getChildren().addAll(eyebrow, titleLabel, subtitleLabel);
        pane.setHeader(heading);
        pane.setGraphic(null);
        return dialog;
    }




    private javafx.scene.layout.VBox inventoryDialogField(
            String labelText, javafx.scene.Node input) {
        javafx.scene.control.Label label = new javafx.scene.control.Label(labelText);
        label.getStyleClass().add("inventory-dialog-label");
        javafx.scene.layout.VBox field = new javafx.scene.layout.VBox(6, label, input);
        field.getStyleClass().add("inventory-dialog-field-group");
        return field;
    }




    private void styleInventoryDialogButtons(
            javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog) {
        javafx.scene.control.Button cancel =
                (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(
                        javafx.scene.control.ButtonType.CANCEL
                );
        cancel.getStyleClass().add("inventory-dialog-cancel");




        for (javafx.scene.control.ButtonType type : dialog.getDialogPane().getButtonTypes()) {
            if (type != javafx.scene.control.ButtonType.CANCEL) {
                javafx.scene.control.Button button =
                        (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(type);
                button.getStyleClass().add("inventory-dialog-primary");
            }
        }
    }




    private void setupInventoryFiltersWithOther() {
        if (!inventoryCategoryFilter.getItems().contains("Other Supplies")) {
            inventoryCategoryFilter.getItems().add("Other Supplies");
        }
    }




    private void showInventoryMessage(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
        );
        alert.setTitle("Inventory");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }




    // ------------------------------------------
    // ORDERS MANAGEMENT — DATA SOURCE: SAMPLE PROVIDER
    // ------------------------------------------












    private void loadSampleOrders() {
        sampleOrders.clear();
        dbOrderByDisplayId.clear();


        if (AuthBUS.isCashier()) {
            List<Order> dbOrders = orderBUS.getAllOrdersForCashier();
            if (dbOrders != null && !dbOrders.isEmpty()) {
                Map<Integer, String> customerNames = new HashMap<>();
                for (Customer c : managementBUS.getAllCustomers()) {
                    customerNames.put(c.getId(), c.getFullName());
                }
                java.time.format.DateTimeFormatter dateFmt = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
                java.time.format.DateTimeFormatter timeFmt = java.time.format.DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);


                for (Order o : dbOrders) {
                    String displayId = String.format(Locale.ROOT, "#%d", o.getId());
                    dbOrderByDisplayId.put(displayId, o);
                    String custName = customerNames.getOrDefault(o.getCustomerId(), "Customer #" + o.getCustomerId());
                    String dateStr = o.getOrderDate() != null ? o.getOrderDate().format(dateFmt) : "—";
                    String timeStr = o.getOrderDate() != null ? o.getOrderDate().format(timeFmt) : "—";
                    int totalUnits = o.getDetails() == null ? 0
                            : o.getDetails().stream().mapToInt(OrderDetail::getQuantity).sum();
                    String totalStr = "₫" + String.format(Locale.ROOT, "%,.0f", o.getTotalAmount());
                    String statusStr = o.getStatus() != null ? o.getStatus().name() : "PENDING";


                    sampleOrders.add(new OrderRecord(
                            displayId, custName, dateStr, totalUnits + " units",
                            totalStr, timeStr, statusStr,
                            "Customer #" + o.getCustomerId()
                                    + (o.getCashierId() != null ? " · Cashier #" + o.getCashierId() : "")
                    ));
                }
                return;
            }
        }


        for (OrderRecord order : dataProvider.orders()) {
            order.status = normalizeOrderStatus(order.status);
            sampleOrders.add(order);
        }
    }




    private String normalizeOrderStatus(String status) {
        if (status == null) return "PENDING";
        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            // Compatibility for older illustrative records only.
            case "NEW" -> "PENDING";
            case "BAKING" -> "CONFIRMED";
            case "COMPLETED" -> "PAID";
            case "CANCELLED", "CANCELED" -> "CANCELLED";
            // READY has no equivalent in OrderStatus; do not invent a Logic state.
            case "READY" -> "—";
            case "PENDING" -> "PENDING";
            case "CONFIRMED" -> "CONFIRMED";
            case "PAID" -> "PAID";
            default -> "—";
        };
    }




    private boolean isLogicOrderStatus(String status) {
        return "PENDING".equals(status) || "CONFIRMED".equals(status)
                || "PAID".equals(status) || "CANCELLED".equals(status);
    }




    private void refreshOrders() {
        if (orderRowsContainer == null) return;




        orderRowsContainer.getChildren().clear();
        String keyword = orderSearch == null || orderSearch.getText() == null
                ? "" : orderSearch.getText().trim().toLowerCase(Locale.ROOT);




        int visibleCount = 0;
        for (OrderRecord order : sampleOrders) {
            boolean matchesSearch = keyword.isEmpty()
                    || order.id.toLowerCase(Locale.ROOT).contains(keyword)
                    || order.customer.toLowerCase(Locale.ROOT).contains(keyword);
            boolean matchesStatus = "All".equals(selectedOrderFilter)
                    || order.status.equals(selectedOrderFilter);




            if (matchesSearch && matchesStatus) {
                orderRowsContainer.getChildren().add(createOrderRow(order));
                visibleCount++;
            }
        }




        if (noOrdersMessage != null) {
            boolean empty = visibleCount == 0;
            noOrdersMessage.setVisible(empty);
            noOrdersMessage.setManaged(empty);
        }




        updateOrderStatistics();
    }




    private HBox createOrderRow(OrderRecord order) {
        Label id = new Label(order.id);
        id.setMinWidth(95);
        id.getStyleClass().add("order-row-id");




        Label customer = new Label(order.customer);
        customer.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(customer, javafx.scene.layout.Priority.ALWAYS);




        Label date = new Label(order.date);
        date.setMinWidth(105);




        Label items = new Label(order.items);
        items.setMinWidth(65);




        Label total = new Label(order.total);
        total.setMinWidth(105);
        total.getStyleClass().add("order-row-total");




        Label status = new Label(order.status);
        status.setMinWidth(125);
        status.getStyleClass().add("order-status");
        status.getStyleClass().add(statusStyleClass(order.status));




        Button viewButton = new Button("View");
        viewButton.getStyleClass().add("order-view-button");
        viewButton.setOnAction(event -> showOrderDetails(order));




        HBox row = new HBox(8, id, customer, date, items, total, status, viewButton);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        row.getStyleClass().add("orders-directory-row");
        return row;
    }




    private String statusStyleClass(String status) {
        return switch (status) {
            case "PENDING" -> "order-status-pending";
            case "CONFIRMED" -> "order-status-confirmed";
            case "PAID" -> "order-status-paid";
            case "CANCELLED" -> "order-status-cancelled";
            default -> "order-status-unmapped";
        };
    }




    private void updateOrderStatistics() {
        if (totalOrdersValue == null) return;
        totalOrdersValue.setText(String.format("%02d", sampleOrders.size()));
        pendingOrdersValue.setText(String.format("%02d",
                sampleOrders.stream().filter(o -> "PENDING".equals(o.status)).count()));
        preparingOrdersValue.setText(String.format("%02d",
                sampleOrders.stream().filter(o -> "CONFIRMED".equals(o.status)).count()));
        deliveredOrdersValue.setText(String.format("%02d",
                sampleOrders.stream().filter(o -> "PAID".equals(o.status)).count()));
    }




    private void showOrderDetails(OrderRecord order) {
        selectedOrder = order;




        orderDetailTitle.setText(order.id);
        orderDetailCustomer.setText(order.customer);
        orderDetailDate.setText(order.date + " · " + order.time);
        orderDetailTotal.setText(order.total);
        orderDetailNote.setText(order.note);
        orderDetailPayment.setText("Not specified in assignment");
        orderStatusChoice.setValue(isLogicOrderStatus(order.status) ? order.status : null);
        updateOrderDetailStatusStyle(order.status);
        buildOrderItems(order);
        buildOrderTimeline(order.status);




        hideAllPages();
        orderViewPage.setVisible(true);
        orderViewPage.setManaged(true);
        orderViewPage.setVvalue(0);
        setActiveNavigation(ordersButton);
    }




    private void updateOrderDetailStatusStyle(String status) {
        orderDetailStatus.setText(status);
        orderDetailStatus.getStyleClass().removeAll(
                "order-status-pending", "order-status-confirmed",
                "order-status-paid", "order-status-cancelled", "order-status-unmapped"
        );
        orderDetailStatus.getStyleClass().add(statusStyleClass(status));
    }




    private void buildOrderItems(OrderRecord order) {
        orderItemsContainer.getChildren().clear();
        Order dbOrder = dbOrderByDisplayId.get(order.id);
        if (dbOrder != null && dbOrder.getDetails() != null && !dbOrder.getDetails().isEmpty()) {
            for (OrderDetail d : dbOrder.getDetails()) {
                VBox item = new VBox(3);
                Label name = new Label(d.getCakeName());
                name.getStyleClass().add("order-item-name");
                double lineTotal = d.getQuantity() * d.getUnitPrice();
                Label detail = new Label(d.getQuantity() + " × ₫"
                        + String.format(Locale.ROOT, "%,.0f", d.getUnitPrice())
                        + "  ·  Subtotal ₫" + String.format(Locale.ROOT, "%,.0f", lineTotal));
                detail.getStyleClass().add("order-item-meta");
                item.getChildren().addAll(name, detail);
                orderItemsContainer.getChildren().add(item);
            }
            return;
        }
        String[][] products = new String[][]{
                {"Butter croissant · M301", "2", "₫32,000 each", "₫64,000"},
                {"Classic cheesecake slice · M201 + Gift box", "1", "₫50,000", "₫50,000"}
        };
        for (String[] product : products) {
            VBox item = new VBox(3);
            Label name = new Label(product[0]);
            name.getStyleClass().add("order-item-name");
            Label detail = new Label(product[1] + " × " + product[2] + "  ·  Subtotal " + product[3]);
            detail.getStyleClass().add("order-item-meta");
            item.getChildren().addAll(name, detail);
            orderItemsContainer.getChildren().add(item);
        }
    }




    private void buildOrderTimeline(String status) {
        orderTimeline.getChildren().clear();
        String[] stages = {"PENDING", "CONFIRMED", "PAID"};
        int current = switch (status) {
            case "PENDING" -> 0;
            case "CONFIRMED" -> 1;
            case "PAID" -> 2;
            default -> -1;
        };




        if ("CANCELLED".equals(status)) {
            Label cancelled = new Label("ORDER CANCELLED");
            cancelled.getStyleClass().add("order-timeline-cancelled");
            orderTimeline.getChildren().add(cancelled);
            return;
        }
        if (current < 0) {
            Label unavailable = new Label("This legacy status has no matching OrderStatus value.");
            unavailable.getStyleClass().add("order-timeline-cancelled");
            orderTimeline.getChildren().add(unavailable);
            return;
        }




        for (int i = 0; i < stages.length; i++) {
            VBox stage = new VBox(6);
            stage.setAlignment(javafx.geometry.Pos.CENTER);
            stage.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(stage, javafx.scene.layout.Priority.ALWAYS);




            Label marker = new Label(i <= current ? "✓" : String.valueOf(i + 1));
            marker.getStyleClass().add(i <= current
                    ? "order-timeline-marker-done" : "order-timeline-marker");




            Label name = new Label(stages[i]);
            name.getStyleClass().add(i <= current
                    ? "order-timeline-label-done" : "order-timeline-label");
            stage.getChildren().addAll(marker, name);
            orderTimeline.getChildren().add(stage);
        }
    }




    @FXML
    private void backToOrders() {
        hideAllPages();
        ordersPage.setVisible(true);
        ordersPage.setManaged(true);
        setActiveNavigation(ordersButton);
    }




    @FXML
    private void updateSelectedOrderStatus() {
        if (selectedOrder == null || orderStatusChoice.getValue() == null) return;
        String targetStatus = orderStatusChoice.getValue();
        if (!isLogicOrderStatus(targetStatus)) return;


        Order dbOrder = dbOrderByDisplayId.get(selectedOrder.id);
        if (dbOrder != null && AuthBUS.isCashier()) {
            try {
                OrderStatus nextEnum = OrderStatus.valueOf(targetStatus);
                if (nextEnum == OrderStatus.CONFIRMED && dbOrder.getStatus() == OrderStatus.PENDING) {
                    orderBUS.confirmOrder(dbOrder.getId());
                } else if (nextEnum == OrderStatus.PAID) {
                    orderBUS.processTransaction(dbOrder.getId(), dbOrder.getTotalAmount());
                } else if (nextEnum == OrderStatus.CANCELLED) {
                    orderBUS.cancelOrder(dbOrder.getId());
                }
                loadSampleOrders();
                loadSampleCustomers();
                refreshCustomers();
                updateDashboardKpis();
                loadRevenueChart();
                loadSampleInventory();
                refreshInventory();
                updateDashboardLowerPanels();
                renderRevenue();
                Order refreshed = dbOrderByDisplayId.get(selectedOrder.id);
                selectedOrder.status = refreshed != null ? refreshed.getStatus().name() : targetStatus;
            } catch (BakeryException ex) {
                showInventoryMessage(ex.getMessage());
                return;
            }
        } else {
            selectedOrder.status = targetStatus;
        }


        updateOrderDetailStatusStyle(selectedOrder.status);
        buildOrderTimeline(selectedOrder.status);
        refreshOrders();
    }




    private void setOrderFilter(String status, Button activeButton) {
        selectedOrderFilter = status;
        Button[] filters = {
                filterAllButton, filterPendingButton, filterPreparingButton,
                filterDeliveredButton, filterCancelledButton
        };
        for (Button button : filters) {
            if (button != null) button.getStyleClass().remove("order-filter-active");
        }
        if (activeButton != null && !activeButton.getStyleClass().contains("order-filter-active")) {
            activeButton.getStyleClass().add("order-filter-active");
        }
        refreshOrders();
    }




    @FXML private void showAllOrders() {
        setOrderFilter("All", filterAllButton);
    }




    @FXML private void showPendingOrders() {
        setOrderFilter("PENDING", filterPendingButton);
    }




    @FXML private void showPreparingOrders() {
        setOrderFilter("CONFIRMED", filterPreparingButton);
    }




    @FXML private void showDeliveredOrders() {
        setOrderFilter("PAID", filterDeliveredButton);
    }




    @FXML private void showCancelledOrders() {
        setOrderFilter("CANCELLED", filterCancelledButton);
    }




    // ------------------------------------------
    // B01 - SPONGE CAKE BASE
    // ------------------------------------------




    @FXML
    private void showB01Details() {




        openProduct(
                "B01",
                "Sponge Cake Base",
                "/com/bakery/bakerymanagementsystem/images/B01-vanilla-strawberry-sponge.jpeg",
                "A delicate sponge cake base with six signature flavours.",




                new String[]{
                        "Vanilla sponge cake slice · M101 · ₫35,000 · 3 pts",
                        "Chocolate sponge cake slice · M102 · ₫38,000 · 3 pts",
                        "Matcha sponge cake slice · M103 · ₫42,000 · 3 pts",
                        "Strawberry sponge cake slice · M104 · ₫42,000 · 3 pts",
                        "Coffee sponge cake slice · M105 · ₫40,000 · 3 pts",
                        "Orange sponge cake slice · M106 · ₫38,000 · 3 pts"
                },




                3
        );
    }




    // ------------------------------------------
    // B02 - CHEESECAKE BASE
    // ------------------------------------------




    @FXML
    private void showB02Details() {




        openProduct(
                "B02",
                "Cheesecake Base",
                "/com/bakery/bakerymanagementsystem/images/B02-blueberry-cheesecake.jpg",
                "A rich and creamy cheesecake base with five flavour variations.",




                new String[]{
                        "Classic cheesecake slice · M201 · ₫40,000 · 3 pts",
                        "Blueberry cheesecake slice · M202 · ₫45,000 · 3 pts",
                        "Matcha cheesecake slice · M203 · ₫45,000 · 3 pts",
                        "Oreo cheesecake slice · M204 · ₫45,000 · 3 pts",
                        "Strawberry cheesecake slice · M205 · ₫45,000 · 3 pts"
                },




                3
        );
    }




    // ------------------------------------------
    // B03 - CROISSANT DOUGH
    // ------------------------------------------




    @FXML
    private void showB03Details() {




        openProduct(
                "B03",
                "Croissant Dough",
                "/com/bakery/bakerymanagementsystem/images/B03-butter-croissant.jpg",
                "A delicate laminated dough for classic French-style croissants.",




                new String[]{
                        "Butter croissant · M301 · ₫32,000 · 2 pts",
                        "Almond croissant · M302 · ₫42,000 · 2 pts",
                        "Chocolate croissant · M303 · ₫38,000 · 2 pts",
                        "Cheese croissant · M304 · ₫38,000 · 2 pts",
                        "Matcha croissant · M305 · ₫40,000 · 2 pts"
                },




                2
        );
    }




    // ------------------------------------------
    // B04 - MILK BREAD DOUGH
    // ------------------------------------------




    @FXML
    private void showB04Details() {




        openProduct(
                "B04",
                "Milk Bread Dough",
                "/com/bakery/bakerymanagementsystem/images/B04-plain-milk-bread.jpg",
                "A soft and fluffy milk bread base with five variations.",




                new String[]{
                        "Plain milk bread · M401 · ₫25,000 · 1 pts",
                        "Cheese milk bread · M402 · ₫32,000 · 1 pts",
                        "Red bean milk bread · M403 · ₫32,000 · 1 pts",
                        "Coconut milk bread · M404 · ₫30,000 · 1 pts",
                        "Raisin milk bread · M405 · ₫30,000 · 1 pts"
                },




                1
        );
    }




    // ------------------------------------------
    // B05 - COOKIE DOUGH
    // ------------------------------------------




    @FXML
    private void showB05Details() {




        openProduct(
                "B05",
                "Cookie Dough",
                "/com/bakery/bakerymanagementsystem/images/B05-chocolate-chip-cookie.jpg",
                "A freshly prepared cookie dough with four signature flavours.",




                new String[]{
                        "Chocolate chip cookie · M501 · ₫15,000 · 1 pts",
                        "Oatmeal raisin cookie · M502 · ₫15,000 · 1 pts",
                        "Matcha white choc cookie · M503 · ₫18,000 · 1 pts",
                        "Double chocolate cookie · M504 · ₫18,000 · 1 pts"
                },




                1
        );
    }




    // ------------------------------------------
    // B06 - MUFFIN BATTER
    // ------------------------------------------




    @FXML
    private void showB06Details() {




        openProduct(
                "B06",
                "Muffin Batter",
                "/com/bakery/bakerymanagementsystem/images/B06-blueberry-muffin.jpg",
                "A soft muffin batter prepared in four delicious flavours.",




                new String[]{
                        "Blueberry muffin · M601 · ₫28,000 · 2 pts",
                        "Chocolate chip muffin · M602 · ₫25,000 · 2 pts",
                        "Banana muffin · M603 · ₫25,000 · 2 pts",
                        "Lemon muffin · M604 · ₫25,000 · 2 pts"
                },




                2
        );
    }




    // ------------------------------------------
    // B07 - SWEET TART SHELL
    // ------------------------------------------




    @FXML
    private void showB07Details() {




        openProduct(
                "B07",
                "Sweet Tart Shell",
                "/com/bakery/bakerymanagementsystem/images/B07-chocolate-ganache-tart.jpeg",
                "A delicate tart shell paired with four elegant fillings.",




                new String[]{
                        "Egg custard tart · M701 · ₫25,000 · 2 pts",
                        "Lemon curd tart · M702 · ₫30,000 · 2 pts",
                        "Strawberry cream tart · M703 · ₫35,000 · 2 pts",
                        "Chocolate ganache tart · M704 · ₫35,000 · 2 pts"
                },




                2
        );
    }

    @FXML
    private void handleLogout() {
        new AuthBUS(userDAO).logout();

        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("hello-view.fxml")
            );
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());

            javafx.stage.Stage stage = (javafx.stage.Stage) (
            root.getScene().getWindow()
            );
            stage.setScene(scene);
            stage.setTitle("LVT Maison | Sign In");
            stage.show();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

}



