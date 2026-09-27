package com.hyx.quanlydoan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class DeTaiDto {

    private Integer deTaiId;

    @NotBlank(message = "Mã đề tài không được để trống")
    @Size(max = 20, message = "Mã đề tài tối đa 20 ký tự")
    private String maDeTai;

    @NotBlank(message = "Tên đề tài không được để trống")
    @Size(max = 255, message = "Tên đề tài tối đa 255 ký tự")
    private String tenDeTai;

    private String moTa;

    @Size(max = 100, message = "Lĩnh vực tối đa 100 ký tự")
    private String linhVuc;

    private Integer giangVienHuongDanId;
    private String tenGiangVienHuongDan;
    private String hocViGiangVien;
    private Integer khoaId;
    private String tenKhoa;

    private String trangThai = "MOI_TAO"; // MOI_TAO, CHO_DUYET, DA_DUYET, DA_DANG_KY, DANG_THUC_HIEN, HOAN_THANH
    private LocalDateTime createdAt;

    // Thông tin sinh viên thực hiện (nếu đã có hồ sơ)
    private Integer sinhVienId;
    private String maSinhVien;
    private String tenSinhVien;
    private String lopSinhVien;
    private long soHoSo;

    public DeTaiDto() {
    }

    public DeTaiDto(Integer deTaiId, String maDeTai, String tenDeTai, String moTa, String linhVuc, Integer giangVienHuongDanId, String trangThai) {
        this.deTaiId = deTaiId;
        this.maDeTai = maDeTai;
        this.tenDeTai = tenDeTai;
        this.moTa = moTa;
        this.linhVuc = linhVuc;
        this.giangVienHuongDanId = giangVienHuongDanId;
        this.trangThai = (trangThai != null) ? trangThai : "MOI_TAO";
    }

    // Getters and Setters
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

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getLinhVuc() {
        return linhVuc;
    }

    public void setLinhVuc(String linhVuc) {
        this.linhVuc = linhVuc;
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

    public String getHocViGiangVien() {
        return hocViGiangVien;
    }

    public void setHocViGiangVien(String hocViGiangVien) {
        this.hocViGiangVien = hocViGiangVien;
    }

    public Integer getKhoaId() {
        return khoaId;
    }

    public void setKhoaId(Integer khoaId) {
        this.khoaId = khoaId;
    }

    public String getTenKhoa() {
        return tenKhoa;
    }

    public void setTenKhoa(String tenKhoa) {
        this.tenKhoa = tenKhoa;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getSinhVienId() {
        return sinhVienId;
    }

    public void setSinhVienId(Integer sinhVienId) {
        this.sinhVienId = sinhVienId;
    }

    public String getMaSinhVien() {
        return maSinhVien;
    }

    public void setMaSinhVien(String maSinhVien) {
        this.maSinhVien = maSinhVien;
    }

    public String getTenSinhVien() {
        return tenSinhVien;
    }

    public void setTenSinhVien(String tenSinhVien) {
        this.tenSinhVien = tenSinhVien;
    }

    public String getLopSinhVien() {
        return lopSinhVien;
    }

    public void setLopSinhVien(String lopSinhVien) {
        this.lopSinhVien = lopSinhVien;
    }

    public long getSoHoSo() {
        return soHoSo;
    }

    public void setSoHoSo(long soHoSo) {
        this.soHoSo = soHoSo;
    }
}
