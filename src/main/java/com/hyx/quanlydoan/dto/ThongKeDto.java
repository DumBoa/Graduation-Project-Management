package com.hyx.quanlydoan.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ThongKeDto {

    // 1. Tổng quan hệ thống
    private long totalKhoa;
    private long totalGiangVien;
    private long totalSinhVien;
    private long totalTaiKhoan;
    private long totalDeTai;
    private long totalHoSo;
    private long totalHoiDong;
    private long totalLichBaoVe;
    private long totalKetQua;

    // 2. Thống kê Đề tài theo trạng thái
    private long deTaiChoDuyet;
    private long deTaiDaDuyet;
    private long deTaiDangThucHien;
    private long deTaiHoanThanh;
    private long deTaiTuChoi;

    // 3. Thống kê Hồ sơ theo trạng thái
    private long hoSoChoDuyet;
    private long hoSoDaDuyet;
    private long hoSoCanChinhSua;
    private long hoSoDaPhanBien;
    private long hoSoDaBaoVe;
    private long hoSoHoanThanh;

    // 4. Thống kê Kết quả bảo vệ
    private long soLuongDat;
    private long soLuongKhongDat;
    private double tiLeDat;
    private BigDecimal diemTrungBinh;
    private BigDecimal diemCaoNhat;
    private BigDecimal diemThapNhat;

    // Phân loại xếp loại
    private long soLuongXuatSac;    // >= 9.0
    private long soLuongGioi;       // 8.0 - 8.9
    private long soLuongKha;        // 7.0 - 7.9
    private long soLuongTrungBinh;  // 5.0 - 6.9
    private long soLuongYeuKem;     // < 5.0

    // 5. Thống kê chi tiết theo từng Khoa
    private List<KhoaThongKeItem> thongKeTheoKhoa = new ArrayList<>();

    public ThongKeDto() {
    }

    public static class KhoaThongKeItem {
        private Integer khoaId;
        private String maKhoa;
        private String tenKhoa;
        private long soGiangVien;
        private long soSinhVien;
        private long soDeTai;
        private long soHoSoHoanThanh;
        private long soBaoVeDat;

        public KhoaThongKeItem() {}

        public KhoaThongKeItem(Integer khoaId, String maKhoa, String tenKhoa, long soGiangVien, long soSinhVien, long soDeTai, long soHoSoHoanThanh, long soBaoVeDat) {
            this.khoaId = khoaId;
            this.maKhoa = maKhoa;
            this.tenKhoa = tenKhoa;
            this.soGiangVien = soGiangVien;
            this.soSinhVien = soSinhVien;
            this.soDeTai = soDeTai;
            this.soHoSoHoanThanh = soHoSoHoanThanh;
            this.soBaoVeDat = soBaoVeDat;
        }

        public Integer getKhoaId() { return khoaId; }
        public void setKhoaId(Integer khoaId) { this.khoaId = khoaId; }
        public String getMaKhoa() { return maKhoa; }
        public void setMaKhoa(String maKhoa) { this.maKhoa = maKhoa; }
        public String getTenKhoa() { return tenKhoa; }
        public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }
        public long getSoGiangVien() { return soGiangVien; }
        public void setSoGiangVien(long soGiangVien) { this.soGiangVien = soGiangVien; }
        public long getSoSinhVien() { return soSinhVien; }
        public void setSoSinhVien(long soSinhVien) { this.soSinhVien = soSinhVien; }
        public long getSoDeTai() { return soDeTai; }
        public void setSoDeTai(long soDeTai) { this.soDeTai = soDeTai; }
        public long getSoHoSoHoanThanh() { return soHoSoHoanThanh; }
        public void setSoHoSoHoanThanh(long soHoSoHoanThanh) { this.soHoSoHoanThanh = soHoSoHoanThanh; }
        public long getSoBaoVeDat() { return soBaoVeDat; }
        public void setSoBaoVeDat(long soBaoVeDat) { this.soBaoVeDat = soBaoVeDat; }
    }

    // Getters and Setters
    public long getTotalKhoa() { return totalKhoa; }
    public void setTotalKhoa(long totalKhoa) { this.totalKhoa = totalKhoa; }
    public long getTotalGiangVien() { return totalGiangVien; }
    public void setTotalGiangVien(long totalGiangVien) { this.totalGiangVien = totalGiangVien; }
    public long getTotalSinhVien() { return totalSinhVien; }
    public void setTotalSinhVien(long totalSinhVien) { this.totalSinhVien = totalSinhVien; }
    public long getTotalTaiKhoan() { return totalTaiKhoan; }
    public void setTotalTaiKhoan(long totalTaiKhoan) { this.totalTaiKhoan = totalTaiKhoan; }
    public long getTotalDeTai() { return totalDeTai; }
    public void setTotalDeTai(long totalDeTai) { this.totalDeTai = totalDeTai; }
    public long getTotalHoSo() { return totalHoSo; }
    public void setTotalHoSo(long totalHoSo) { this.totalHoSo = totalHoSo; }
    public long getTotalHoiDong() { return totalHoiDong; }
    public void setTotalHoiDong(long totalHoiDong) { this.totalHoiDong = totalHoiDong; }
    public long getTotalLichBaoVe() { return totalLichBaoVe; }
    public void setTotalLichBaoVe(long totalLichBaoVe) { this.totalLichBaoVe = totalLichBaoVe; }
    public long getTotalKetQua() { return totalKetQua; }
    public void setTotalKetQua(long totalKetQua) { this.totalKetQua = totalKetQua; }

    public long getDeTaiChoDuyet() { return deTaiChoDuyet; }
    public void setDeTaiChoDuyet(long deTaiChoDuyet) { this.deTaiChoDuyet = deTaiChoDuyet; }
    public long getDeTaiDaDuyet() { return deTaiDaDuyet; }
    public void setDeTaiDaDuyet(long deTaiDaDuyet) { this.deTaiDaDuyet = deTaiDaDuyet; }
    public long getDeTaiDangThucHien() { return deTaiDangThucHien; }
    public void setDeTaiDangThucHien(long deTaiDangThucHien) { this.deTaiDangThucHien = deTaiDangThucHien; }
    public long getDeTaiHoanThanh() { return deTaiHoanThanh; }
    public void setDeTaiHoanThanh(long deTaiHoanThanh) { this.deTaiHoanThanh = deTaiHoanThanh; }
    public long getDeTaiTuChoi() { return deTaiTuChoi; }
    public void setDeTaiTuChoi(long deTaiTuChoi) { this.deTaiTuChoi = deTaiTuChoi; }

    public long getHoSoChoDuyet() { return hoSoChoDuyet; }
    public void setHoSoChoDuyet(long hoSoChoDuyet) { this.hoSoChoDuyet = hoSoChoDuyet; }
    public long getHoSoDaDuyet() { return hoSoDaDuyet; }
    public void setHoSoDaDuyet(long hoSoDaDuyet) { this.hoSoDaDuyet = hoSoDaDuyet; }
    public long getHoSoCanChinhSua() { return hoSoCanChinhSua; }
    public void setHoSoCanChinhSua(long hoSoCanChinhSua) { this.hoSoCanChinhSua = hoSoCanChinhSua; }
    public long getHoSoDaPhanBien() { return hoSoDaPhanBien; }
    public void setHoSoDaPhanBien(long hoSoDaPhanBien) { this.hoSoDaPhanBien = hoSoDaPhanBien; }
    public long getHoSoDaBaoVe() { return hoSoDaBaoVe; }
    public void setHoSoDaBaoVe(long hoSoDaBaoVe) { this.hoSoDaBaoVe = hoSoDaBaoVe; }
    public long getHoSoHoanThanh() { return hoSoHoanThanh; }
    public void setHoSoHoanThanh(long hoSoHoanThanh) { this.hoSoHoanThanh = hoSoHoanThanh; }

    public long getSoLuongDat() { return soLuongDat; }
    public void setSoLuongDat(long soLuongDat) { this.soLuongDat = soLuongDat; }
    public long getSoLuongKhongDat() { return soLuongKhongDat; }
    public void setSoLuongKhongDat(long soLuongKhongDat) { this.soLuongKhongDat = soLuongKhongDat; }
    public double getTiLeDat() { return tiLeDat; }
    public void setTiLeDat(double tiLeDat) { this.tiLeDat = tiLeDat; }
    public BigDecimal getDiemTrungBinh() { return diemTrungBinh; }
    public void setDiemTrungBinh(BigDecimal diemTrungBinh) { this.diemTrungBinh = diemTrungBinh; }
    public BigDecimal getDiemCaoNhat() { return diemCaoNhat; }
    public void setDiemCaoNhat(BigDecimal diemCaoNhat) { this.diemCaoNhat = diemCaoNhat; }
    public BigDecimal getDiemThapNhat() { return diemThapNhat; }
    public void setDiemThapNhat(BigDecimal diemThapNhat) { this.diemThapNhat = diemThapNhat; }

    public long getSoLuongXuatSac() { return soLuongXuatSac; }
    public void setSoLuongXuatSac(long soLuongXuatSac) { this.soLuongXuatSac = soLuongXuatSac; }
    public long getSoLuongGioi() { return soLuongGioi; }
    public void setSoLuongGioi(long soLuongGioi) { this.soLuongGioi = soLuongGioi; }
    public long getSoLuongKha() { return soLuongKha; }
    public void setSoLuongKha(long soLuongKha) { this.soLuongKha = soLuongKha; }
    public long getSoLuongTrungBinh() { return soLuongTrungBinh; }
    public void setSoLuongTrungBinh(long soLuongTrungBinh) { this.soLuongTrungBinh = soLuongTrungBinh; }
    public long getSoLuongYeuKem() { return soLuongYeuKem; }
    public void setSoLuongYeuKem(long soLuongYeuKem) { this.soLuongYeuKem = soLuongYeuKem; }

    public List<KhoaThongKeItem> getThongKeTheoKhoa() { return thongKeTheoKhoa; }
    public void setThongKeTheoKhoa(List<KhoaThongKeItem> thongKeTheoKhoa) { this.thongKeTheoKhoa = thongKeTheoKhoa; }
}
