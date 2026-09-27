package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.KhoaBoMon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KhoaBoMonRepository extends JpaRepository<KhoaBoMon, Integer> {
    Optional<KhoaBoMon> findByMaKhoa(String maKhoa);
    boolean existsByMaKhoa(String maKhoa);
    List<KhoaBoMon> findByTenKhoaContainingIgnoreCaseOrMaKhoaContainingIgnoreCase(String tenKhoa, String maKhoa);
}
