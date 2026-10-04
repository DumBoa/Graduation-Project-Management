package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.dto.LichBaoVeDto;

import java.time.LocalDateTime;
import java.util.List;

public interface LichBaoVeService {
    List<LichBaoVeDto> getAllLichBaoVe();
    List<LichBaoVeDto> getLichByHoiDong(Integer hoiDongId);
    LichBaoVeDto getLichBaoVeDtoById(Integer id);
    void phanBoSinhVienVaoHoiDong(Integer hoSoId, Integer hoiDongId, LocalDateTime thoiGian, String diaDiem, String ghiChu);
    void capNhatLich(Integer lichBaoVeId, LocalDateTime thoiGian, String diaDiem, String ghiChu);
    void capNhatLich(Integer lichBaoVeId, Integer hoiDongId, LocalDateTime thoiGian, String diaDiem, String ghiChu);
    void xoaLich(Integer lichBaoVeId);
    List<HoSoDto> getHoSoDuDieuKienBaoVe();
}
