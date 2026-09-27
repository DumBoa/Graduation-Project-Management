package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.HoiDongDto;
import com.hyx.quanlydoan.entity.HoiDong;

import java.util.List;

public interface HoiDongService {
    List<HoiDongDto> getAllHoiDong();
    HoiDongDto getHoiDongDtoById(Integer id);
    HoiDong getHoiDongById(Integer id);
    void createHoiDong(HoiDongDto dto);
    void updateHoiDong(Integer id, HoiDongDto dto);
    void deleteHoiDong(Integer id);
    void themThanhVien(Integer hoiDongId, Integer giangVienId, String vaiTro);
    void xoaThanhVien(Integer thanhVienHoiDongId);
    List<HoiDongDto> getHoiDongByGiangVien(Integer giangVienId);
}
