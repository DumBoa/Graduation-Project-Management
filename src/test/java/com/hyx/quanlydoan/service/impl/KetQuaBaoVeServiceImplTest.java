package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.KetQuaBaoVeDto;
import com.hyx.quanlydoan.entity.DeTai;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.KetQuaBaoVe;
import com.hyx.quanlydoan.entity.LichBaoVe;
import com.hyx.quanlydoan.entity.PhanBien;
import com.hyx.quanlydoan.repository.DeTaiRepository;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.KetQuaBaoVeRepository;
import com.hyx.quanlydoan.repository.LichBaoVeRepository;
import com.hyx.quanlydoan.repository.PhanBienRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class KetQuaBaoVeServiceImplTest {

    @Mock private KetQuaBaoVeRepository ketQuaBaoVeRepository;
    @Mock private LichBaoVeRepository lichBaoVeRepository;
    @Mock private HoSoRepository hoSoRepository;
    @Mock private DeTaiRepository deTaiRepository;
    @Mock private SinhVienRepository sinhVienRepository;
    @Mock private PhanBienRepository phanBienRepository;

    @InjectMocks
    private KetQuaBaoVeServiceImpl ketQuaBaoVeService;

    @Test
    void luuKetQua_tinhDiemTrungBinhBaDauDiemVaCapNhatTrangThaiDat() {
        DeTai deTai = new DeTai();
        deTai.setDeTaiId(10);
        deTai.setTrangThai("DA_DANG_KY");

        HoSo hoSo = new HoSo();
        hoSo.setHoSoId(20);
        hoSo.setDeTai(deTai);
        hoSo.setDiemHuongDan(new BigDecimal("8.5"));
        hoSo.setTrangThai("CHO_BAO_VE");

        LichBaoVe lbv = new LichBaoVe();
        lbv.setLichBaoVeId(1);
        lbv.setHoSo(hoSo);
        lbv.setTrangThai("DA_LEN_LICH");

        PhanBien pb = new PhanBien();
        pb.setDiem(new BigDecimal("8.0"));

        when(lichBaoVeRepository.findById(1)).thenReturn(Optional.of(lbv));
        when(phanBienRepository.findByHoSo(hoSo)).thenReturn(List.of(pb));
        when(ketQuaBaoVeRepository.findByLichBaoVe(lbv)).thenReturn(Optional.empty());

        ketQuaBaoVeService.luuKetQua(1, null, null, new BigDecimal("9.0"), "Bảo vệ tốt", null);

        ArgumentCaptor<KetQuaBaoVe> captor = ArgumentCaptor.forClass(KetQuaBaoVe.class);
        verify(ketQuaBaoVeRepository).save(captor.capture());

        KetQuaBaoVe saved = captor.getValue();
        assertEquals(new BigDecimal("8.50"), saved.getDiem());
        assertEquals("DAT", saved.getKetQua());
        assertEquals("DA_HOAN_THANH", lbv.getTrangThai());
        assertEquals("HOAN_THANH", hoSo.getTrangThai());
        assertEquals("HOAN_THANH", deTai.getTrangThai());
    }

    @Test
    void luuKetQua_diemTrungBinhDuoi5_ketQuaKhongDat() {
        DeTai deTai = new DeTai();
        HoSo hoSo = new HoSo();
        hoSo.setDeTai(deTai);
        hoSo.setDiemHuongDan(new BigDecimal("4.0"));

        LichBaoVe lbv = new LichBaoVe();
        lbv.setLichBaoVeId(2);
        lbv.setHoSo(hoSo);

        PhanBien pb = new PhanBien();
        pb.setDiem(new BigDecimal("4.5"));

        when(lichBaoVeRepository.findById(2)).thenReturn(Optional.of(lbv));
        when(phanBienRepository.findByHoSo(hoSo)).thenReturn(List.of(pb));
        when(ketQuaBaoVeRepository.findByLichBaoVe(lbv)).thenReturn(Optional.empty());

        ketQuaBaoVeService.luuKetQua(2, null, null, new BigDecimal("5.0"), "Chưa đạt yêu cầu", null);

        ArgumentCaptor<KetQuaBaoVe> captor = ArgumentCaptor.forClass(KetQuaBaoVe.class);
        verify(ketQuaBaoVeRepository).save(captor.capture());

        KetQuaBaoVe saved = captor.getValue();
        assertEquals(new BigDecimal("4.50"), saved.getDiem());
        assertEquals("KHONG_DAT", saved.getKetQua());
        assertEquals("KHONG_DAT", hoSo.getTrangThai());
    }

    @Test
    void luuKetQua_diemNgoaiThang10_nemNgoaiLe() {
        LichBaoVe lbv = new LichBaoVe();
        lbv.setLichBaoVeId(3);
        when(lichBaoVeRepository.findById(3)).thenReturn(Optional.of(lbv));

        assertThrows(IllegalArgumentException.class, () ->
                ketQuaBaoVeService.luuKetQua(3, null, null, new BigDecimal("10.5"), null, null)
        );
        verify(ketQuaBaoVeRepository, never()).save(any());
    }

    @Test
    void getKetQuaByLichBaoVe_xepLoaiKhaTu65DenDuoi8() {
        LichBaoVe lbv = new LichBaoVe();
        lbv.setLichBaoVeId(4);
        KetQuaBaoVe kq = new KetQuaBaoVe(lbv, new BigDecimal("6.50"), "Tốt", "DAT", null);

        when(lichBaoVeRepository.findById(4)).thenReturn(Optional.of(lbv));
        when(ketQuaBaoVeRepository.findByLichBaoVe(lbv)).thenReturn(Optional.of(kq));

        KetQuaBaoVeDto dto = ketQuaBaoVeService.getKetQuaByLichBaoVe(4);
        assertNotNull(dto);
        assertEquals("Khá", dto.getXepLoai());
    }
}
