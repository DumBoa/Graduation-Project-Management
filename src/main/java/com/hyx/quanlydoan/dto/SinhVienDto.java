package com.hyx.quanlydoan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SinhVienDto {

    private Integer sinhVienId;

    @NotBlank(message = "Mã sinh viên không được để trống")
    @Size(max = 20, message = "Mã sinh viên tối đa 20 ký tự")
    private String maSinhVien;

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String hoTen;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 100, message = "Email tối đa 100 ký tự")
    private String email;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String soDienThoai;

    @Size(max = 50, message = "Lớp tối đa 50 ký tự")
    private String lop;

    @NotNull(message = "Vui lòng chọn Khoa / Bộ môn")
    private Integer khoaBoMonId;

    private String tenKhoa;
    private String tenDangNhap;
    private String matKhau;
    private Boolean trangThaiTaiKhoan = true;

    // Thông tin phục vụ xem chi tiết đồ án (UC 2.5)
    private long soHoSo;
    private String maDeTai;
    private String tenDeTai;
    private String trangThaiHoSo;
    private String gvHuongDan;

    public SinhVienDto() {
    }

    public SinhVienDto(Integer sinhVienId, String maSinhVien, String hoTen, String email, String soDienThoai, String lop, Integer khoaBoMonId) {
        this.sinhVienId = sinhVienId;
        this.maSinhVien = maSinhVien;
        this.hoTen = hoTen;
        this.email = email;
        this.soDienThoai = soDienThoai;
        this.lop = lop;
        this.khoaBoMonId = khoaBoMonId;
    }

    // Getters and Setters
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

    public String getLop() {
        return lop;
    }

    public void setLop(String lop) {
        this.lop = lop;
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

    public long getSoHoSo() {
        return soHoSo;
    }

    public void setSoHoSo(long soHoSo) {
        this.soHoSo = soHoSo;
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

    public String getTrangThaiHoSo() {
        return trangThaiHoSo;
    }

    public void setTrangThaiHoSo(String trangThaiHoSo) {
        this.trangThaiHoSo = trangThaiHoSo;
    }

    public String getGvHuongDan() {
        return gvHuongDan;
    }

    public void setGvHuongDan(String gvHuongDan) {
        this.gvHuongDan = gvHuongDan;
    }
}
