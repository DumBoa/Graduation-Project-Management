package com.hyx.quanlydoan.repository;

import com.hyx.quanlydoan.entity.KetQuaBaoVe;
import com.hyx.quanlydoan.entity.LichBaoVe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KetQuaBaoVeRepository extends JpaRepository<KetQuaBaoVe, Integer> {
    Optional<KetQuaBaoVe> findByLichBaoVe(LichBaoVe lichBaoVe);
    List<KetQuaBaoVe> findByKetQua(String ketQua);
    boolean existsByLichBaoVe(LichBaoVe lichBaoVe);
}
