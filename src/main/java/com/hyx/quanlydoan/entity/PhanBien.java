package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "phan_bien", uniqueConstraints = {
    @UniqueConstraint(name = "uk_phan_bien_ho_so_giang_vien", columnNames = {"ho_so_id", "giang_vien_id"})
})
public class PhanBien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "phan_bien_id")
    private Integer phanBienId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ho_so_id", nullable = false)
    private HoSo hoSo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "giang_vien_id", nullable = false)
    private GiangVien giangVien;

    @Column(name = "nhan_xet", columnDefinition = "TEXT")
    private String nhanXet;

    @Column(name = "diem", precision = 4, scale = 2)
    private BigDecimal diem;

    @Column(name = "file_phan_bien", length = 500)
    private String filePhanBien;

    @Column(name = "ngay_phan_bien")
    private LocalDateTime ngayPhanBien;

    public PhanBien() {
    }

    public PhanBien(HoSo hoSo, GiangVien giangVien, String nhanXet, BigDecimal diem, String filePhanBien) {
        this.hoSo = hoSo;
        this.giangVien = giangVien;
        this.nhanXet = nhanXet;
        this.diem = diem;
        this.filePhanBien = filePhanBien;
        this.ngayPhanBien = LocalDateTime.now();
    }

    // Getters and Setters
    public Integer getPhanBienId() {
        return phanBienId;
    }

    public void setPhanBienId(Integer phanBienId) {
        this.phanBienId = phanBienId;
    }

    public HoSo getHoSo() {
        return hoSo;
    }

    public void setHoSo(HoSo hoSo) {
        this.hoSo = hoSo;
    }

    public GiangVien getGiangVien() {
        return giangVien;
    }

    public void setGiangVien(GiangVien giangVien) {
        this.giangVien = giangVien;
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
}
