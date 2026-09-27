package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "thanh_vien_hoi_dong", uniqueConstraints = {
    @UniqueConstraint(name = "uk_thanh_vien_hoi_dong", columnNames = {"hoi_dong_id", "giang_vien_id"})
})
public class ThanhVienHoiDong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "thanh_vien_hoi_dong_id")
    private Integer thanhVienHoiDongId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hoi_dong_id", nullable = false)
    private HoiDong hoiDong;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "giang_vien_id", nullable = false)
    private GiangVien giangVien;

    @Column(name = "vai_tro", length = 30, nullable = false)
    private String vaiTro; // CHU_TICH, THU_KY, UY_VIEN

    public ThanhVienHoiDong() {
    }

    public ThanhVienHoiDong(HoiDong hoiDong, GiangVien giangVien, String vaiTro) {
        this.hoiDong = hoiDong;
        this.giangVien = giangVien;
        this.vaiTro = vaiTro;
    }

    // Getters and Setters
    public Integer getThanhVienHoiDongId() {
        return thanhVienHoiDongId;
    }

    public void setThanhVienHoiDongId(Integer thanhVienHoiDongId) {
        this.thanhVienHoiDongId = thanhVienHoiDongId;
    }

    public HoiDong getHoiDong() {
        return hoiDong;
    }

    public void setHoiDong(HoiDong hoiDong) {
        this.hoiDong = hoiDong;
    }

    public GiangVien getGiangVien() {
        return giangVien;
    }

    public void setGiangVien(GiangVien giangVien) {
        this.giangVien = giangVien;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }
}
