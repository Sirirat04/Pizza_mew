module com.example.pizza {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.base;

    // อนุญาตให้ Controller เข้าถึง Model และ View ได้
    opens com.example.pizza to javafx.fxml;
    opens com.example.pizza.controller to javafx.fxml;

    opens com.example.pizza.model to javafx.base;

    exports com.example.pizza;
}