package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "hoi_dong")
public class HoiDong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hoi_dong_id")
    private Integer hoiDongId;

    @Column(name = "ma_hoi_dong", length = 30, nullable = false, unique = true)
    private String maHoiDong;

    @Column(name = "ten_hoi_dong", length = 100, nullable = false)
    private String tenHoiDong;

    @Column(name = "dia_diem", length = 255)
    private String diaDiem;

    @Column(name = "mo_ta", columnDefinition = "TEXT")
    private String moTa;

    @Column(name = "trang_thai", length = 30, nullable = false)
    private String trangThai = "CHUA_BAO_VE"; // CHUA_BAO_VE, DANG_BAO_VE, DA_HOAN_THANH

    public HoiDong() {
    }

    public HoiDong(String maHoiDong, String tenHoiDong, String diaDiem, String moTa, String trangThai) {
        this.maHoiDong = maHoiDong;
        this.tenHoiDong = tenHoiDong;
        this.diaDiem = diaDiem;
        this.moTa = moTa;
        this.trangThai = (trangThai != null) ? trangThai : "CHUA_BAO_VE";
    }

    @PrePersist
    public void prePersist() {
        if (trangThai == null) {
            trangThai = "CHUA_BAO_VE";
        }
    }

    // Getters and Setters
    public Integer getHoiDongId() {
        return hoiDongId;
    }

    public void setHoiDongId(Integer hoiDongId) {
        this.hoiDongId = hoiDongId;
    }

    public String getMaHoiDong() {
        return maHoiDong;
    }

    public void setMaHoiDong(String maHoiDong) {
        this.maHoiDong = maHoiDong;
    }

    public String getTenHoiDong() {
        return tenHoiDong;
    }

    public void setTenHoiDong(String tenHoiDong) {
        this.tenHoiDong = tenHoiDong;
    }

    public String getDiaDiem() {
        return diaDiem;
    }

    public void setDiaDiem(String diaDiem) {
        this.diaDiem = diaDiem;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
