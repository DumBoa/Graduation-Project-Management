package com.hyx.quanlydoan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class KhoaBoMonDto {

    private Integer khoaBoMonId;

    @NotBlank(message = "Mã khoa không được để trống")
    @Size(max = 20, message = "Mã khoa không được quá 20 ký tự")
    private String maKhoa;

    @NotBlank(message = "Tên khoa không được để trống")
    @Size(max = 100, message = "Tên khoa không được quá 100 ký tự")
    private String tenKhoa;

    private String moTa;

    // Thống kê liên quan (dùng để hiển thị lên bảng)
    private long soLuongGiangVien;
    private long soLuongSinhVien;

    public KhoaBoMonDto() {
    }

    public KhoaBoMonDto(Integer khoaBoMonId, String maKhoa, String tenKhoa, String moTa) {
        this.khoaBoMonId = khoaBoMonId;
        this.maKhoa = maKhoa;
        this.tenKhoa = tenKhoa;
        this.moTa = moTa;
    }

    public Integer getKhoaBoMonId() {
        return khoaBoMonId;
    }

    public void setKhoaBoMonId(Integer khoaBoMonId) {
        this.khoaBoMonId = khoaBoMonId;
    }

    public String getMaKhoa() {
        return maKhoa;
    }

    public void setMaKhoa(String maKhoa) {
        this.maKhoa = maKhoa;
    }

    public String getTenKhoa() {
        return tenKhoa;
    }

    public void setTenKhoa(String tenKhoa) {
        this.tenKhoa = tenKhoa;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public long getSoLuongGiangVien() {
        return soLuongGiangVien;
    }

    public void setSoLuongGiangVien(long soLuongGiangVien) {
        this.soLuongGiangVien = soLuongGiangVien;
    }

    public long getSoLuongSinhVien() {
        return soLuongSinhVien;
    }

    public void setSoLuongSinhVien(long soLuongSinhVien) {
        this.soLuongSinhVien = soLuongSinhVien;
    }
}
