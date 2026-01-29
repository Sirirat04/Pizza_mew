package com.example.pizza.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Member {
    private String memberId;
    private String name;
    private LocalDate birthDate; // <<< แก้ไข/เพิ่มเติม: เก็บวันเกิด
    private LocalDate expiryDate;
    private int renewalCount;

    private static final double RENEWAL_FEE = 100.0;

    // Constructor 1: สำหรับการสมัครสมาชิกใหม่ (เพิ่ม birthDate)
    public Member(String memberId, String name, LocalDate birthDate) {
        this.memberId = memberId;
        this.name = name;
        this.birthDate = birthDate; // <<< บันทึกวันเกิด
        this.renewalCount = 0;
        this.expiryDate = LocalDate.now().plusYears(1).minusDays(1);

    }

    // Constructor 2: สำหรับการโหลดข้อมูลเริ่มต้นใน DataService (เพิ่ม birthDate)
    public Member(String memberId, String name, LocalDate birthDate, LocalDate expiryDate, int renewalCount) {
        this.memberId = memberId;
        this.name = name;
        this.birthDate = birthDate; // นี้คือบันทึกวันเกิด
        this.expiryDate = expiryDate;
        this.renewalCount = renewalCount;
    }


    public double calculateRenewalFee() {
        if (this.renewalCount >= 3) {
            return 0.0;
        }
        return RENEWAL_FEE;
    }

    public void renewMembership() {
        this.renewalCount++;

        if (isExpired()) {
            this.expiryDate = LocalDate.now().plusYears(1).minusDays(1);
        } else {
            this.expiryDate = this.expiryDate.plusYears(1);
        }
    }

    public boolean isBirthday() {
        if (birthDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        // ไว้ตรวจสอบว่าเดือนและวันตรงกันรึป่าววว
        return birthDate.getMonth() == today.getMonth() && birthDate.getDayOfMonth() == today.getDayOfMonth();
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    // --- Getters ---
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public LocalDate getBirthDate() { return birthDate; }
    public int getRenewalCount() { return renewalCount; }
    public LocalDate getExpiryDate() { return expiryDate; }

    public String getExpiryDateFormatted() {
        return expiryDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}