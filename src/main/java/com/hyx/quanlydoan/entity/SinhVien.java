package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "sinh_vien")
public class SinhVien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sinh_vien_id")
    private Integer sinhVienId;

    @Column(name = "ma_sinh_vien", length = 20, nullable = false, unique = true)
    private String maSinhVien;

    @Column(name = "ho_ten", length = 100, nullable = false)
    private String hoTen;

    @Column(name = "email", length = 100, unique = true)
    private String email;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "lop", length = 50)
    private String lop;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "khoa_bo_mon_id")
    private KhoaBoMon khoaBoMon;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tai_khoan_id", unique = true)
    private TaiKhoan taiKhoan;

    public SinhVien() {
    }

    public SinhVien(String maSinhVien, String hoTen, String email, String soDienThoai, String lop, KhoaBoMon khoaBoMon, TaiKhoan taiKhoan) {
        this.maSinhVien = maSinhVien;
        this.hoTen = hoTen;
        this.email = email;
        this.soDienThoai = soDienThoai;
        this.lop = lop;
        this.khoaBoMon = khoaBoMon;
        this.taiKhoan = taiKhoan;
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
