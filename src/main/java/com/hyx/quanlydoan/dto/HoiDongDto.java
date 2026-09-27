package com.hyx.quanlydoan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class HoiDongDto {

    private Integer hoiDongId;

    @NotBlank(message = "Mã hội đồng không được để trống")
    @Size(max = 30, message = "Mã hội đồng tối đa 30 ký tự")
    private String maHoiDong;

    @NotBlank(message = "Tên hội đồng không được để trống")
    @Size(max = 100, message = "Tên hội đồng tối đa 100 ký tự")
    private String tenHoiDong;

    private String diaDiem;
    private String moTa;
    private String trangThai = "CHUA_BAO_VE"; // CHUA_BAO_VE, DANG_BAO_VE, DA_HOAN_THANH

    // Tóm tắt nhân sự hội đồng
    private String tenChuTich;
    private String tenThuKy;
    private int soLuongThanhVien;
    private int soLuongSinhVien;

    private String vaiTroCuaToi; // Vai trò của giảng viên hiện tại trong hội đồng (CHU_TICH, THU_KY, UY_VIEN)

    private List<ThanhVienDto> danhSachThanhVien = new ArrayList<>();

    public static class ThanhVienDto {
        private Integer thanhVienHoiDongId;
        private Integer giangVienId;
        private String maGiangVien;
        private String hoTen;
        private String hocVi;
        private String tenKhoa;
        private String vaiTro; // CHU_TICH, THU_KY, UY_VIEN

        public ThanhVienDto() {}

        public ThanhVienDto(Integer thanhVienHoiDongId, Integer giangVienId, String maGiangVien, String hoTen, String hocVi, String tenKhoa, String vaiTro) {
            this.thanhVienHoiDongId = thanhVienHoiDongId;
            this.giangVienId = giangVienId;
            this.maGiangVien = maGiangVien;
            this.hoTen = hoTen;
            this.hocVi = hocVi;
            this.tenKhoa = tenKhoa;
            this.vaiTro = vaiTro;
        }

        public Integer getThanhVienHoiDongId() { return thanhVienHoiDongId; }
        public void setThanhVienHoiDongId(Integer thanhVienHoiDongId) { this.thanhVienHoiDongId = thanhVienHoiDongId; }
        public Integer getGiangVienId() { return giangVienId; }
        public void setGiangVienId(Integer giangVienId) { this.giangVienId = giangVienId; }
        public String getMaGiangVien() { return maGiangVien; }
        public void setMaGiangVien(String maGiangVien) { this.maGiangVien = maGiangVien; }
        public String getHoTen() { return hoTen; }
        public void setHoTen(String hoTen) { this.hoTen = hoTen; }
        public String getHocVi() { return hocVi; }
        public void setHocVi(String hocVi) { this.hocVi = hocVi; }
        public String getTenKhoa() { return tenKhoa; }
        public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }
        public String getVaiTro() { return vaiTro; }
        public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }
    }

    public HoiDongDto() {
    }

    public HoiDongDto(Integer hoiDongId, String maHoiDong, String tenHoiDong, String diaDiem, String moTa, String trangThai) {
        this.hoiDongId = hoiDongId;
        this.maHoiDong = maHoiDong;
        this.tenHoiDong = tenHoiDong;
        this.diaDiem = diaDiem;
        this.moTa = moTa;
        this.trangThai = trangThai;
    }

    // Getters and Setters
    public Integer getHoiDongId() { return hoiDongId; }
    public void setHoiDongId(Integer hoiDongId) { this.hoiDongId = hoiDongId; }
    public String getMaHoiDong() { return maHoiDong; }
    public void setMaHoiDong(String maHoiDong) { this.maHoiDong = maHoiDong; }
    public String getTenHoiDong() { return tenHoiDong; }
    public void setTenHoiDong(String tenHoiDong) { this.tenHoiDong = tenHoiDong; }
    public String getDiaDiem() { return diaDiem; }
    public void setDiaDiem(String diaDiem) { this.diaDiem = diaDiem; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getTenChuTich() { return tenChuTich; }
    public void setTenChuTich(String tenChuTich) { this.tenChuTich = tenChuTich; }
    public String getTenThuKy() { return tenThuKy; }
    public void setTenThuKy(String tenThuKy) { this.tenThuKy = tenThuKy; }
    public int getSoLuongThanhVien() { return soLuongThanhVien; }
    public void setSoLuongThanhVien(int soLuongThanhVien) { this.soLuongThanhVien = soLuongThanhVien; }
    public int getSoLuongSinhVien() { return soLuongSinhVien; }
    public void setSoLuongSinhVien(int soLuongSinhVien) { this.soLuongSinhVien = soLuongSinhVien; }
    public String getVaiTroCuaToi() { return vaiTroCuaToi; }
    public void setVaiTroCuaToi(String vaiTroCuaToi) { this.vaiTroCuaToi = vaiTroCuaToi; }
    public List<ThanhVienDto> getDanhSachThanhVien() { return danhSachThanhVien; }
    public void setDanhSachThanhVien(List<ThanhVienDto> danhSachThanhVien) { this.danhSachThanhVien = danhSachThanhVien; }
}
