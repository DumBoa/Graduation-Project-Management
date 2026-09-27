package com.hyx.quanlydoan.enums;

public enum LoaiTaiLieu {
    BAO_CAO("Báo cáo đồ án / khóa luận"),
    SLIDE("Slide thuyết trình"),
    MA_NGUON("Mã nguồn / Sản phẩm"),
    BIEN_BAN("Biên bản bảo vệ"),
    KHAC("Tài liệu khác");

    private final String moTa;

    LoaiTaiLieu(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
