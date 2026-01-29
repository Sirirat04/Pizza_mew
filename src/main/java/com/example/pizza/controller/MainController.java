package com.example.pizza.controller;

//import com.example.pizza.controller.ReceiptDialog;
import com.example.pizza.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.util.Optional;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;
//import javafx.stage.Modality;
//import javafx.scene.Scene;
//import java.io.IOException;

public class MainController {

    @FXML private TableView<OrderItem> orderTable;
    @FXML private TableColumn<OrderItem, String> colName;
    @FXML private TableColumn<OrderItem, Double> colPrice;
    @FXML private TableColumn<OrderItem, Integer> colQty;
    @FXML private TableColumn<OrderItem, Double> colTotal;
    @FXML private TextField memberIdField;
    @FXML private Label totalLabel;
    @FXML private Label promoLabel;
    @FXML private RadioButton dineInRadio;
    @FXML private RadioButton takeAwayRadio;
    private ToggleGroup orderTypeGroup;
    @FXML private TilePane productTilePane;
    @FXML private Label productHeaderLabel;
    @FXML private Label instructionLabel;
    @FXML private Button backButton;

    private OrderTransaction currentOrder;
    private ObservableList<OrderItem> orderItems;
    private final DataService repository = DataService.getInstance();

    @FXML
    public void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        colName.prefWidthProperty().bind(orderTable.widthProperty().multiply(0.45)); // 45%
        colPrice.prefWidthProperty().bind(orderTable.widthProperty().multiply(0.20)); // 20%
        colQty.prefWidthProperty().bind(orderTable.widthProperty().multiply(0.15)); // 15%
        colTotal.prefWidthProperty().bind(orderTable.widthProperty().multiply(0.20)); // 20%

        orderItems = FXCollections.observableArrayList();
        orderTable.setItems(orderItems);

        orderTypeGroup = new ToggleGroup();
        dineInRadio.setToggleGroup(orderTypeGroup);
        takeAwayRadio.setToggleGroup(orderTypeGroup);
        dineInRadio.setSelected(true);

        currentOrder = new OrderTransaction("ORD" + System.currentTimeMillis(), "Dine-in", null);

        orderTypeGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle != null) {
                RadioButton selectedRadio = (RadioButton) newToggle;
                String type = selectedRadio.getText().equals("ทานที่ร้าน") ? "Dine-in" : "Take-away";

                OrderTransaction newOrder = new OrderTransaction(currentOrder.getOrderId(), type, currentOrder.getMember());
                for(OrderItem item : orderItems) {
                    newOrder.addItem(item);
                }
                currentOrder = newOrder;
                updateOrderSummary();
            }
        });

        updateOrderSummary();

        productHeaderLabel.setVisible(false);
        onBackToCategoryClick();
    }

    @FXML
    private void onAddPizzaClick() {
        showProductListingView("Pizza", "รายการพิซซ่า");
    }

    @FXML
    private void onAddSideDishClick() {
        showProductListingView("SideDish", "รายการอาหารทานเล่น");
    }

    @FXML
    private void onAddBeverageClick() {
        showProductListingView("Beverage", "รายการเครื่องดื่ม");
    }

    private void addItemToOrder(Product product) {
        Optional<OrderItem> existingItem = orderItems.stream()
                .filter(item -> item.getProduct().getProductId().equals(product.getProductId()))
                .findFirst();

        if (existingItem.isPresent()) {
            OrderItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + 1);
        } else {
            OrderItem newItem = new OrderItem(product, 1);
            orderItems.add(newItem);
            currentOrder.addItem(newItem);
        }

        orderTable.refresh();
        updateOrderSummary();
    }

    private VBox createProductTile(Product product) {
        VBox tile = new VBox(5);
        tile.setAlignment(Pos.TOP_CENTER);
        tile.setPrefSize(150, 200);

        tile.getStyleClass().add("product-tile");

        ImageView imageView = new ImageView();
        String[] extensions = {".webp", ".png", ".jpg"};
        Image image = null;

        for (String ext : extensions) {
            String imagePath = "/images/" + product.getProductId() + ext;
            try {
                image = new Image(getClass().getResourceAsStream(imagePath));
                if (image != null && !image.isError() && image.getHeight() > 0) {
                    break;
                }
            } catch (Exception ignore) {
            }
        }

        if (image != null && !image.isError() && image.getHeight() > 0) {
            imageView.setImage(image);
            imageView.setFitWidth(150);
            imageView.setFitHeight(120);
            imageView.setPreserveRatio(true);
            imageView.getStyleClass().add("image-view");

            tile.getChildren().add(imageView);
        } else {
            Label placeholder = new Label("NO IMAGE");
            placeholder.setTextFill(Color.RED);
            placeholder.setPrefSize(120, 120);
            placeholder.setAlignment(Pos.CENTER);
            tile.getChildren().add(placeholder);
        }

        Label nameLabel = new Label(product.getName());
        nameLabel.setWrapText(true);
        nameLabel.getStyleClass().add("label-name");

        Label priceLabel = new Label(String.format("%,.2f บาท", product.getPrice()));
        priceLabel.getStyleClass().add("label-price");

        tile.getChildren().addAll(nameLabel, priceLabel);

        tile.setOnMouseClicked(e -> {
            addItemToOrder(product);
        });

        tile.setOnMouseEntered(e -> {
            tile.getStyleClass().remove("product-tile");
            tile.getStyleClass().add("product-tile-hover");
        });
        tile.setOnMouseExited(e -> {
            tile.getStyleClass().remove("product-tile-hover");
            tile.getStyleClass().add("product-tile");
        });

        return tile;
    }

    private void showProductListingView(String productCategory, String headerText) {
        List<Product> allProducts = repository.getAllProducts();

        List<Product> filteredProducts = allProducts.stream()
                .filter(product -> product.getCategory().equals(productCategory))
                .toList();

        productTilePane.getChildren().clear();
        for (Product product : filteredProducts) {
            productTilePane.getChildren().add(createProductTile(product));
        }

        productHeaderLabel.setText(headerText);
        productHeaderLabel.setVisible(true);
        instructionLabel.setVisible(false);
        productTilePane.setVisible(true);
        backButton.setVisible(true);
    }

    @FXML
    private void onBackToCategoryClick() {
        productHeaderLabel.setVisible(false);
        productTilePane.setVisible(false);
        backButton.setVisible(false);
        instructionLabel.setVisible(true);
        productTilePane.getChildren().clear();
    }

    @FXML
    private void onRemoveItemClick() {
        OrderItem selectedItem = orderTable.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("แจ้งเตือน");
            alert.setHeaderText(null);
            alert.setContentText("กรุณาเลือกรายการสินค้าที่ต้องการลบในตะกร้าก่อน");
            alert.showAndWait();
            return;
        }

        currentOrder.removeItem(selectedItem);
        orderItems.remove(selectedItem);

        orderTable.refresh();
        updateOrderSummary();
    }

    @FXML
    private void onClearOrderClick() {
        if (orderItems.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("แจ้งเตือน");
            alert.setHeaderText(null);
            alert.setContentText("ตะกร้าสินค้าว่างเปล่าอยู่แล้ว");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("ยืนยันการล้างตะกร้า");
        confirm.setHeaderText(null);
        confirm.setContentText("คุณต้องการล้างรายการสินค้าทั้งหมดในตะกร้าหรือไม่?");

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            currentOrder.clearItems();
            orderItems.clear();
            onClearMemberClick();

            orderTable.refresh();
            updateOrderSummary();
        }
    }

    @FXML
    private void onCheckoutClick() {
        if (orderItems.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("แจ้งเตือน");
            alert.setHeaderText(null);
            alert.setContentText("ไม่สามารถชำระเงินได้เนื่องจากตะกร้าสินค้าว่างเปล่า");
            alert.showAndWait();
            return;
        }

        currentOrder.applyDiscount();

        try {
            ReceiptDialog.show(currentOrder);
        } catch (Exception e) {
            e.printStackTrace();
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("ข้อผิดพลาด");
            error.setHeaderText("ไม่สามารถเปิดใบเสร็จได้");
            error.setContentText("เกิดข้อผิดพลาดในการแสดงใบเสร็จ: " + e.getMessage() +
                    "\nโปรดตรวจสอบโค้ดใน ReceiptDialog.java และ FXML");
            error.showAndWait();
            return;
        }
        // **********************************************

        resetOrderState();
    }

    private void resetOrderState() {
        currentOrder = new OrderTransaction("ORD" + System.currentTimeMillis(), "Dine-in", null);

        if (dineInRadio != null) {
            dineInRadio.setSelected(true);
        }

        orderItems.clear();
        orderTable.refresh();

        memberIdField.clear();

        updateOrderSummary();

        onBackToCategoryClick();
    }

    @FXML
    private void onRegisterMemberClick() {
        Stage primaryStage = (Stage) orderTable.getScene().getWindow();
        MemberRegistrationDialog dialog = new MemberRegistrationDialog(primaryStage);
        Map<String, Object> data = dialog.getRegistrationData();

        if (data != null && data.containsKey("name")) {

            String memberId = (String) data.get("memberId");
            String name = (String) data.get("name");
            LocalDate birthDate = (LocalDate) data.get("birthDate");

            if (repository.isMemberIdExists(memberId)) {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("สมัครสมาชิกไม่สำเร็จ");
                error.setHeaderText(null);
                error.setContentText("เบอร์โทรศัพท์ " + memberId + " นี้ถูกใช้เป็นรหัสสมาชิกแล้ว");
                error.showAndWait();
                return;
            }

            Member newMember = repository.registerNewMember(memberId, name, birthDate);

            double signupFee = 100.00;

            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("สมัครสมาชิกสำเร็จ");
            info.setHeaderText(null);
            info.setContentText(String.format("สมาชิกเบอร์โทร: %s (%s) สมัครสำเร็จ!\n" +
                            "ค่าสมัคร: %,.2f บาท\n" +
                            "หมดอายุ: %s\n" +
                            "(ปีที่ 4 ต่ออายุฟรี)",
                    newMember.getMemberId(), name, signupFee, newMember.getExpiryDateFormatted()));
            info.showAndWait();

            memberIdField.setText(newMember.getMemberId());
            onApplyMemberClick();
        }
    }

    @FXML
    private void onApplyMemberClick() {
        String memberId = memberIdField.getText().trim();

        if (memberId.isEmpty()) {
            promoLabel.setText("กรุณากรอกเบอร์โทรศัพท์สมาชิก");
            currentOrder.setMember(null);
            updateOrderSummary();
            return;
        }

        if (!memberId.matches("^\\d{10}$")) {
            promoLabel.setText("เบอร์โทรศัพท์ต้องมี 10 หลัก!");
            promoLabel.getStyleClass().remove("promo-active");
            currentOrder.setMember(null);
            updateOrderSummary();
            return;
        }

        Member foundMember = repository.findMemberById(memberId);

        if (foundMember == null) {
            promoLabel.setText("ไม่พบเบอร์โทรศัพท์สมาชิก " + memberId + "!");
            promoLabel.getStyleClass().remove("promo-active");
            currentOrder.setMember(null);
            updateOrderSummary();
            return;
        }

        if (foundMember.isExpired()) {
            double fee = foundMember.calculateRenewalFee();
            String feeText = (fee > 0) ? String.format("%,.2f บาท", fee) : "ฟรี!";

            promoLabel.setText(String.format("สมาชิกเบอร์โทร: %s หมดอายุแล้ว! (วันที่ %s)", memberId, foundMember.getExpiryDateFormatted()));

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("สมาชิกหมดอายุ");
            confirm.setHeaderText(null);
            confirm.setContentText(String.format("สมาชิก %s หมดอายุแล้ว (%s)\nต้องการต่ออายุหรือไม่? (ค่าต่ออายุ: %s)",
                    foundMember.getName(), foundMember.getExpiryDateFormatted(), feeText));

            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                foundMember.renewMembership();
                promoLabel.setText(String.format("สมาชิก %s ต่ออายุสำเร็จ! (ค่าใช้จ่าย: %s)", foundMember.getName(), feeText));
            } else {
                currentOrder.setMember(null);
                promoLabel.getStyleClass().remove("promo-active");
                updateOrderSummary();
                return;
            }
        }

        promoLabel.setText(String.format("สมาชิกเบอร์โทร: %s (%s) ใช้สิทธิ์สำเร็จ!", memberId, foundMember.getName()));
        promoLabel.getStyleClass().add("promo-active");

        currentOrder.setMember(foundMember);
        updateOrderSummary();
    }

    @FXML
    private void onClearMemberClick() {
        currentOrder.setMember(null);
        memberIdField.clear();
        promoLabel.setText("ยกเลิกสิทธิ์สมาชิก");
        promoLabel.getStyleClass().remove("promo-active");
        updateOrderSummary();
    }

    private void updateOrderSummary() {
        double subTotal = currentOrder.calculateSubTotal();
        double finalTotal = currentOrder.applyDiscount();
        double discountAmount = subTotal - finalTotal;

        String totalText = String.format("ยอดสุทธิ: %,.2f บาท (ส่วนลด: %,.2f บาท)", finalTotal, discountAmount);
        totalLabel.setText(totalText);

        if (currentOrder.checkWednesdayPromo()) {
            promoLabel.setText("✨ โปรโมชั่นวันพุธ: ได้รับพิซซ่าเรดฮาวายเอี้ยนมูลค่า128บาทฟรี!");
            promoLabel.getStyleClass().add("promo-active");
        } else if (currentOrder.getMember() != null) {
            String status = currentOrder.getMember().isBirthday() ? "วันเกิด (ลด 15% ทั้งหมด)" : "ปกติ (ลด 10% เฉพาะอาหาร)";
            promoLabel.setText("สถานะสมาชิก: " + status);
            promoLabel.getStyleClass().add("promo-active");
        } else {
            promoLabel.setText("โปรโมชั่น: -");
            promoLabel.getStyleClass().remove("promo-active");
        }
    }
}