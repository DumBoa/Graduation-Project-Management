package com.hyx.quanlydoan.enums;

public enum KetLuanPhanBien {
    DAT("Đạt yêu cầu bảo vệ"),
    KHONG_DAT("Không đạt yêu cầu");

    private final String moTa;

    KetLuanPhanBien(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
