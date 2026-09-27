package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.KhoaBoMon;
import com.hyx.quanlydoan.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GiangVienRepository extends JpaRepository<GiangVien, Integer> {
    Optional<GiangVien> findByMaGiangVien(String maGiangVien);
    Optional<GiangVien> findByTaiKhoan(TaiKhoan taiKhoan);
    Optional<GiangVien> findByTaiKhoan_TenDangNhap(String tenDangNhap);
    boolean existsByMaGiangVien(String maGiangVien);
    boolean existsByEmail(String email);
    List<GiangVien> findByKhoaBoMon(KhoaBoMon khoaBoMon);
    long countByKhoaBoMon(KhoaBoMon khoaBoMon);
    List<GiangVien> findByHoTenContainingIgnoreCaseOrMaGiangVienContainingIgnoreCaseOrEmailContainingIgnoreCase(String hoTen, String maGiangVien, String email);
}
