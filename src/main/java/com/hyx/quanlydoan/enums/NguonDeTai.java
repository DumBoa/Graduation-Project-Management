package com.hyx.quanlydoan.enums;

public enum NguonDeTai {
    GIANG_VIEN("Giảng viên đề xuất"),
    SINH_VIEN("Sinh viên đề xuất");

    private final String moTa;

    NguonDeTai(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
