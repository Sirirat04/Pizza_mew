package com.example.pizza.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class OrderTransaction {
    private String orderId;
    private LocalDate orderDate;
    private String orderType;
    private Member member;
    private List<OrderItem> items = new ArrayList<>();

    private double subTotal;
    private double discountAmount;
    private double finalTotal;

    private static final double DISCOUNT_NORMAL = 0.10;
    private static final double DISCOUNT_BIRTHDAY = 0.15;
    private static final double WEDNESDAY_PROMO_THRESHOLD = 1000.0;
    private static final String PIZZA_PROMO_ID = "P03";

    public OrderTransaction(String orderId, String orderType, Member member) {
        this.orderId = orderId;
        this.orderDate = LocalDate.now();
        this.orderType = orderType;
        this.member = member;
    }

    // ไว้คำนวณ
    private double calculateFoodTotal() {
        return items.stream()
                .filter(item -> item.getProduct().getCategory().equals("Pizza") || item.getProduct().getCategory().equals("SideDish"))
                .mapToDouble(OrderItem::getTotal)
                .sum();
    }

    private double calculateDrinkTotal() {
        return items.stream()
                .filter(item -> item.getProduct().getCategory().equals("Beverage"))
                .mapToDouble(OrderItem::getTotal)
                .sum();
    }

    public double calculateSubTotal() {
        return calculateFoodTotal() + calculateDrinkTotal();
    }

    public double applyDiscount() {
        double foodTotal = calculateFoodTotal();
        double drinkTotal = calculateDrinkTotal();
        double total = foodTotal + drinkTotal;

        if (member != null && !member.isExpired()) {
            if (member.isBirthday()) {
                // ส่วนลดวันเกิด 15% จากยอดรวมทั้งหมด
                this.discountAmount = total * DISCOUNT_BIRTHDAY;
            } else {
                // ส่วนลดปกติ 10% จากยอดซื้อ "อาหาร" เท่านั้นเด้อ
                this.discountAmount = foodTotal * DISCOUNT_NORMAL;
            }
        } else {
            this.discountAmount = 0.0;
        }

        this.subTotal = total;
        this.finalTotal = total - this.discountAmount;

        return this.finalTotal;
    }

    // โปร
    public boolean checkWednesdayPromo() {
        return orderDate.getDayOfWeek() == DayOfWeek.MONDAY &&
                orderType.equals("Dine-in") &&
                calculateSubTotal() >= WEDNESDAY_PROMO_THRESHOLD;
    }

    //Getters Mutators
    public void addItem(OrderItem item) { this.items.add(item); }
    public void removeItem(OrderItem item) { this.items.remove(item); }
    public void clearItems() { this.items.clear(); }
    public void setMember(Member member) { this.member = member; }

    public List<OrderItem> getItems() { return items; }
    public Member getMember() { return member; }
    public String getOrderType() { return orderType; }

    public String getOrderId() { return orderId; }
    public String getOrderDateFormatted() { return orderDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
    public double getSubTotal() { return subTotal; }
    public double getDiscountAmount() { return discountAmount; }
    public double getFinalTotal() { return finalTotal; }

    public String getMemberInfo() {
        if (member == null) { return "ลูกค้าทั่วไป"; }

        String status;
        String renewalStatus = "";

        if (member.isExpired()) {
            status = "หมดอายุ";
        } else if (member.isBirthday()) {
            // วันเกิดลด 15% ทั้งอาหารและเครื่องดื่ม
            status = "วันเกิด (ลด 15% ทั้งหมด)";
        } else {
            // วันปกติลด 10% เฉพาะอาหาร
            status = "ปกติ (ลด 10% เฉพาะอาหาร)";
        }

        // ถ้า renewalCount = 3 หรือมากกว่า หมายความว่าการต่ออายุครั้งต่อไปจะฟรี
        if (!member.isExpired() && member.getRenewalCount() >= 3) {
            renewalStatus = " (ต่ออายุฟรี)";
        }

        return String.format("%s (ID: %s, สถานะ: %s%s)", member.getName(), member.getMemberId(), status, renewalStatus);
    }
    // -------------------------------------------------------------

    public List<OrderItem> getReceiptItems() {
        List<OrderItem> receiptItems = new ArrayList<>(items);

        if (checkWednesdayPromo()) {
            Product redHawaiian = DataService.getInstance().getProductByCode(PIZZA_PROMO_ID);
            if (redHawaiian != null) {
                receiptItems.add(new OrderItem(redHawaiian, 1, 0.0));
            }
        }
        return receiptItems;
    }
    public int getTotal1() {
        int total = 0;
        for (Member m : member) {
            total += m.getTotal1();
        }
        return total;
    }
}