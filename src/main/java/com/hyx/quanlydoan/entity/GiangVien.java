package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "giang_vien")
public class GiangVien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "giang_vien_id")
    private Integer giangVienId;

    @Column(name = "ma_giang_vien", length = 20, nullable = false, unique = true)
    private String maGiangVien;

    @Column(name = "ho_ten", length = 100, nullable = false)
    private String hoTen;

    @Column(name = "email", length = 100, unique = true)
    private String email;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "hoc_vi", length = 50)
    private String hocVi; // Tiến sĩ, Thạc sĩ, PGS.TS,...

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "khoa_bo_mon_id")
    private KhoaBoMon khoaBoMon;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tai_khoan_id", unique = true)
    private TaiKhoan taiKhoan;

    public GiangVien() {
    }

    public GiangVien(String maGiangVien, String hoTen, String email, String soDienThoai, String hocVi, KhoaBoMon khoaBoMon, TaiKhoan taiKhoan) {
        this.maGiangVien = maGiangVien;
        this.hoTen = hoTen;
        this.email = email;
        this.soDienThoai = soDienThoai;
        this.hocVi = hocVi;
        this.khoaBoMon = khoaBoMon;
        this.taiKhoan = taiKhoan;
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

    public KhoaBoMon getKhoaBoMon() {
        return khoaBoMon;
    }

    public void setKhoaBoMon(KhoaBoMon khoaBoMon) {
        this.khoaBoMon = khoaBoMon;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public void setTaiKhoan(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
    }
}
