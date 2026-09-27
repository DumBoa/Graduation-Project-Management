package com.hyx.quanlydoan.enums;

public enum TrangThaiHoSo {
    CHO_DUYET("Chờ duyệt"),
    DA_DUYET("Đã duyệt"),
    YEU_CAU_CHINH_SUA("Yêu cầu chỉnh sửa"),
    DANG_PHAN_BIEN("Đang phản biện"),
    DA_PHAN_BIEN("Đã phản biện"),
    CHO_BAO_VE("Chờ bảo vệ"),
    DA_BAO_VE("Đã bảo vệ"),
    HOAN_THANH("Hoàn thành");

    private final String moTa;

    TrangThaiHoSo(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
