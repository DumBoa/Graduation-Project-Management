package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.DeTaiDto;
import com.hyx.quanlydoan.entity.DeTai;

import java.util.List;

public interface DeTaiService {
    List<DeTaiDto> getAllDeTai();
    List<DeTaiDto> searchDeTai(String keyword, String trangThai, Integer khoaId, Integer giangVienId);
    DeTai getDeTaiById(Integer id);
    DeTaiDto getDeTaiDtoById(Integer id);
    void createDeTai(DeTaiDto dto);
    void updateDeTai(Integer id, DeTaiDto dto);
    void updateDeTaiByGiangVien(Integer id, Integer giangVienId, DeTaiDto dto);
    void deleteDeTai(Integer id);
    void deleteDeTaiByGiangVien(Integer id, Integer giangVienId);
    void duyetDeTai(Integer id);
    void tuChoiDeTai(Integer id);
    void dangKyDeTai(Integer deTaiId, Integer sinhVienId);
    void huyDangKyDeTai(Integer deTaiId, Integer sinhVienId);
    List<DeTaiDto> getDeTaiByGiangVien(Integer giangVienId);
    List<DeTaiDto> getDeTaiAvailableForRegistration();
}
