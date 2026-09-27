package com.hyx.quanlydoan.enums;

public enum VaiTro {
    ROLE_ADMIN("Quản trị viên"),
    ROLE_GIANG_VIEN("Giảng viên"),
    ROLE_SINH_VIEN("Sinh viên");

    private final String moTa;

    VaiTro(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
