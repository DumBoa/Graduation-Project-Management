package com.hyx.quanlydoan.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class KetQuaBaoVeDto {

    private Integer ketQuaBaoVeId;
    private Integer lichBaoVeId;

    // Sinh viên & Đề tài
    private String tenSinhVien;
    private String maSinhVien;
    private String lopSinhVien;
    private String tenDeTai;
    private String maDeTai;
    private String gvHuongDan;
    private String tenHoiDong;
    private LocalDateTime thoiGianBaoVe;

    // Điểm & Kết quả
    private BigDecimal diemHuongDan;
    private BigDecimal diemPhanBien;
    private BigDecimal diemHoiDong;
    private BigDecimal diem; // Điểm trung bình cộng ĐATN
    private String nhanXet;
    private String ketQua; // DAT, KHONG_DAT
    private String fileKetQua;
    private LocalDateTime ngayCapNhat;
    private String xepLoai; // XUAT_SAC, GIOI, KHA, TRUNG_BINH, KHONG_DAT

    public KetQuaBaoVeDto() {
    }

    public KetQuaBaoVeDto(Integer ketQuaBaoVeId, Integer lichBaoVeId, BigDecimal diem, String nhanXet, String ketQua, String fileKetQua) {
        this.ketQuaBaoVeId = ketQuaBaoVeId;
        this.lichBaoVeId = lichBaoVeId;
        this.diem = diem;
        this.nhanXet = nhanXet;
        this.ketQua = ketQua;
        this.fileKetQua = fileKetQua;
    }

    // Getters and Setters
    public Integer getKetQuaBaoVeId() { return ketQuaBaoVeId; }
    public void setKetQuaBaoVeId(Integer ketQuaBaoVeId) { this.ketQuaBaoVeId = ketQuaBaoVeId; }
    public Integer getLichBaoVeId() { return lichBaoVeId; }
    public void setLichBaoVeId(Integer lichBaoVeId) { this.lichBaoVeId = lichBaoVeId; }
    public String getTenSinhVien() { return tenSinhVien; }
    public void setTenSinhVien(String tenSinhVien) { this.tenSinhVien = tenSinhVien; }
    public String getMaSinhVien() { return maSinhVien; }
    public void setMaSinhVien(String maSinhVien) { this.maSinhVien = maSinhVien; }
    public String getLopSinhVien() { return lopSinhVien; }
    public void setLopSinhVien(String lopSinhVien) { this.lopSinhVien = lopSinhVien; }
    public String getTenDeTai() { return tenDeTai; }
    public void setTenDeTai(String tenDeTai) { this.tenDeTai = tenDeTai; }
    public String getMaDeTai() { return maDeTai; }
    public void setMaDeTai(String maDeTai) { this.maDeTai = maDeTai; }
    public String getGvHuongDan() { return gvHuongDan; }
    public void setGvHuongDan(String gvHuongDan) { this.gvHuongDan = gvHuongDan; }
    public BigDecimal getDiemHuongDan() { return diemHuongDan; }
    public void setDiemHuongDan(BigDecimal diemHuongDan) { this.diemHuongDan = diemHuongDan; }
    public BigDecimal getDiemPhanBien() { return diemPhanBien; }
    public void setDiemPhanBien(BigDecimal diemPhanBien) { this.diemPhanBien = diemPhanBien; }
    public BigDecimal getDiemHoiDong() { return diemHoiDong; }
    public void setDiemHoiDong(BigDecimal diemHoiDong) { this.diemHoiDong = diemHoiDong; }
    public String getTenHoiDong() { return tenHoiDong; }
    public void setTenHoiDong(String tenHoiDong) { this.tenHoiDong = tenHoiDong; }
    public LocalDateTime getThoiGianBaoVe() { return thoiGianBaoVe; }
    public void setThoiGianBaoVe(LocalDateTime thoiGianBaoVe) { this.thoiGianBaoVe = thoiGianBaoVe; }
    public BigDecimal getDiem() { return diem; }
    public void setDiem(BigDecimal diem) { this.diem = diem; }
    public String getNhanXet() { return nhanXet; }
    public void setNhanXet(String nhanXet) { this.nhanXet = nhanXet; }
    public String getKetQua() { return ketQua; }
    public void setKetQua(String ketQua) { this.ketQua = ketQua; }
    public String getFileKetQua() { return fileKetQua; }
    public void setFileKetQua(String fileKetQua) { this.fileKetQua = fileKetQua; }
    public LocalDateTime getNgayCapNhat() { return ngayCapNhat; }
    public void setNgayCapNhat(LocalDateTime ngayCapNhat) { this.ngayCapNhat = ngayCapNhat; }
    public String getXepLoai() { return xepLoai; }
    public void setXepLoai(String xepLoai) { this.xepLoai = xepLoai; }
}
