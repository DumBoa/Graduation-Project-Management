package com.hyx.quanlydoan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class GiangVienDto {

    private Integer giangVienId;

    @NotBlank(message = "Mã giảng viên không được để trống")
    @Size(max = 20, message = "Mã giảng viên tối đa 20 ký tự")
    private String maGiangVien;

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String hoTen;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 100, message = "Email tối đa 100 ký tự")
    private String email;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String soDienThoai;

    private String hocVi = "Thạc sĩ"; // Tiến sĩ, Thạc sĩ, PGS.TS, GS.TS,...

    @NotNull(message = "Vui lòng chọn Khoa / Bộ môn")
    private Integer khoaBoMonId;

    private String tenKhoa;
    private String tenDangNhap;
    private String matKhau;
    private Boolean trangThaiTaiKhoan = true;

    // Thống kê liên quan
    private long soDeTaiHuongDan;
    private long soHoSoPhanBien;
    private long soHoiDongThamGia;
    private java.util.List<String> danhSachDeTai = new java.util.ArrayList<>();

    public GiangVienDto() {
    }

    public GiangVienDto(Integer giangVienId, String maGiangVien, String hoTen, String email, String soDienThoai, String hocVi, Integer khoaBoMonId) {
        this.giangVienId = giangVienId;
        this.maGiangVien = maGiangVien;
        this.hoTen = hoTen;
        this.email = email;
        this.soDienThoai = soDienThoai;
        this.hocVi = hocVi;
        this.khoaBoMonId = khoaBoMonId;
    }

    // Getters and Setters
    public Integer getGiangVienId() {
        return giangVienId;
    }

    public void setGiangVienId(Integer giangVienId) {
        this.giangVienId = giangVienId;
    }

    public String getMaGiangVien() {
        return maGiangVien;
    }

    public void setMaGiangVien(String maGiangVien) {
        this.maGiangVien = maGiangVien;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getHocVi() {
        return hocVi;
    }

    public void setHocVi(String hocVi) {
        this.hocVi = hocVi;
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

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public Boolean getTrangThaiTaiKhoan() {
        return trangThaiTaiKhoan;
    }

    public void setTrangThaiTaiKhoan(Boolean trangThaiTaiKhoan) {
        this.trangThaiTaiKhoan = trangThaiTaiKhoan;
    }

    public long getSoDeTaiHuongDan() {
        return soDeTaiHuongDan;
    }

    public void setSoDeTaiHuongDan(long soDeTaiHuongDan) {
        this.soDeTaiHuongDan = soDeTaiHuongDan;
    }

    public long getSoHoSoPhanBien() {
        return soHoSoPhanBien;
    }

    public void setSoHoSoPhanBien(long soHoSoPhanBien) {
        this.soHoSoPhanBien = soHoSoPhanBien;
    }

    public long getSoHoiDongThamGia() {
        return soHoiDongThamGia;
    }

    public void setSoHoiDongThamGia(long soHoiDongThamGia) {
        this.soHoiDongThamGia = soHoiDongThamGia;
    }

    public java.util.List<String> getDanhSachDeTai() {
        return danhSachDeTai;
    }

    public void setDanhSachDeTai(java.util.List<String> danhSachDeTai) {
        this.danhSachDeTai = danhSachDeTai;
    }
}
