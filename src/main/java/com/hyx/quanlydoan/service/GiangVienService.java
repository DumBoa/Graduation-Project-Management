package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.GiangVienDto;
import com.hyx.quanlydoan.entity.GiangVien;

import java.util.List;

public interface GiangVienService {
    List<GiangVienDto> getAllGiangVien();
    List<GiangVienDto> searchGiangVien(String keyword, Integer khoaId);
    GiangVien getGiangVienById(Integer id);
    GiangVienDto getGiangVienDtoById(Integer id);
    void createGiangVien(GiangVienDto dto);
    void updateGiangVien(Integer id, GiangVienDto dto);
    void deleteGiangVien(Integer id);

    boolean toggleTrangThaiTaiKhoan(Integer id);
    void resetMatKhau(Integer id, String newPassword);
    int bulkToggleStatus(List<Integer> ids, boolean status);
    int[] bulkDelete(List<Integer> ids);
    int importFromCsv(byte[] csvBytes);
}
