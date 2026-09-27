package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.KhoaBoMon;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SinhVienRepository extends JpaRepository<SinhVien, Integer> {
    Optional<SinhVien> findByMaSinhVien(String maSinhVien);
    Optional<SinhVien> findByTaiKhoan(TaiKhoan taiKhoan);
    Optional<SinhVien> findByTaiKhoan_TenDangNhap(String tenDangNhap);
    boolean existsByMaSinhVien(String maSinhVien);
    boolean existsByEmail(String email);
    List<SinhVien> findByKhoaBoMon(KhoaBoMon khoaBoMon);
    long countByKhoaBoMon(KhoaBoMon khoaBoMon);
    List<SinhVien> findByHoTenContainingIgnoreCaseOrMaSinhVienContainingIgnoreCaseOrEmailContainingIgnoreCase(String hoTen, String maSinhVien, String email);
}
