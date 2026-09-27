package com.hyx.quanlydoan.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PhanBienDto {

    private Integer phanBienId;

    // Thông tin Hồ sơ & Sinh viên
    private Integer hoSoId;
    private String maSinhVien;
    private String tenSinhVien;
    private String lopSinhVien;
    private String emailSinhVien;

    // Thông tin Đề tài & GVHD
    private Integer deTaiId;
    private String maDeTai;
    private String tenDeTai;
    private String filePathHoSo;
    private Integer gvHuongDanId;
    private String tenGvHuongDan;

    // Thông tin Giảng viên phản biện
    private Integer giangVienId;
    private String tenGiangVienPhanBien;
    private String hocViGiangVienPhanBien;
    private String emailGiangVienPhanBien;

    // Kết quả phản biện
    private String nhanXet;
    private BigDecimal diem;
    private String filePhanBien;
    private LocalDateTime ngayPhanBien;
    private String ketLuan; // DAT, KHONG_DAT, CHUA_CHAM

    public PhanBienDto() {
    }

    public PhanBienDto(Integer phanBienId, Integer hoSoId, Integer giangVienId, String nhanXet, BigDecimal diem, String filePhanBien) {
        this.phanBienId = phanBienId;
        this.hoSoId = hoSoId;
        this.giangVienId = giangVienId;
        this.nhanXet = nhanXet;
        this.diem = diem;
        this.filePhanBien = filePhanBien;
    }

    // Getters and Setters
    public Integer getPhanBienId() {
        return phanBienId;
    }

    public void setPhanBienId(Integer phanBienId) {
        this.phanBienId = phanBienId;
    }

    public Integer getHoSoId() {
        return hoSoId;
    }

    public void setHoSoId(Integer hoSoId) {
        this.hoSoId = hoSoId;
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

    public String getFilePathHoSo() {
        return filePathHoSo;
    }

    public void setFilePathHoSo(String filePathHoSo) {
        this.filePathHoSo = filePathHoSo;
    }

    public Integer getGvHuongDanId() {
        return gvHuongDanId;
    }

    public void setGvHuongDanId(Integer gvHuongDanId) {
        this.gvHuongDanId = gvHuongDanId;
    }

    public String getTenGvHuongDan() {
        return tenGvHuongDan;
    }

    public void setTenGvHuongDan(String tenGvHuongDan) {
        this.tenGvHuongDan = tenGvHuongDan;
    }

    public Integer getGiangVienId() {
        return giangVienId;
    }

    public void setGiangVienId(Integer giangVienId) {
        this.giangVienId = giangVienId;
    }

    public String getTenGiangVienPhanBien() {
        return tenGiangVienPhanBien;
    }

    public void setTenGiangVienPhanBien(String tenGiangVienPhanBien) {
        this.tenGiangVienPhanBien = tenGiangVienPhanBien;
    }

    public String getHocViGiangVienPhanBien() {
        return hocViGiangVienPhanBien;
    }

    public void setHocViGiangVienPhanBien(String hocViGiangVienPhanBien) {
        this.hocViGiangVienPhanBien = hocViGiangVienPhanBien;
    }

    public String getEmailGiangVienPhanBien() {
        return emailGiangVienPhanBien;
    }

    public void setEmailGiangVienPhanBien(String emailGiangVienPhanBien) {
        this.emailGiangVienPhanBien = emailGiangVienPhanBien;
    }

    public String getNhanXet() {
        return nhanXet;
    }

    public void setNhanXet(String nhanXet) {
        this.nhanXet = nhanXet;
    }

    public BigDecimal getDiem() {
        return diem;
    }

    public void setDiem(BigDecimal diem) {
        this.diem = diem;
    }

    public String getFilePhanBien() {
        return filePhanBien;
    }

    public void setFilePhanBien(String filePhanBien) {
        this.filePhanBien = filePhanBien;
    }

    public LocalDateTime getNgayPhanBien() {
        return ngayPhanBien;
    }

    public void setNgayPhanBien(LocalDateTime ngayPhanBien) {
        this.ngayPhanBien = ngayPhanBien;
    }

    public String getKetLuan() {
        return ketLuan;
    }

    public void setKetLuan(String ketLuan) {
        this.ketLuan = ketLuan;
    }
}
