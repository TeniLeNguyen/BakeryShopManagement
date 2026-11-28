module com.bakery.bakerymanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires kotlin.stdlib;


    opens com.bakery.bakerymanagementsystem to javafx.fxml;
    exports com.bakery.bakerymanagementsystem;
}