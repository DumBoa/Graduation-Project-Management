package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoiDong;
import com.hyx.quanlydoan.entity.ThanhVienHoiDong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ThanhVienHoiDongRepository extends JpaRepository<ThanhVienHoiDong, Integer> {
    List<ThanhVienHoiDong> findByHoiDong(HoiDong hoiDong);
    List<ThanhVienHoiDong> findByGiangVien(GiangVien giangVien);
    long countByGiangVien(GiangVien giangVien);
    Optional<ThanhVienHoiDong> findByHoiDongAndGiangVien(HoiDong hoiDong, GiangVien giangVien);
    boolean existsByHoiDongAndGiangVien(HoiDong hoiDong, GiangVien giangVien);
    void deleteByHoiDong(HoiDong hoiDong);
}
