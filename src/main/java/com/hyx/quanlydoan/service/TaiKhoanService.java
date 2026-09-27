package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.TaiKhoanDto;

import java.util.List;

public interface TaiKhoanService {
    List<TaiKhoanDto> getAllTaiKhoan(String search, String vaiTro, Boolean trangThai);
    TaiKhoanDto getById(Integer id);
    void taoTaiKhoan(TaiKhoanDto dto);
    void capNhatTaiKhoan(Integer id, TaiKhoanDto dto);
    void toggleTrangThai(Integer id);
    void resetMatKhau(Integer id, String matKhauMoi);
    void xoaTaiKhoan(Integer id);
}
