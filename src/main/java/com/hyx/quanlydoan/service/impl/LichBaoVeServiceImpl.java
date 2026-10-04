package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.dto.LichBaoVeDto;
import com.hyx.quanlydoan.entity.*;
import com.hyx.quanlydoan.repository.*;
import com.hyx.quanlydoan.service.LichBaoVeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class LichBaoVeServiceImpl implements LichBaoVeService {

    private final LichBaoVeRepository lichBaoVeRepository;
    private final HoiDongRepository hoiDongRepository;
    private final HoSoRepository hoSoRepository;
    private final PhanBienRepository phanBienRepository;
    private final KetQuaBaoVeRepository ketQuaBaoVeRepository;

    public LichBaoVeServiceImpl(LichBaoVeRepository lichBaoVeRepository,
                                HoiDongRepository hoiDongRepository,
                                HoSoRepository hoSoRepository,
                                PhanBienRepository phanBienRepository,
                                KetQuaBaoVeRepository ketQuaBaoVeRepository) {
        this.lichBaoVeRepository = lichBaoVeRepository;
        this.hoiDongRepository = hoiDongRepository;
        this.hoSoRepository = hoSoRepository;
        this.phanBienRepository = phanBienRepository;
        this.ketQuaBaoVeRepository = ketQuaBaoVeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LichBaoVeDto> getAllLichBaoVe() {
        return toDtoList(lichBaoVeRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LichBaoVeDto> getLichByHoiDong(Integer hoiDongId) {
        HoiDong hd = hoiDongRepository.findById(hoiDongId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hội đồng!"));
        return toDtoList(lichBaoVeRepository.findByHoiDong(hd));
    }

    @Override
    @Transactional(readOnly = true)
    public LichBaoVeDto getLichBaoVeDtoById(Integer id) {
        LichBaoVe lbv = lichBaoVeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lịch bảo vệ!"));
        return toDto(lbv);
    }

    @Override
    @Transactional
    public void phanBoSinhVienVaoHoiDong(Integer hoSoId, Integer hoiDongId, LocalDateTime thoiGian, String diaDiem, String ghiChu) {
        HoSo hoSo = hoSoRepository.findById(hoSoId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ đồ án!"));
        HoiDong hoiDong = hoiDongRepository.findById(hoiDongId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hội đồng bảo vệ!"));

        if (lichBaoVeRepository.existsByHoSo(hoSo)) {
            throw new IllegalStateException("Hồ sơ của sinh viên này đã được xếp lịch bảo vệ trước đó!");
        }

        String st = hoSo.getTrangThai();
        if ("CHO_DUYET".equalsIgnoreCase(st) || "YEU_CAU_CHINH_SUA".equalsIgnoreCase(st)
                || "HOAN_THANH".equalsIgnoreCase(st) || "KHONG_DAT".equalsIgnoreCase(st)) {
            throw new IllegalStateException("Hồ sơ hiện ở trạng thái '" + st + "' chưa đủ điều kiện xếp lịch bảo vệ!");
        }

        String finalDiaDiem = (diaDiem != null && !diaDiem.trim().isEmpty())
                ? diaDiem.trim()
                : hoiDong.getDiaDiem();

        LocalDateTime finalThoiGian = (thoiGian != null) ? thoiGian : LocalDateTime.now().plusDays(3);

        LichBaoVe lbv = new LichBaoVe(hoSo, hoiDong, finalThoiGian, finalDiaDiem, "DA_LEN_LICH", ghiChu);
        lichBaoVeRepository.save(lbv);

        hoSo.setTrangThai("CHO_BAO_VE");
        hoSoRepository.save(hoSo);
    }

    @Override
    @Transactional
    public void capNhatLich(Integer lichBaoVeId, Integer hoiDongId, LocalDateTime thoiGian, String diaDiem, String ghiChu) {
        LichBaoVe lbv = lichBaoVeRepository.findById(lichBaoVeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lịch bảo vệ!"));

        if (hoiDongId != null) {
            HoiDong hd = hoiDongRepository.findById(hoiDongId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hội đồng bảo vệ!"));
            lbv.setHoiDong(hd);
        }

        if (thoiGian != null) lbv.setThoiGian(thoiGian);
        if (diaDiem != null && !diaDiem.trim().isEmpty()) lbv.setDiaDiem(diaDiem.trim());
        if (ghiChu != null) lbv.setGhiChu(ghiChu.trim());

        lichBaoVeRepository.save(lbv);
    }

    @Override
    @Transactional
    public void capNhatLich(Integer lichBaoVeId, LocalDateTime thoiGian, String diaDiem, String ghiChu) {
        capNhatLich(lichBaoVeId, null, thoiGian, diaDiem, ghiChu);
    }

    @Override
    @Transactional
    public void xoaLich(Integer lichBaoVeId) {
        LichBaoVe lbv = lichBaoVeRepository.findById(lichBaoVeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lịch bảo vệ!"));

        if (ketQuaBaoVeRepository.existsByLichBaoVe(lbv)) {
            throw new IllegalStateException("Không thể xóa lịch bảo vệ đã có kết quả điểm của hội đồng!");
        }

        HoSo hoSo = lbv.getHoSo();
        lichBaoVeRepository.delete(lbv);

        if (hoSo != null) {
            hoSo.setTrangThai("DA_PHAN_BIEN");
            hoSoRepository.save(hoSo);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoSoDto> getHoSoDuDieuKienBaoVe() {
        // Lấy tất cả hồ sơ đủ điều kiện bảo vệ (đã phản biện, đã duyệt hoặc đang thực hiện) chưa có lịch
        List<HoSo> list = hoSoRepository.findAll();
        List<HoSoDto> dtos = new ArrayList<>();

        for (HoSo hs : list) {
            boolean hopLe = ("DA_PHAN_BIEN".equalsIgnoreCase(hs.getTrangThai()) 
                    || "DA_DUYET".equalsIgnoreCase(hs.getTrangThai()) 
                    || "DANG_THUC_HIEN".equalsIgnoreCase(hs.getTrangThai())
                    || "CHO_BAO_VE".equalsIgnoreCase(hs.getTrangThai())) 
                    && !lichBaoVeRepository.existsByHoSo(hs);

            if (hopLe) {
                HoSoDto dto = new HoSoDto();
                dto.setHoSoId(hs.getHoSoId());
                if (hs.getSinhVien() != null) {
                    dto.setTenSinhVien(hs.getSinhVien().getHoTen());
                    dto.setMaSinhVien(hs.getSinhVien().getMaSinhVien());
                    dto.setLopSinhVien(hs.getSinhVien().getLop());
                }
                if (hs.getDeTai() != null) {
                    dto.setTenDeTai(hs.getDeTai().getTenDeTai());
                    dto.setMaDeTai(hs.getDeTai().getMaDeTai());
                    if (hs.getDeTai().getGiangVienHuongDan() != null) {
                        dto.setTenNguoiDuyet(hs.getDeTai().getGiangVienHuongDan().getHoTen());
                    }
                }
                dtos.add(dto);
            }
        }
        return dtos;
    }

    private List<LichBaoVeDto> toDtoList(List<LichBaoVe> list) {
        List<LichBaoVeDto> dtos = new ArrayList<>();
        for (LichBaoVe lbv : list) {
            dtos.add(toDto(lbv));
        }
        return dtos;
    }

    private LichBaoVeDto toDto(LichBaoVe lbv) {
        LichBaoVeDto dto = new LichBaoVeDto(
                lbv.getLichBaoVeId(),
                lbv.getHoSo() != null ? lbv.getHoSo().getHoSoId() : null,
                lbv.getHoiDong() != null ? lbv.getHoiDong().getHoiDongId() : null,
                lbv.getThoiGian(),
                lbv.getDiaDiem(),
                lbv.getTrangThai(),
                lbv.getGhiChu()
        );

        if (lbv.getHoiDong() != null) {
            dto.setTenHoiDong(lbv.getHoiDong().getTenHoiDong());
        }

        if (lbv.getHoSo() != null) {
            HoSo hs = lbv.getHoSo();
            if (hs.getSinhVien() != null) {
                dto.setTenSinhVien(hs.getSinhVien().getHoTen());
                dto.setMaSinhVien(hs.getSinhVien().getMaSinhVien());
                dto.setLopSinhVien(hs.getSinhVien().getLop());
            }
            if (hs.getDeTai() != null) {
                dto.setDeTaiId(hs.getDeTai().getDeTaiId());
                dto.setMaDeTai(hs.getDeTai().getMaDeTai());
                dto.setTenDeTai(hs.getDeTai().getTenDeTai());
                if (hs.getDeTai().getGiangVienHuongDan() != null) {
                    dto.setGvHuongDan(hs.getDeTai().getGiangVienHuongDan().getHoTen());
                }
            }

            dto.setDiemHuongDan(hs.getDiemHuongDan());
            // Điểm phản biện
            List<PhanBien> pbList = phanBienRepository.findByHoSo(hs);
            if (!pbList.isEmpty()) {
                dto.setDiemPhanBien(pbList.get(0).getDiem());
            }
        }

        // Kết quả hội đồng
        Optional<KetQuaBaoVe> kqOpt = ketQuaBaoVeRepository.findByLichBaoVe(lbv);
        if (kqOpt.isPresent()) {
            KetQuaBaoVe kq = kqOpt.get();
            dto.setDiemBaoVe(kq.getDiemHoiDong() != null ? kq.getDiemHoiDong() : kq.getDiem());
            dto.setDiemHoiDong(kq.getDiemHoiDong() != null ? kq.getDiemHoiDong() : kq.getDiem());
            dto.setDiemTrungBinh(kq.getDiem());
            dto.setKetQuaBaoVe(kq.getKetQua());
            dto.setNhanXetHoiDong(kq.getNhanXet());
            if (kq.getDiemHuongDan() != null) {
                dto.setDiemHuongDan(kq.getDiemHuongDan());
            }
            if (kq.getDiemPhanBien() != null) {
                dto.setDiemPhanBien(kq.getDiemPhanBien());
            }
        }

        return dto;
    }
}
