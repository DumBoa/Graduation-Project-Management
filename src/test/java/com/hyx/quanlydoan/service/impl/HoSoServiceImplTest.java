package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.entity.DeTai;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HoSoServiceImplTest {

    @Mock private HoSoRepository hoSoRepository;
    @Mock private SinhVienRepository sinhVienRepository;
    @Mock private GiangVienRepository giangVienRepository;

    @InjectMocks
    private HoSoServiceImpl hoSoService;

    @Test
    void capNhatHoSo_chanSinhVienKhacCapNhatHoSo() {
        SinhVien owner = new SinhVien();
        owner.setSinhVienId(1);

        HoSo hoSo = new HoSo();
        hoSo.setHoSoId(10);
        hoSo.setSinhVien(owner);
        hoSo.setTrangThai("CHO_DUYET");

        when(hoSoRepository.findById(10)).thenReturn(Optional.of(hoSo));

        assertThrows(IllegalArgumentException.class,
                () -> hoSoService.capNhatHoSo(10, 2, "https://drive.google.com/test", "Nộp lại"));
        verify(hoSoRepository, never()).save(any());
    }

    @Test
    void capNhatHoSo_chanCapNhatKhiHoSoDaDuyet() {
        SinhVien owner = new SinhVien();
        owner.setSinhVienId(1);

        HoSo hoSo = new HoSo();
        hoSo.setHoSoId(10);
        hoSo.setSinhVien(owner);
        hoSo.setTrangThai("DA_DUYET");

        when(hoSoRepository.findById(10)).thenReturn(Optional.of(hoSo));

        assertThrows(IllegalStateException.class,
                () -> hoSoService.capNhatHoSo(10, 1, "https://drive.google.com/test", "Sửa"));
        verify(hoSoRepository, never()).save(any());
    }

    @Test
    void duyetHoSo_chanGiangVienKhongPhaiGvhd() {
        GiangVien gvhd = new GiangVien();
        gvhd.setGiangVienId(1);
        GiangVien otherGv = new GiangVien();
        otherGv.setGiangVienId(2);

        DeTai deTai = new DeTai();
        deTai.setGiangVienHuongDan(gvhd);

        HoSo hoSo = new HoSo();
        hoSo.setHoSoId(15);
        hoSo.setDeTai(deTai);

        when(hoSoRepository.findById(15)).thenReturn(Optional.of(hoSo));
        when(giangVienRepository.findById(2)).thenReturn(Optional.of(otherGv));

        assertThrows(IllegalArgumentException.class,
                () -> hoSoService.duyetHoSo(15, 2, new BigDecimal("8.5"), "OK"));
        verify(hoSoRepository, never()).save(any());
    }
}
