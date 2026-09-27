package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.PhanBien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PhanBienRepository extends JpaRepository<PhanBien, Integer> {
    List<PhanBien> findByGiangVien(GiangVien giangVien);
    long countByGiangVien(GiangVien giangVien);
    List<PhanBien> findByHoSo(HoSo hoSo);
    Optional<PhanBien> findByHoSoAndGiangVien(HoSo hoSo, GiangVien giangVien);
    boolean existsByHoSoAndGiangVien(HoSo hoSo, GiangVien giangVien);
}
