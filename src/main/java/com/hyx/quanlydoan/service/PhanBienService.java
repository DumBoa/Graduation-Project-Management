package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.dto.PhanBienDto;

import java.math.BigDecimal;
import java.util.List;

public interface PhanBienService {
    List<PhanBienDto> getAllPhanBien();
    List<PhanBienDto> getPhanBienByGiangVien(Integer giangVienId);
    PhanBienDto getPhanBienDtoById(Integer id);
    void phanCongPhanBien(Integer hoSoId, Integer giangVienId);
    void chamDiemPhanBien(Integer phanBienId, BigDecimal diem, String nhanXet, String filePhanBien);
    void chamDiemPhanBien(Integer phanBienId, Integer giangVienId, BigDecimal diem, String nhanXet, String filePhanBien);
    void xoaPhanCong(Integer phanBienId);
    List<HoSoDto> getHoSoChoPhanBien();
}
