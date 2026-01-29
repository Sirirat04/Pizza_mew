package com.example.pizza.controller;

import com.example.pizza.model.OrderItem;
import com.example.pizza.model.OrderTransaction;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;
import javafx.scene.control.Separator;

import com.example.pizza.HelloApplication;


public class ReceiptDialog {

    public static void show(OrderTransaction receipt) {
        Stage stage = new Stage();
        stage.setTitle("ใบเสร็จรับเงิน (Order ID: " + receipt.getOrderId() + ")");

        stage.initModality(Modality.APPLICATION_MODAL);

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPrefWidth(450);

        layout.getStyleClass().add("receipt-layout");

        Label header = new Label("🍕 ใบเสร็จรับเงิน 🍕");
        header.getStyleClass().add("receipt-header");
        layout.getChildren().add(header);

        Label orderIdLabel = new Label("หมายเลขออเดอร์: " + receipt.getOrderId());
        Label dateLabel = new Label("วันที่: " + receipt.getOrderDateFormatted());

        Label memberLabel = new Label("สมาชิก: " + receipt.getMemberInfo());
        memberLabel.getStyleClass().add("receipt-member-info");
        layout.getChildren().addAll(orderIdLabel, dateLabel, memberLabel, new Separator());

        VBox itemsBox = new VBox(5);
        itemsBox.setPadding(new Insets(5, 0, 5, 0));

        itemsBox.getChildren().add(createItemRow("สินค้า", "จำนวน", "รวม", true));

        for (OrderItem item : receipt.getReceiptItems()) {
            itemsBox.getChildren().add(
                    createItemRow(
                            item.getName(),
                            String.valueOf(item.getQuantity()),
                            String.format("%,.2f", item.getTotal()),
                            false
                    )
            );
        }
        layout.getChildren().addAll(itemsBox, new Separator());

        layout.getChildren().addAll(
                createSummaryRow("ยอดรวมก่อนหักส่วนลด:", receipt.getSubTotal(), false, false),
                createSummaryRow("ส่วนลดสมาชิก:", receipt.getDiscountAmount(), true, true),
                new Separator(),
                createSummaryRow("ยอดสุทธิที่ต้องชำระ:", receipt.getFinalTotal(), true, false)
        );

        String promoMessage = receipt.checkWednesdayPromo() ? "✨ โปรโมชั่นวันพุธ: ได้รับพิซซ่าเรดฮาวายเอี้ยนฟรี!" : "โปรโมชั่น: -";
        Label promoMsg = new Label(promoMessage);

        if (receipt.checkWednesdayPromo()) {
            promoMsg.getStyleClass().add("receipt-promo-active");
        } else {
            promoMsg.setPadding(new Insets(5, 0, 5, 0));
        }

        layout.getChildren().addAll(new Separator(), promoMsg);

        Label thankYou = new Label("ขอบคุณที่อุดหนุนครับ/ค่ะ");
        memberLabel m = new mem (memberId);
        System.out.println("สมาชิกทั้งหมด = " + mem.getTotal1());
        thankYou.setPadding(new Insets(10, 0, 0, 0));
        thankYou.getStyleClass().add("receipt-footer");
        layout.getChildren().add(thankYou);

        Scene scene = new Scene(layout);

        scene.getStylesheets().add(HelloApplication.class.getResource("/com/example/pizza/styles.css").toExternalForm());

        stage.setScene(scene);
        stage.sizeToScene();

        stage.showAndWait();
    }

    private static HBox createItemRow(String name, String qty, String total, boolean isHeader) {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(name);
        Label qtyLabel = new Label(qty);
        Label totalLabel = new Label(total);

        nameLabel.setPrefWidth(220);
        qtyLabel.setPrefWidth(50);
        totalLabel.setPrefWidth(100);
        totalLabel.setAlignment(Pos.CENTER_RIGHT);

        if (isHeader) {
            row.getStyleClass().add("receipt-item-header");
        }

        row.getChildren().addAll(nameLabel, qtyLabel, totalLabel);
        return row;
    }

    private static HBox createSummaryRow(String labelText, double value, boolean isBold, boolean isDiscount) {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_RIGHT);
        row.setPadding(new Insets(0, 0, 0, 10));

        Label label = new Label(labelText);
        Label valueLabel = new Label(String.format("%,.2f บาท", value));
        valueLabel.setPrefWidth(100);
        valueLabel.setAlignment(Pos.CENTER_RIGHT);

        row.getStyleClass().add("receipt-summary-row");

        if (isBold) {
            row.getStyleClass().add("summary-bold");

            if (labelText.contains("สุทธิ")) {
                label.setPrefWidth(200);

                valueLabel.getStyleClass().add("receipt-final-total");
            } else if (isDiscount) {
                valueLabel.getStyleClass().add("receipt-discount");
            }
        }

        row.getChildren().addAll(label, valueLabel);
        return row;
    }
}