package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.KetQuaBaoVeDto;
import com.hyx.quanlydoan.entity.*;
import com.hyx.quanlydoan.repository.*;
import com.hyx.quanlydoan.service.KetQuaBaoVeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class KetQuaBaoVeServiceImpl implements KetQuaBaoVeService {

    private final KetQuaBaoVeRepository ketQuaBaoVeRepository;
    private final LichBaoVeRepository lichBaoVeRepository;
    private final HoSoRepository hoSoRepository;
    private final DeTaiRepository deTaiRepository;
    private final SinhVienRepository sinhVienRepository;
    private final PhanBienRepository phanBienRepository;

    public KetQuaBaoVeServiceImpl(KetQuaBaoVeRepository ketQuaBaoVeRepository,
                                  LichBaoVeRepository lichBaoVeRepository,
                                  HoSoRepository hoSoRepository,
                                  DeTaiRepository deTaiRepository,
                                  SinhVienRepository sinhVienRepository,
                                  PhanBienRepository phanBienRepository) {
        this.ketQuaBaoVeRepository = ketQuaBaoVeRepository;
        this.lichBaoVeRepository = lichBaoVeRepository;
        this.hoSoRepository = hoSoRepository;
        this.deTaiRepository = deTaiRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.phanBienRepository = phanBienRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<KetQuaBaoVeDto> getAllKetQua() {
        return toDtoList(ketQuaBaoVeRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public KetQuaBaoVeDto getKetQuaByLichBaoVe(Integer lichBaoVeId) {
        LichBaoVe lbv = lichBaoVeRepository.findById(lichBaoVeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lịch bảo vệ!"));
        return ketQuaBaoVeRepository.findByLichBaoVe(lbv).map(this::toDto).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public KetQuaBaoVeDto getKetQuaBySinhVien(Integer sinhVienId) {
        SinhVien sv = sinhVienRepository.findById(sinhVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên!"));

        Optional<HoSo> hoSoOpt = hoSoRepository.findFirstBySinhVienOrderByNgayNopDesc(sv);
        if (hoSoOpt.isEmpty()) return null;

        Optional<LichBaoVe> lbvOpt = lichBaoVeRepository.findByHoSo(hoSoOpt.get());
        if (lbvOpt.isEmpty()) return null;

        return ketQuaBaoVeRepository.findByLichBaoVe(lbvOpt.get()).map(this::toDto).orElse(null);
    }

    @Override
    @Transactional
    public void luuKetQua(Integer lichBaoVeId, BigDecimal diem, String nhanXet, String fileKetQua) {
        LichBaoVe lbv = lichBaoVeRepository.findById(lichBaoVeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lịch bảo vệ!"));

        if (diem == null || diem.compareTo(BigDecimal.ZERO) < 0 || diem.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("Điểm bảo vệ phải nằm trong thang điểm từ 0.0 đến 10.0!");
        }

        String ketQua = (diem.compareTo(new BigDecimal("5.0")) >= 0) ? "DAT" : "KHONG_DAT";

        Optional<KetQuaBaoVe> existing = ketQuaBaoVeRepository.findByLichBaoVe(lbv);
        KetQuaBaoVe kq;
        if (existing.isPresent()) {
            kq = existing.get();
            kq.setDiem(diem);
            kq.setNhanXet(nhanXet != null ? nhanXet.trim() : null);
            kq.setKetQua(ketQua);
            kq.setFileKetQua(fileKetQua != null ? fileKetQua.trim() : null);
            kq.setNgayCapNhat(LocalDateTime.now());
        } else {
            kq = new KetQuaBaoVe(lbv, diem, nhanXet != null ? nhanXet.trim() : null, ketQua, fileKetQua != null ? fileKetQua.trim() : null);
        }
        ketQuaBaoVeRepository.save(kq);

        // Cập nhật trạng thái lịch, hồ sơ và đề tài
        lbv.setTrangThai("DA_HOAN_THANH");
        lichBaoVeRepository.save(lbv);

        HoSo hoSo = lbv.getHoSo();
        if (hoSo != null) {
            hoSo.setTrangThai("DAT".equals(ketQua) ? "HOAN_THANH" : "KHONG_DAT");
            hoSoRepository.save(hoSo);

            DeTai dt = hoSo.getDeTai();
            if (dt != null) {
                dt.setTrangThai("HOAN_THANH");
                deTaiRepository.save(dt);
            }
        }
    }

    @Override
    @Transactional
    public void xoaKetQua(Integer ketQuaBaoVeId) {
        KetQuaBaoVe kq = ketQuaBaoVeRepository.findById(ketQuaBaoVeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kết quả!"));

        LichBaoVe lbv = kq.getLichBaoVe();
        ketQuaBaoVeRepository.delete(kq);

        if (lbv != null) {
            lbv.setTrangThai("DA_LEN_LICH");
            lichBaoVeRepository.save(lbv);

            HoSo hoSo = lbv.getHoSo();
            if (hoSo != null) {
                hoSo.setTrangThai("CHO_BAO_VE");
                hoSoRepository.save(hoSo);
            }
        }
    }

    private List<KetQuaBaoVeDto> toDtoList(List<KetQuaBaoVe> list) {
        List<KetQuaBaoVeDto> dtos = new ArrayList<>();
        for (KetQuaBaoVe kq : list) {
            dtos.add(toDto(kq));
        }
        return dtos;
    }

    private KetQuaBaoVeDto toDto(KetQuaBaoVe kq) {
        KetQuaBaoVeDto dto = new KetQuaBaoVeDto(
                kq.getKetQuaBaoVeId(),
                kq.getLichBaoVe() != null ? kq.getLichBaoVe().getLichBaoVeId() : null,
                kq.getDiem(),
                kq.getNhanXet(),
                kq.getKetQua(),
                kq.getFileKetQua()
        );

        dto.setNgayCapNhat(kq.getNgayCapNhat());

        // Phân loại xếp loại theo thang điểm
        if (kq.getDiem() != null) {
            double d = kq.getDiem().doubleValue();
            if (d >= 9.0) dto.setXepLoai("Xuất sắc");
            else if (d >= 8.0) dto.setXepLoai("Giỏi");
            else if (d >= 6.5) dto.setXepLoai("Khá");
            else if (d >= 5.0) dto.setXepLoai("Trung bình");
            else dto.setXepLoai("Không đạt");
        }

        if (kq.getLichBaoVe() != null) {
            LichBaoVe lbv = kq.getLichBaoVe();
            dto.setThoiGianBaoVe(lbv.getThoiGian());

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
                    dto.setTenDeTai(hs.getDeTai().getTenDeTai());
                    dto.setMaDeTai(hs.getDeTai().getMaDeTai());
                    if (hs.getDeTai().getGiangVienHuongDan() != null) {
                        dto.setGvHuongDan(hs.getDeTai().getGiangVienHuongDan().getHoTen());
                    }
                }

                // Điểm phản biện
                List<PhanBien> pbList = phanBienRepository.findByHoSo(hs);
                if (!pbList.isEmpty()) {
                    dto.setDiemPhanBien(pbList.get(0).getDiem());
                }
            }
        }

        return dto;
    }
}
