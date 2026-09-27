package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.DeTai;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.SinhVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoSoRepository extends JpaRepository<HoSo, Integer> {
    List<HoSo> findBySinhVien(SinhVien sinhVien);
    List<HoSo> findByDeTai(DeTai deTai);
    List<HoSo> findByTrangThai(String trangThai);
    long countByTrangThai(String trangThai);
    List<HoSo> findByNguoiDuyet(GiangVien nguoiDuyet);
    Optional<HoSo> findFirstBySinhVienOrderByNgayNopDesc(SinhVien sinhVien);
    Optional<HoSo> findBySinhVienAndDeTai(SinhVien sinhVien, DeTai deTai);
    long countBySinhVien(SinhVien sinhVien);
    long countByDeTai(DeTai deTai);
    List<HoSo> findByDeTai_GiangVienHuongDan(GiangVien giangVien);
    List<HoSo> findBySinhVien_HoTenContainingIgnoreCaseOrSinhVien_MaSinhVienContainingIgnoreCaseOrDeTai_TenDeTaiContainingIgnoreCase(String hoTen, String maSinhVien, String tenDeTai);
}
