package com.example.pizza.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DataService {

    private static DataService instance;
    private final List<Product> allProducts = new ArrayList<>();
    private final List<Member> allMembers = new ArrayList<>();
    private final List<OrderTransaction> allTransactions = new ArrayList<>();

    private DataService() {
        initializeProducts();
        initializeMembers();
    }

    public static DataService getInstance() {
        if (instance == null) {
            instance = new DataService();
        }
        return instance;
    }

    private void initializeProducts() {
        allProducts.add(new Product("P01", "หน้าแฮมชีส", 299.00, "Pizza"));
        allProducts.add(new Product("P02", "หน้าซีฟู้ดค็อกเทล", 399.00, "Pizza"));
        allProducts.add(new Product("P03", "หน้าเรดฮาวายเอี้ยน", 128.00, "Pizza"));
        allProducts.add(new Product("P04", "หน้าดับเบิ้ลชีส", 259.00, "Pizza"));
        allProducts.add(new Product("P05", "หน้าสไปซี่ไก่บาร์บีคิว", 299.00, "Pizza"));
        allProducts.add(new Product("P06", "หน้าไส้กรอกรวม", 399.00, "Pizza"));
        allProducts.add(new Product("P07", "หน้าผักโขมอบชีส", 359.00, "Pizza"));
        allProducts.add(new Product("P08", "หน้ามีทเลิฟเวอร์", 259.00, "Pizza"));

        allProducts.add(new Product("K01", "ชิคเก้นสติก", 129.00, "SideDish"));
        allProducts.add(new Product("K02", "เฟรนช์ฟรายส์", 159.00, "SideDish"));
        allProducts.add(new Product("K03", "ไก่บาร์บีคิว", 140.00, "SideDish"));
        allProducts.add(new Product("K04", "ไก่ทอดเกาหลี", 150.00, "SideDish"));
        allProducts.add(new Product("K05", "ซีซาร์สลัด", 89.00, "SideDish"));
        allProducts.add(new Product("K06", "คริสปี้หอมทอด", 99.00, "SideDish"));

        allProducts.add(new Product("C01", "โค้ก 1.25 ลิตร", 50.00, "Beverage"));
        allProducts.add(new Product("C02", "โค้กไม่มีน้ำตาล", 20.00, "Beverage"));
        allProducts.add(new Product("C03", "สไปรท์", 20.00, "Beverage"));
        allProducts.add(new Product("C04", "น้ำเปล่า", 20.00, "Beverage"));
    }

    private void initializeMembers() {
        // ID คือเบอร์โทรศัพท์
        allMembers.add(new Member(
                "0811234567", "สมหญิง ใจดี", LocalDate.of(1990, 10, 20), // <<< เพิ่มวันเกิด
                LocalDate.of(2025, 9, 19), 0));

        allMembers.add(new Member(
                "0898765432", "สมชาย ชนะเลิศ", LocalDate.of(1985, 9, 30), // <<< เพิ่มวันเกิด
                LocalDate.of(2025, 9, 29), 2));

        allMembers.add(new Member(
                "0920001111", "ศิริพร สุขสันต์", LocalDate.of(2000, 1, 1), // <<< เพิ่มวันเกิด
                LocalDate.of(2026, 1, 15), 3));

        allMembers.add(new Member(
                "0655554444", "เกรียงไกร เก่งมาก", LocalDate.of(1995, 2, 28), // <<< เพิ่มวันเกิด
                LocalDate.of(2023, 10, 1), 1));

        allMembers.add(new Member(
                "0951112222", "ภาคิน อินแถลง", LocalDate.of(2000, 1, 1), // <<< เพิ่มวันเกิด
                LocalDate.of(2023, 1, 15), 3));
    }

    // --- Data Methods ---

    public List<Product> getAllProducts() { return allProducts; }

    public Product getProductByCode(String productId) {
        return allProducts.stream()
                .filter(p -> p.getProductId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    public boolean isMemberIdExists(String memberId) {
        return allMembers.stream()
                .anyMatch(m -> m.getMemberId().equals(memberId));
    }

    public Member findMemberById(String memberId) {
        return allMembers.stream()
                .filter(m -> m.getMemberId().equals(memberId))
                .findFirst()
                .orElse(null);
    }

    public Member registerNewMember(String memberId, String name, LocalDate birthDate) { // <<< แก้ไข: รับ birthDate
        // memberId คือเบอร์โทรศัพท์นะจ๊ะเบบี๋
        Member newMember = new Member(memberId, name, birthDate); // <<< ส่ง birthDate เข้า Constructor
        allMembers.add(newMember);
        return newMember;
    }

    public void saveTransaction(OrderTransaction transaction) {
        this.allTransactions.add(transaction);
    }
}