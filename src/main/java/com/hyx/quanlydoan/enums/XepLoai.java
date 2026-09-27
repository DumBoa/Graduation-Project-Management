package com.hyx.quanlydoan.enums;

public enum XepLoai {
    XUAT_SAC("Xuất sắc"),
    GIOI("Giỏi"),
    KHA("Khá"),
    TRUNG_BINH("Trung bình"),
    KHONG_DAT("Không đạt");

    private final String moTa;

    XepLoai(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
