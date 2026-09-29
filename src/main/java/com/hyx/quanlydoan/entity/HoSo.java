package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ho_so")
public class HoSo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ho_so_id")
    private Integer hoSoId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sinh_vien_id", nullable = false)
    private SinhVien sinhVien;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "de_tai_id", nullable = false)
    private DeTai deTai;

    @Column(name = "loai", length = 30, nullable = false)
    private String loai = "DO_AN"; // DO_AN, KHOA_LUAN

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "ngay_nop")
    private LocalDateTime ngayNop = LocalDateTime.now();

    @Column(name = "trang_thai", length = 30, nullable = false)
    private String trangThai = "CHO_DUYET"; // CHO_DUYET, DA_DUYET, YEU_CAU_CHINH_SUA, DANG_PHAN_BIEN, DA_PHAN_BIEN, CHO_BAO_VE, DA_BAO_VE, HOAN_THANH

    @Column(name = "diem_huong_dan", precision = 4, scale = 2)
    private BigDecimal diemHuongDan;

    @Column(name = "ghi_chu", columnDefinition = "TEXT")
    private String ghiChu;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "nguoi_duyet_id")
    private GiangVien nguoiDuyet;

    public HoSo() {
    }

    public HoSo(SinhVien sinhVien, DeTai deTai, String loai, String filePath, String trangThai, String ghiChu) {
        this.sinhVien = sinhVien;
        this.deTai = deTai;
        this.loai = loai;
        this.filePath = filePath;
        this.trangThai = (trangThai != null) ? trangThai : "CHO_DUYET";
        this.ghiChu = ghiChu;
        this.ngayNop = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (ngayNop == null) {
            ngayNop = LocalDateTime.now();
        }
        if (trangThai == null) {
            trangThai = "CHO_DUYET";
        }
        if (loai == null) {
            loai = "DO_AN";
        }
    }

    // Getters and Setters
    public Integer getHoSoId() {
        return hoSoId;
    }

    public void setHoSoId(Integer hoSoId) {
        this.hoSoId = hoSoId;
    }

    public SinhVien getSinhVien() {
        return sinhVien;
    }

    public void setSinhVien(SinhVien sinhVien) {
        this.sinhVien = sinhVien;
    }

    public DeTai getDeTai() {
        return deTai;
    }

    public void setDeTai(DeTai deTai) {
        this.deTai = deTai;
    }

    public String getLoai() {
        return loai;
    }

    public void setLoai(String loai) {
        this.loai = loai;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public LocalDateTime getNgayNop() {
        return ngayNop;
    }

    public void setNgayNop(LocalDateTime ngayNop) {
        this.ngayNop = ngayNop;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public BigDecimal getDiemHuongDan() {
        return diemHuongDan;
    }

    public void setDiemHuongDan(BigDecimal diemHuongDan) {
        this.diemHuongDan = diemHuongDan;
    }

    public GiangVien getNguoiDuyet() {
        return nguoiDuyet;
    }

    public void setNguoiDuyet(GiangVien nguoiDuyet) {
        this.nguoiDuyet = nguoiDuyet;
    }
}
