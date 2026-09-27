package com.hyx.quanlydoan.enums;

public enum VaiTroHoiDong {
    CHU_TICH("Chủ tịch"),
    THU_KY("Thư ký"),
    UY_VIEN("Ủy viên");

    private final String moTa;

    VaiTroHoiDong(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
