package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Integer> {
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);
    boolean existsByTenDangNhap(String tenDangNhap);
    boolean existsByEmail(String email);
    List<TaiKhoan> findByVaiTro(String vaiTro);
    long countByVaiTro(String vaiTro);
    long countByTrangThai(Boolean trangThai);
    List<TaiKhoan> findByTenDangNhapContainingIgnoreCaseOrHoTenContainingIgnoreCaseOrEmailContainingIgnoreCase(String tenDangNhap, String hoTen, String email);
}
