package com.bakery.bakerymanagementsystem;

import java.util.List;

/** Data access boundary between JavaFX screens and the source of records. */
public interface BakeryDataProvider {
    List<ManagerDashboardController.OrderRecord> orders();
    List<ManagerDashboardController.EmployeeRecord> employees();
    List<ManagerDashboardController.InventoryRecord> inventory();
    List<ManagerDashboardController.CustomerRecord> customers();
}
