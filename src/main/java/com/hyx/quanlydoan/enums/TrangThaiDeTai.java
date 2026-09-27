package com.hyx.quanlydoan.enums;

public enum TrangThaiDeTai {
    CHO_DUYET("Chờ duyệt"),
    DA_DUYET("Đã duyệt"),
    DA_DANG_KY("Đã đăng ký"),
    DANG_THUC_HIEN("Đang thực hiện"),
    HOAN_THANH("Hoàn thành"),
    TU_CHOI("Từ chối");

    private final String moTa;

    TrangThaiDeTai(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
