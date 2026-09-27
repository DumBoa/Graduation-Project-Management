package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.DeTai;
import com.hyx.quanlydoan.entity.GiangVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeTaiRepository extends JpaRepository<DeTai, Integer> {
    Optional<DeTai> findByMaDeTai(String maDeTai);
    boolean existsByMaDeTai(String maDeTai);
    List<DeTai> findByGiangVienHuongDan(GiangVien giangVien);
    long countByGiangVienHuongDan(GiangVien giangVien);
    List<DeTai> findByTrangThai(String trangThai);
    long countByTrangThai(String trangThai);
    List<DeTai> findByTenDeTaiContainingIgnoreCaseOrMaDeTaiContainingIgnoreCaseOrLinhVucContainingIgnoreCase(String tenDeTai, String maDeTai, String linhVuc);
}
