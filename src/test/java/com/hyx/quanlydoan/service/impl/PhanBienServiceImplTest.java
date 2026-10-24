package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.entity.DeTai;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.PhanBien;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.PhanBienRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhanBienServiceImplTest {

    @Mock private PhanBienRepository phanBienRepository;
    @Mock private HoSoRepository hoSoRepository;
    @Mock private GiangVienRepository giangVienRepository;

    @InjectMocks
    private PhanBienServiceImpl phanBienService;

    @Test
    void phanCongPhanBien_chanGiangVienHuongDanLamPhanBien() {
        GiangVien gvhd = new GiangVien();
        gvhd.setGiangVienId(5);

        DeTai deTai = new DeTai();
        deTai.setGiangVienHuongDan(gvhd);

        HoSo hoSo = new HoSo();
        hoSo.setHoSoId(1);
        hoSo.setDeTai(deTai);

        when(hoSoRepository.findById(1)).thenReturn(Optional.of(hoSo));
        when(giangVienRepository.findById(5)).thenReturn(Optional.of(gvhd));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> phanBienService.phanCongPhanBien(1, 5));
        assertTrue(ex.getMessage().contains("Giảng viên hướng dẫn không được phép"));
        verify(phanBienRepository, never()).save(any());
    }

    @Test
    void phanCongPhanBien_chanPhanCongTrung() {
        GiangVien gvhd = new GiangVien();
        gvhd.setGiangVienId(1);
        GiangVien gvpb = new GiangVien();
        gvpb.setGiangVienId(2);

        DeTai deTai = new DeTai();
        deTai.setGiangVienHuongDan(gvhd);

        HoSo hoSo = new HoSo();
        hoSo.setHoSoId(10);
        hoSo.setDeTai(deTai);

        when(hoSoRepository.findById(10)).thenReturn(Optional.of(hoSo));
        when(giangVienRepository.findById(2)).thenReturn(Optional.of(gvpb));
        when(phanBienRepository.findByHoSo(hoSo)).thenReturn(List.of(new PhanBien()));

        assertThrows(IllegalStateException.class,
                () -> phanBienService.phanCongPhanBien(10, 2));
        verify(phanBienRepository, never()).save(any());
    }

    @Test
    void chamDiemPhanBien_diemDuoi5_chuyenTrangThaiYeuCauChinhSua() {
        GiangVien gvpb = new GiangVien();
        gvpb.setGiangVienId(2);

        HoSo hoSo = new HoSo();
        hoSo.setTrangThai("DANG_PHAN_BIEN");

        PhanBien pb = new PhanBien();
        pb.setPhanBienId(99);
        pb.setGiangVien(gvpb);
        pb.setHoSo(hoSo);

        when(phanBienRepository.findById(99)).thenReturn(Optional.of(pb));

        phanBienService.chamDiemPhanBien(99, 2, new BigDecimal("4.5"), "Cần bổ sung thực nghiệm", null);

        assertEquals("YEU_CAU_CHINH_SUA", hoSo.getTrangThai());
        verify(phanBienRepository).save(pb);
        verify(hoSoRepository).save(hoSo);
    }

    @Test
    void chamDiemPhanBien_saiGiangVienDuocPhanCong_nemNgoaiLe() {
        GiangVien gvpb = new GiangVien();
        gvpb.setGiangVienId(2);

        PhanBien pb = new PhanBien();
        pb.setPhanBienId(99);
        pb.setGiangVien(gvpb);

        when(phanBienRepository.findById(99)).thenReturn(Optional.of(pb));

        assertThrows(IllegalArgumentException.class,
                () -> phanBienService.chamDiemPhanBien(99, 7, new BigDecimal("8.0"), "OK", null));
    }
}
