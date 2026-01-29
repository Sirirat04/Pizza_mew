package com.example.pizza.controller;

import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class MemberRegistrationDialog extends Dialog<Map<String, Object>> {

    private final TextField memberIdInput = new TextField(); // กรอกเบอร์โทรศัพท์
    private final TextField nameInput = new TextField();
    private final DatePicker birthDateInput = new DatePicker();

    public MemberRegistrationDialog(Stage owner) {
        setTitle("สมัครสมาชิก");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 15, 10, 10));

        grid.add(new Label("เบอร์โทรศัพท์ (ID):"), 0, 0);
        memberIdInput.setPromptText("10 หลัก เช่น 0811234567");
        grid.add(memberIdInput, 1, 0);

        grid.add(new Label("ชื่อ-นามสกุล:"), 0, 1);
        grid.add(nameInput, 1, 1);

        grid.add(new Label("วัน/เดือน/ปีเกิด:"), 0, 2);
        birthDateInput.setValue(LocalDate.now().minusYears(20)); // ค่าเริ่มต้น
        birthDateInput.setEditable(false);
        grid.add(birthDateInput, 1, 2);

        getDialogPane().setContent(grid);
        getDialogPane().setPrefSize(350, 150);

        ButtonType registerButtonType = new ButtonType("สมัคร", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

        setResultConverter(dialogButton -> {
            if (dialogButton.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                String phone = memberIdInput.getText().trim();
                String name = nameInput.getText().trim();
                LocalDate birthDate = birthDateInput.getValue();

                if (name.isEmpty() || birthDate == null) {
                    showAlert("ข้อมูลไม่ถูกต้อง", "กรุณากรอกชื่อและวันเกิดให้ครบถ้วน");
                    return null;
                }
                if (phone.isEmpty() || !phone.matches("^\\d{10}$")) {
                    showAlert("ข้อมูลไม่ถูกต้อง", "กรุณากรอกเบอร์โทรศัพท์ 10 หลักให้ถูกต้อง");
                    return null;
                }

                Map<String, Object> data = new HashMap<>();
                data.put("memberId", phone);
                data.put("name", name);
                data.put("birthDate", birthDate);
                return data;
            }
            return null;
        });

        memberIdInput.requestFocus();
    }

    public Map<String, Object> getRegistrationData() {
        Optional<Map<String, Object>> result = showAndWait();
        return result.orElse(null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}