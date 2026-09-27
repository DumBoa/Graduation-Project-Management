package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "khoa_bo_mon")
public class KhoaBoMon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "khoa_bo_mon_id")
    private Integer khoaBoMonId;

    @Column(name = "ma_khoa", length = 20, nullable = false, unique = true)
    private String maKhoa;

    @Column(name = "ten_khoa", length = 100, nullable = false)
    private String tenKhoa;

    @Column(name = "mo_ta", columnDefinition = "TEXT")
    private String moTa;

    public KhoaBoMon() {
    }

    public KhoaBoMon(String maKhoa, String tenKhoa, String moTa) {
        this.maKhoa = maKhoa;
        this.tenKhoa = tenKhoa;
        this.moTa = moTa;
    }

    // Getters and Setters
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
}
