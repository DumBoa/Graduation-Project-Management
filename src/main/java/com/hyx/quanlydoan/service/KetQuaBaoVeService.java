package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.KetQuaBaoVeDto;

import java.math.BigDecimal;
import java.util.List;

public interface KetQuaBaoVeService {
    List<KetQuaBaoVeDto> getAllKetQua();
    KetQuaBaoVeDto getKetQuaByLichBaoVe(Integer lichBaoVeId);
    KetQuaBaoVeDto getKetQuaBySinhVien(Integer sinhVienId);
    void luuKetQua(Integer lichBaoVeId, BigDecimal diem, String nhanXet, String fileKetQua);
    void luuKetQua(Integer lichBaoVeId, BigDecimal diemHuongDan, BigDecimal diemPhanBien, BigDecimal diemHoiDong, String nhanXet, String fileKetQua);
    void xoaKetQua(Integer ketQuaBaoVeId);
}
