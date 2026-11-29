module com.bakery.bakerymanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires kotlin.stdlib;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens com.bakery.bakerymanagementsystem to javafx.fxml;
    exports com.bakery.bakerymanagementsystem;
}