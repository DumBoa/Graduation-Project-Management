package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.HoiDong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoiDongRepository extends JpaRepository<HoiDong, Integer> {
    Optional<HoiDong> findByMaHoiDong(String maHoiDong);
    boolean existsByMaHoiDong(String maHoiDong);
    List<HoiDong> findByTrangThai(String trangThai);
}
