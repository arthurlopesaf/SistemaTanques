module com.example.sistematanque {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.sistematanque to javafx.fxml;
    exports com.example.sistematanque;
}