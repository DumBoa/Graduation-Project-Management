package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.ThongKeDto;
import com.hyx.quanlydoan.entity.*;
import com.hyx.quanlydoan.repository.*;
import com.hyx.quanlydoan.service.ThongKeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ThongKeServiceImpl implements ThongKeService {

    private final KhoaBoMonRepository khoaBoMonRepository;
    private final GiangVienRepository giangVienRepository;
    private final SinhVienRepository sinhVienRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final DeTaiRepository deTaiRepository;
    private final HoSoRepository hoSoRepository;
    private final HoiDongRepository hoiDongRepository;
    private final LichBaoVeRepository lichBaoVeRepository;
    private final KetQuaBaoVeRepository ketQuaBaoVeRepository;

    public ThongKeServiceImpl(KhoaBoMonRepository khoaBoMonRepository,
                             GiangVienRepository giangVienRepository,
                             SinhVienRepository sinhVienRepository,
                             TaiKhoanRepository taiKhoanRepository,
                             DeTaiRepository deTaiRepository,
                             HoSoRepository hoSoRepository,
                             HoiDongRepository hoiDongRepository,
                             LichBaoVeRepository lichBaoVeRepository,
                             KetQuaBaoVeRepository ketQuaBaoVeRepository) {
        this.khoaBoMonRepository = khoaBoMonRepository;
        this.giangVienRepository = giangVienRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.deTaiRepository = deTaiRepository;
        this.hoSoRepository = hoSoRepository;
        this.hoiDongRepository = hoiDongRepository;
        this.lichBaoVeRepository = lichBaoVeRepository;
        this.ketQuaBaoVeRepository = ketQuaBaoVeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ThongKeDto getTongHopThongKe() {
        ThongKeDto dto = new ThongKeDto();

        // 1. Tổng quan hệ thống
        dto.setTotalKhoa(khoaBoMonRepository.count());
        dto.setTotalGiangVien(giangVienRepository.count());
        dto.setTotalSinhVien(sinhVienRepository.count());
        dto.setTotalTaiKhoan(taiKhoanRepository.count());
        dto.setTotalDeTai(deTaiRepository.count());
        dto.setTotalHoSo(hoSoRepository.count());
        dto.setTotalHoiDong(hoiDongRepository.count());
        dto.setTotalLichBaoVe(lichBaoVeRepository.count());
        dto.setTotalKetQua(ketQuaBaoVeRepository.count());

        // 2. Thống kê Đề tài theo trạng thái
        dto.setDeTaiChoDuyet(deTaiRepository.countByTrangThai("CHO_DUYET") + deTaiRepository.countByTrangThai("MOI_TAO"));
        dto.setDeTaiDaDuyet(deTaiRepository.countByTrangThai("DA_DUYET"));
        dto.setDeTaiDangThucHien(deTaiRepository.countByTrangThai("DANG_THUC_HIEN") + deTaiRepository.countByTrangThai("DA_DANG_KY"));
        dto.setDeTaiHoanThanh(deTaiRepository.countByTrangThai("HOAN_THANH"));
        dto.setDeTaiTuChoi(deTaiRepository.countByTrangThai("TU_CHOI"));

        // 3. Thống kê Hồ sơ theo trạng thái
        dto.setHoSoChoDuyet(hoSoRepository.countByTrangThai("CHO_DUYET"));
        dto.setHoSoDaDuyet(hoSoRepository.countByTrangThai("DA_DUYET") + hoSoRepository.countByTrangThai("DANG_PHAN_BIEN"));
        dto.setHoSoCanChinhSua(hoSoRepository.countByTrangThai("YEU_CAU_CHINH_SUA"));
        dto.setHoSoDaPhanBien(hoSoRepository.countByTrangThai("DA_PHAN_BIEN") + hoSoRepository.countByTrangThai("CHO_BAO_VE"));
        dto.setHoSoDaBaoVe(hoSoRepository.countByTrangThai("DA_BAO_VE") + hoSoRepository.countByTrangThai("KHONG_DAT"));
        dto.setHoSoHoanThanh(hoSoRepository.countByTrangThai("HOAN_THANH"));

        // 4. Thống kê Kết quả bảo vệ & Điểm số
        List<KetQuaBaoVe> allKetQua = ketQuaBaoVeRepository.findAll();
        long datCount = 0;
        long khongDatCount = 0;
        long xuatSac = 0;
        long gioi = 0;
        long kha = 0;
        long trungBinh = 0;
        long yeuKem = 0;

        DoubleSummaryStatistics scoreStats = new DoubleSummaryStatistics();

        for (KetQuaBaoVe kq : allKetQua) {
            if ("DAT".equalsIgnoreCase(kq.getKetQua())) {
                datCount++;
            } else {
                khongDatCount++;
            }

            if (kq.getDiem() != null) {
                double val = kq.getDiem().doubleValue();
                scoreStats.accept(val);

                if (val >= 9.0) {
                    xuatSac++;
                } else if (val >= 8.0) {
                    gioi++;
                } else if (val >= 6.5) {
                    kha++;
                } else if (val >= 5.0) {
                    trungBinh++;
                } else {
                    yeuKem++;
                }
            }
        }

        dto.setSoLuongDat(datCount);
        dto.setSoLuongKhongDat(khongDatCount);
        dto.setSoLuongXuatSac(xuatSac);
        dto.setSoLuongGioi(gioi);
        dto.setSoLuongKha(kha);
        dto.setSoLuongTrungBinh(trungBinh);
        dto.setSoLuongYeuKem(yeuKem);

        int totalEvaluated = allKetQua.size();
        if (totalEvaluated > 0) {
            double rate = ((double) datCount / totalEvaluated) * 100.0;
            dto.setTiLeDat(Math.round(rate * 10.0) / 10.0);
        } else {
            dto.setTiLeDat(0.0);
        }

        if (scoreStats.getCount() > 0) {
            dto.setDiemTrungBinh(BigDecimal.valueOf(scoreStats.getAverage()).setScale(2, RoundingMode.HALF_UP));
            dto.setDiemCaoNhat(BigDecimal.valueOf(scoreStats.getMax()).setScale(2, RoundingMode.HALF_UP));
            dto.setDiemThapNhat(BigDecimal.valueOf(scoreStats.getMin()).setScale(2, RoundingMode.HALF_UP));
        } else {
            dto.setDiemTrungBinh(BigDecimal.ZERO);
            dto.setDiemCaoNhat(BigDecimal.ZERO);
            dto.setDiemThapNhat(BigDecimal.ZERO);
        }

        // 5. Thống kê chi tiết theo từng Khoa
        List<KhoaBoMon> allKhoa = khoaBoMonRepository.findAll();
        List<DeTai> allDeTai = deTaiRepository.findAll();
        List<HoSo> allHoSo = hoSoRepository.findAll();

        List<ThongKeDto.KhoaThongKeItem> khoaItems = new ArrayList<>();
        for (KhoaBoMon khoa : allKhoa) {
            Integer khoaId = khoa.getKhoaBoMonId();
            long gvCount = giangVienRepository.countByKhoaBoMon(khoa);
            long svCount = sinhVienRepository.countByKhoaBoMon(khoa);

            // De tai thuoc khoa (gv huong dan thuoc khoa)
            long deTaiCount = allDeTai.stream()
                    .filter(dt -> dt.getGiangVienHuongDan() != null 
                            && dt.getGiangVienHuongDan().getKhoaBoMon() != null 
                            && dt.getGiangVienHuongDan().getKhoaBoMon().getKhoaBoMonId().equals(khoaId))
                    .count();

            // Ho so hoan thanh cua sv thuoc khoa
            long hoSoHoanThanhCount = allHoSo.stream()
                    .filter(hs -> hs.getSinhVien() != null 
                            && hs.getSinhVien().getKhoaBoMon() != null 
                            && hs.getSinhVien().getKhoaBoMon().getKhoaBoMonId().equals(khoaId)
                            && "HOAN_THANH".equalsIgnoreCase(hs.getTrangThai()))
                    .count();

            // Bao ve Dat cua sv thuoc khoa
            long baoVeDatCount = allKetQua.stream()
                    .filter(kq -> kq.getLichBaoVe() != null 
                            && kq.getLichBaoVe().getHoSo() != null 
                            && kq.getLichBaoVe().getHoSo().getSinhVien() != null 
                            && kq.getLichBaoVe().getHoSo().getSinhVien().getKhoaBoMon() != null 
                            && kq.getLichBaoVe().getHoSo().getSinhVien().getKhoaBoMon().getKhoaBoMonId().equals(khoaId)
                            && "DAT".equalsIgnoreCase(kq.getKetQua()))
                    .count();

            khoaItems.add(new ThongKeDto.KhoaThongKeItem(
                    khoaId,
                    khoa.getMaKhoa(),
                    khoa.getTenKhoa(),
                    gvCount,
                    svCount,
                    deTaiCount,
                    hoSoHoanThanhCount,
                    baoVeDatCount
            ));
        }

        dto.setThongKeTheoKhoa(khoaItems);
        return dto;
    }
}
