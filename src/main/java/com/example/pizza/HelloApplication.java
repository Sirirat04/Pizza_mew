package com.example.pizza;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // โหลด FXML (ใช้ Relative Path เพราะอยู่ใน package เดียวกัน)
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 800);

        URL cssUrl = HelloApplication.class.getResource("styles.css");

        if (cssUrl != null) {

            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {

            System.err.println("❌ ERROR: Could not find styles.css. Please check its location in resources/com/example/pizza/");
        }

        stage.setTitle("Pizza Shop POS System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}