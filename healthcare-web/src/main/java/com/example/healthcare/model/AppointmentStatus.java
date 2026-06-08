package com.example.healthcare.model;

public enum AppointmentStatus {
    SCHEDULED("Đã đặt"),
    COMPLETED("Hoàn tất"),
    CANCELLED("Đã hủy");

    private final String label;

    AppointmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
