package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.entity.HoSo;

import java.util.List;

public interface HoSoService {
    List<HoSoDto> getAllHoSo();
    List<HoSoDto> getHoSoByGiangVienHuongDan(Integer giangVienId);
    List<HoSoDto> getHoSoBySinhVien(Integer sinhVienId);
    HoSoDto getLatestHoSoBySinhVien(Integer sinhVienId);
    HoSoDto getHoSoDtoById(Integer id);
    HoSo getHoSoById(Integer id);
    void nopHoSo(Integer sinhVienId, String loai, String filePath, String ghiChu);
    void capNhatHoSo(Integer hoSoId, String filePath, String ghiChu);
    void duyetHoSo(Integer hoSoId, Integer giangVienId, String ghiChu);
    void yeuCauChinhSua(Integer hoSoId, Integer giangVienId, String ghiChu);
}
