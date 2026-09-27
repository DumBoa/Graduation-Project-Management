package com.hyx.quanlydoan.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ket_qua_bao_ve", uniqueConstraints = {
    @UniqueConstraint(name = "uk_ket_qua_lich_bao_ve", columnNames = {"lich_bao_ve_id"})
})
public class KetQuaBaoVe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ket_qua_bao_ve_id")
    private Integer ketQuaBaoVeId;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lich_bao_ve_id", nullable = false, unique = true)
    private LichBaoVe lichBaoVe;

    @Column(name = "diem", precision = 4, scale = 2)
    private BigDecimal diem;

    @Column(name = "nhan_xet", columnDefinition = "TEXT")
    private String nhanXet;

    @Column(name = "ket_qua", length = 30)
    private String ketQua; // DAT, KHONG_DAT

    @Column(name = "file_ket_qua", length = 500)
    private String fileKetQua;

    @Column(name = "ngay_cap_nhat")
    private LocalDateTime ngayCapNhat = LocalDateTime.now();

    public KetQuaBaoVe() {
    }

    public KetQuaBaoVe(LichBaoVe lichBaoVe, BigDecimal diem, String nhanXet, String ketQua, String fileKetQua) {
        this.lichBaoVe = lichBaoVe;
        this.diem = diem;
        this.nhanXet = nhanXet;
        this.ketQua = ketQua;
        this.fileKetQua = fileKetQua;
        this.ngayCapNhat = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (ngayCapNhat == null) {
            ngayCapNhat = LocalDateTime.now();
        }
    }

    // Getters and Setters
    public Integer getKetQuaBaoVeId() {
        return ketQuaBaoVeId;
    }

    public void setKetQuaBaoVeId(Integer ketQuaBaoVeId) {
        this.ketQuaBaoVeId = ketQuaBaoVeId;
    }

    public LichBaoVe getLichBaoVe() {
        return lichBaoVe;
    }

    public void setLichBaoVe(LichBaoVe lichBaoVe) {
        this.lichBaoVe = lichBaoVe;
    }

    public BigDecimal getDiem() {
        return diem;
    }

    public void setDiem(BigDecimal diem) {
        this.diem = diem;
    }

    public String getNhanXet() {
        return nhanXet;
    }

    public void setNhanXet(String nhanXet) {
        this.nhanXet = nhanXet;
    }

    public String getKetQua() {
        return ketQua;
    }

    public void setKetQua(String ketQua) {
        this.ketQua = ketQua;
    }

    public String getFileKetQua() {
        return fileKetQua;
    }

    public void setFileKetQua(String fileKetQua) {
        this.fileKetQua = fileKetQua;
    }

    public LocalDateTime getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }
}
