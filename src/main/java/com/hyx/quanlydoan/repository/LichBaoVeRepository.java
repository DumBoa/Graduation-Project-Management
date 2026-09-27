package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.HoiDong;
import com.hyx.quanlydoan.entity.LichBaoVe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LichBaoVeRepository extends JpaRepository<LichBaoVe, Integer> {
    Optional<LichBaoVe> findByHoSo(HoSo hoSo);
    List<LichBaoVe> findByHoiDong(HoiDong hoiDong);
    List<LichBaoVe> findByTrangThai(String trangThai);
    boolean existsByHoSo(HoSo hoSo);
}
