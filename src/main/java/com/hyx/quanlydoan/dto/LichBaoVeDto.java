package com.hyx.quanlydoan.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LichBaoVeDto {

    private Integer lichBaoVeId;

    // Hồ sơ & Sinh viên
    private Integer hoSoId;
    private String tenSinhVien;
    private String maSinhVien;
    private String lopSinhVien;

    // Đề tài & GV
    private Integer deTaiId;
    private String maDeTai;
    private String tenDeTai;
    private String gvHuongDan;
    private BigDecimal diemHuongDan;
    private BigDecimal diemPhanBien;
    private BigDecimal diemHoiDong;
    private BigDecimal diemTrungBinh; // Điểm trung bình cộng 3 đầu điểm

    // Hội đồng & Lịch
    private Integer hoiDongId;
    private String tenHoiDong;
    private String diaDiem;
    private LocalDateTime thoiGian;
    private String trangThai = "DA_LEN_LICH"; // DA_LEN_LICH, DANG_DIEN_RA, DA_HOAN_THANH, HUY
    private String ghiChu;

    // Điểm bảo vệ (Nếu đã chấm điểm)
    private BigDecimal diemBaoVe;
    private String ketQuaBaoVe; // DAT, KHONG_DAT
    private String nhanXetHoiDong;

    public LichBaoVeDto() {
    }

    public LichBaoVeDto(Integer lichBaoVeId, Integer hoSoId, Integer hoiDongId, LocalDateTime thoiGian, String diaDiem, String trangThai, String ghiChu) {
        this.lichBaoVeId = lichBaoVeId;
        this.hoSoId = hoSoId;
        this.hoiDongId = hoiDongId;
        this.thoiGian = thoiGian;
        this.diaDiem = diaDiem;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    // Getters and Setters
    public Integer getLichBaoVeId() { return lichBaoVeId; }
    public void setLichBaoVeId(Integer lichBaoVeId) { this.lichBaoVeId = lichBaoVeId; }
    public Integer getHoSoId() { return hoSoId; }
    public void setHoSoId(Integer hoSoId) { this.hoSoId = hoSoId; }
    public String getTenSinhVien() { return tenSinhVien; }
    public void setTenSinhVien(String tenSinhVien) { this.tenSinhVien = tenSinhVien; }
    public String getMaSinhVien() { return maSinhVien; }
    public void setMaSinhVien(String maSinhVien) { this.maSinhVien = maSinhVien; }
    public String getLopSinhVien() { return lopSinhVien; }
    public void setLopSinhVien(String lopSinhVien) { this.lopSinhVien = lopSinhVien; }
    public Integer getDeTaiId() { return deTaiId; }
    public void setDeTaiId(Integer deTaiId) { this.deTaiId = deTaiId; }
    public String getMaDeTai() { return maDeTai; }
    public void setMaDeTai(String maDeTai) { this.maDeTai = maDeTai; }
    public String getTenDeTai() { return tenDeTai; }
    public void setTenDeTai(String tenDeTai) { this.tenDeTai = tenDeTai; }
    public String getGvHuongDan() { return gvHuongDan; }
    public void setGvHuongDan(String gvHuongDan) { this.gvHuongDan = gvHuongDan; }
    public BigDecimal getDiemHuongDan() { return diemHuongDan; }
    public void setDiemHuongDan(BigDecimal diemHuongDan) { this.diemHuongDan = diemHuongDan; }
    public BigDecimal getDiemPhanBien() { return diemPhanBien; }
    public void setDiemPhanBien(BigDecimal diemPhanBien) { this.diemPhanBien = diemPhanBien; }
    public BigDecimal getDiemHoiDong() { return diemHoiDong; }
    public void setDiemHoiDong(BigDecimal diemHoiDong) { this.diemHoiDong = diemHoiDong; }
    public BigDecimal getDiemTrungBinh() { return diemTrungBinh; }
    public void setDiemTrungBinh(BigDecimal diemTrungBinh) { this.diemTrungBinh = diemTrungBinh; }
    public Integer getHoiDongId() { return hoiDongId; }
    public void setHoiDongId(Integer hoiDongId) { this.hoiDongId = hoiDongId; }
    public String getTenHoiDong() { return tenHoiDong; }
    public void setTenHoiDong(String tenHoiDong) { this.tenHoiDong = tenHoiDong; }
    public String getDiaDiem() { return diaDiem; }
    public void setDiaDiem(String diaDiem) { this.diaDiem = diaDiem; }
    public LocalDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(LocalDateTime thoiGian) { this.thoiGian = thoiGian; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public BigDecimal getDiemBaoVe() { return diemBaoVe; }
    public void setDiemBaoVe(BigDecimal diemBaoVe) { this.diemBaoVe = diemBaoVe; }
    public String getKetQuaBaoVe() { return ketQuaBaoVe; }
    public void setKetQuaBaoVe(String ketQuaBaoVe) { this.ketQuaBaoVe = ketQuaBaoVe; }
    public String getNhanXetHoiDong() { return nhanXetHoiDong; }
    public void setNhanXetHoiDong(String nhanXetHoiDong) { this.nhanXetHoiDong = nhanXetHoiDong; }
}
