package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lich_bao_ve", uniqueConstraints = {
    @UniqueConstraint(name = "uk_lich_bao_ve_ho_so", columnNames = {"ho_so_id"})
})
public class LichBaoVe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lich_bao_ve_id")
    private Integer lichBaoVeId;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ho_so_id", nullable = false, unique = true)
    private HoSo hoSo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hoi_dong_id", nullable = false)
    private HoiDong hoiDong;

    @Column(name = "thoi_gian", nullable = false)
    private LocalDateTime thoiGian;

    @Column(name = "dia_diem", length = 255)
    private String diaDiem;

    @Column(name = "trang_thai", length = 30, nullable = false)
    private String trangThai = "DA_LEN_LICH"; // DA_LEN_LICH, DANG_DIEN_RA, DA_HOAN_THANH, HUY

    @Column(name = "ghi_chu", columnDefinition = "TEXT")
    private String ghiChu;

    public LichBaoVe() {
    }

    public LichBaoVe(HoSo hoSo, HoiDong hoiDong, LocalDateTime thoiGian, String diaDiem, String trangThai, String ghiChu) {
        this.hoSo = hoSo;
        this.hoiDong = hoiDong;
        this.thoiGian = thoiGian;
        this.diaDiem = diaDiem;
        this.trangThai = (trangThai != null) ? trangThai : "DA_LEN_LICH";
        this.ghiChu = ghiChu;
    }

    @PrePersist
    public void prePersist() {
        if (trangThai == null) {
            trangThai = "DA_LEN_LICH";
        }
    }

    // Getters and Setters
    public Integer getLichBaoVeId() {
        return lichBaoVeId;
    }

    public void setLichBaoVeId(Integer lichBaoVeId) {
        this.lichBaoVeId = lichBaoVeId;
    }

    public HoSo getHoSo() {
        return hoSo;
    }

    public void setHoSo(HoSo hoSo) {
        this.hoSo = hoSo;
    }

    public HoiDong getHoiDong() {
        return hoiDong;
    }

    public void setHoiDong(HoiDong hoiDong) {
        this.hoiDong = hoiDong;
    }

    public LocalDateTime getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(LocalDateTime thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getDiaDiem() {
        return diaDiem;
    }

    public void setDiaDiem(String diaDiem) {
        this.diaDiem = diaDiem;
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
}
