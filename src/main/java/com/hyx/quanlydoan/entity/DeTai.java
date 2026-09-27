package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "de_tai")
public class DeTai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "de_tai_id")
    private Integer deTaiId;

    @Column(name = "ma_de_tai", length = 20, nullable = false, unique = true)
    private String maDeTai;

    @Column(name = "ten_de_tai", length = 255, nullable = false)
    private String tenDeTai;

    @Column(name = "mo_ta", columnDefinition = "TEXT")
    private String moTa;

    @Column(name = "linh_vuc", length = 100)
    private String linhVuc;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "giang_vien_huong_dan_id")
    private GiangVien giangVienHuongDan;

    @Column(name = "trang_thai", length = 30, nullable = false)
    private String trangThai = "MOI_TAO"; // MOI_TAO, CHO_DUYET, DA_DUYET, DA_DANG_KY, DANG_THUC_HIEN, HOAN_THANH

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public DeTai() {
    }

    public DeTai(String maDeTai, String tenDeTai, String moTa, String linhVuc, GiangVien giangVienHuongDan, String trangThai) {
        this.maDeTai = maDeTai;
        this.tenDeTai = tenDeTai;
        this.moTa = moTa;
        this.linhVuc = linhVuc;
        this.giangVienHuongDan = giangVienHuongDan;
        this.trangThai = (trangThai != null) ? trangThai : "MOI_TAO";
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (trangThai == null) {
            trangThai = "MOI_TAO";
        }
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

    public GiangVien getGiangVienHuongDan() {
        return giangVienHuongDan;
    }

    public void setGiangVienHuongDan(GiangVien giangVienHuongDan) {
        this.giangVienHuongDan = giangVienHuongDan;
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
}
