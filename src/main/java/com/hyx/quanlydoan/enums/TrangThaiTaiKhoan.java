package com.hyx.quanlydoan.enums;

public enum TrangThaiTaiKhoan {
    HOAT_DONG("Đang hoạt động"),
    KHOA("Đã khóa");

    private final String moTa;

    TrangThaiTaiKhoan(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
