package com.hyx.quanlydoan.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class HoSoDto {

    private Integer hoSoId;
    private Integer sinhVienId;
    private String tenSinhVien;
    private String maSinhVien;
    private String lopSinhVien;
    private String emailSinhVien;

    private Integer deTaiId;
    private String maDeTai;
    private String tenDeTai;

    private String loai = "DO_AN"; // DO_AN, KHOA_LUAN
    private String filePath;
    private LocalDateTime ngayNop;
    private String trangThai = "CHO_DUYET"; // CHO_DUYET, DA_DUYET, YEU_CAU_CHINH_SUA, DANG_PHAN_BIEN, DA_PHAN_BIEN, CHO_BAO_VE, DA_BAO_VE, HOAN_THANH
    private BigDecimal diemHuongDan;
    private String ghiChu;

    private Integer nguoiDuyetId;
    private String tenNguoiDuyet;
    private String hocViNguoiDuyet;

    private Integer giangVienHuongDanId;
    private String tenGiangVienHuongDan;
    private String hocViGiangVienHuongDan;
    private Integer khoaBoMonId;
    private String tenKhoa;

    public HoSoDto() {
    }

    public HoSoDto(Integer hoSoId, Integer sinhVienId, Integer deTaiId, String loai, String filePath, String trangThai, String ghiChu) {
        this.hoSoId = hoSoId;
        this.sinhVienId = sinhVienId;
        this.deTaiId = deTaiId;
        this.loai = loai;
        this.filePath = filePath;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    // Getters and Setters
    public Integer getHoSoId() {
        return hoSoId;
    }

    public void setHoSoId(Integer hoSoId) {
        this.hoSoId = hoSoId;
    }

    public Integer getSinhVienId() {
        return sinhVienId;
    }

    public void setSinhVienId(Integer sinhVienId) {
        this.sinhVienId = sinhVienId;
    }

    public String getTenSinhVien() {
        return tenSinhVien;
    }

    public void setTenSinhVien(String tenSinhVien) {
        this.tenSinhVien = tenSinhVien;
    }

    public String getMaSinhVien() {
        return maSinhVien;
    }

    public void setMaSinhVien(String maSinhVien) {
        this.maSinhVien = maSinhVien;
    }

    public String getLopSinhVien() {
        return lopSinhVien;
    }

    public void setLopSinhVien(String lopSinhVien) {
        this.lopSinhVien = lopSinhVien;
    }

    public String getEmailSinhVien() {
        return emailSinhVien;
    }

    public void setEmailSinhVien(String emailSinhVien) {
        this.emailSinhVien = emailSinhVien;
    }

    public Integer getDeTaiId() {
        return deTaiId;
    }

    public void setDeTaiId(Integer deTaiId) {
        this.deTaiId = deTaiId;
    }

    public String getMaDeTai() {
        return maDeTai;
    }

    public void setMaDeTai(String maDeTai) {
        this.maDeTai = maDeTai;
    }

    public String getTenDeTai() {
        return tenDeTai;
    }

    public void setTenDeTai(String tenDeTai) {
        this.tenDeTai = tenDeTai;
    }

    public String getLoai() {
        return loai;
    }

    public void setLoai(String loai) {
        this.loai = loai;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public LocalDateTime getNgayNop() {
        return ngayNop;
    }

    public void setNgayNop(LocalDateTime ngayNop) {
        this.ngayNop = ngayNop;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public BigDecimal getDiemHuongDan() {
        return diemHuongDan;
    }

    public void setDiemHuongDan(BigDecimal diemHuongDan) {
        this.diemHuongDan = diemHuongDan;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public Integer getNguoiDuyetId() {
        return nguoiDuyetId;
    }

    public void setNguoiDuyetId(Integer nguoiDuyetId) {
        this.nguoiDuyetId = nguoiDuyetId;
    }

    public String getTenNguoiDuyet() {
        return tenNguoiDuyet;
    }

    public void setTenNguoiDuyet(String tenNguoiDuyet) {
        this.tenNguoiDuyet = tenNguoiDuyet;
    }

    public String getHocViNguoiDuyet() {
        return hocViNguoiDuyet;
    }

    public void setHocViNguoiDuyet(String hocViNguoiDuyet) {
        this.hocViNguoiDuyet = hocViNguoiDuyet;
    }

    public Integer getGiangVienHuongDanId() {
        return giangVienHuongDanId;
    }

    public void setGiangVienHuongDanId(Integer giangVienHuongDanId) {
        this.giangVienHuongDanId = giangVienHuongDanId;
    }

    public String getTenGiangVienHuongDan() {
        return tenGiangVienHuongDan;
    }

    public void setTenGiangVienHuongDan(String tenGiangVienHuongDan) {
        this.tenGiangVienHuongDan = tenGiangVienHuongDan;
    }

    public String getHocViGiangVienHuongDan() {
        return hocViGiangVienHuongDan;
    }

    public void setHocViGiangVienHuongDan(String hocViGiangVienHuongDan) {
        this.hocViGiangVienHuongDan = hocViGiangVienHuongDan;
    }

    public Integer getKhoaBoMonId() {
        return khoaBoMonId;
    }

    public void setKhoaBoMonId(Integer khoaBoMonId) {
        this.khoaBoMonId = khoaBoMonId;
    }

    public String getTenKhoa() {
        return tenKhoa;
    }

    public void setTenKhoa(String tenKhoa) {
        this.tenKhoa = tenKhoa;
    }
}
