package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.DeTaiDto;
import com.hyx.quanlydoan.entity.DeTai;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.repository.DeTaiRepository;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeTaiServiceImplTest {

    @Mock private DeTaiRepository deTaiRepository;
    @Mock private GiangVienRepository giangVienRepository;
    @Mock private SinhVienRepository sinhVienRepository;
    @Mock private HoSoRepository hoSoRepository;

    @InjectMocks
    private DeTaiServiceImpl deTaiService;

    @Test
    void dangKyDeTai_chanSinhVienDangKyNhieuDeTai() {
        DeTai deTai = new DeTai();
        deTai.setDeTaiId(1);
        deTai.setTrangThai("DA_DUYET");

        SinhVien sv = new SinhVien();
        sv.setSinhVienId(10);

        when(deTaiRepository.findById(1)).thenReturn(Optional.of(deTai));
        when(sinhVienRepository.findById(10)).thenReturn(Optional.of(sv));
        when(hoSoRepository.countBySinhVien(sv)).thenReturn(1L);

        assertThrows(IllegalStateException.class, () -> deTaiService.dangKyDeTai(1, 10));
        verify(hoSoRepository, never()).save(any());
    }

    @Test
    void huyDangKyDeTai_chanHuySauKhiHoSoDaDuyet() {
        DeTai deTai = new DeTai();
        deTai.setDeTaiId(1);
        SinhVien sv = new SinhVien();
        sv.setSinhVienId(10);

        HoSo hoSo = new HoSo();
        hoSo.setDeTai(deTai);
        hoSo.setSinhVien(sv);
        hoSo.setTrangThai("DA_DUYET");

        when(deTaiRepository.findById(1)).thenReturn(Optional.of(deTai));
        when(sinhVienRepository.findById(10)).thenReturn(Optional.of(sv));
        when(hoSoRepository.findBySinhVien(sv)).thenReturn(List.of(hoSo));

        assertThrows(IllegalStateException.class, () -> deTaiService.huyDangKyDeTai(1, 10));
        verify(hoSoRepository, never()).delete(any());
    }

    @Test
    void updateDeTaiByGiangVien_chanSuaDeTaiCuaGiangVienKhac() {
        GiangVien owner = new GiangVien();
        owner.setGiangVienId(1);

        DeTai deTai = new DeTai();
        deTai.setDeTaiId(5);
        deTai.setGiangVienHuongDan(owner);
        deTai.setTrangThai("CHO_DUYET");

        DeTaiDto dto = new DeTaiDto();
        dto.setMaDeTai("DT005");
        dto.setTenDeTai("Đề tài mới");

        when(deTaiRepository.findById(5)).thenReturn(Optional.of(deTai));

        assertThrows(IllegalArgumentException.class,
                () -> deTaiService.updateDeTaiByGiangVien(5, 99, dto));
        verify(deTaiRepository, never()).save(any());
    }

    @Test
    void deleteDeTai_chanXoaKhiDaCoHoSo() {
        DeTai deTai = new DeTai();
        deTai.setDeTaiId(3);
        deTai.setTenDeTai("Hệ thống quản lý");

        when(deTaiRepository.findById(3)).thenReturn(Optional.of(deTai));
        when(hoSoRepository.countByDeTai(deTai)).thenReturn(1L);

        assertThrows(IllegalStateException.class, () -> deTaiService.deleteDeTai(3));
        verify(deTaiRepository, never()).delete(any());
    }
}
