package com.hyx.quanlydoan.service;

import com.hyx.quanlydoan.dto.SinhVienDto;
import com.hyx.quanlydoan.entity.SinhVien;

import java.util.List;

public interface SinhVienService {
    List<SinhVienDto> getAllSinhVien();
    List<SinhVienDto> searchSinhVien(String keyword, Integer khoaId);
    SinhVien getSinhVienById(Integer id);
    SinhVienDto getSinhVienDtoById(Integer id);
    void createSinhVien(SinhVienDto dto);
    void updateSinhVien(Integer id, SinhVienDto dto);
    void deleteSinhVien(Integer id);

    boolean toggleTrangThaiTaiKhoan(Integer id);
    void resetMatKhau(Integer id, String newPassword);
    int bulkToggleStatus(List<Integer> ids, boolean status);
    int[] bulkDelete(List<Integer> ids);
    int importFromCsv(byte[] csvBytes);
}
