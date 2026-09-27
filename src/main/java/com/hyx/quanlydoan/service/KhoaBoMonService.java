package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.KhoaBoMonDto;
import com.hyx.quanlydoan.entity.KhoaBoMon;

import java.util.List;

public interface KhoaBoMonService {
    List<KhoaBoMonDto> getAllKhoaWithStats();
    List<KhoaBoMonDto> searchKhoa(String keyword);
    KhoaBoMon getKhoaById(Integer id);
    KhoaBoMonDto getKhoaDtoById(Integer id);
    void createKhoa(KhoaBoMonDto dto);
    void updateKhoa(Integer id, KhoaBoMonDto dto);
    void deleteKhoa(Integer id);
}
