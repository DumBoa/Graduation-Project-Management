package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import com.hyx.quanlydoan.service.HoSoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HoSoServiceImpl implements HoSoService {

    private final HoSoRepository hoSoRepository;
    private final SinhVienRepository sinhVienRepository;
    private final GiangVienRepository giangVienRepository;

    public HoSoServiceImpl(HoSoRepository hoSoRepository,
                           SinhVienRepository sinhVienRepository,
                           GiangVienRepository giangVienRepository) {
        this.hoSoRepository = hoSoRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.giangVienRepository = giangVienRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoSoDto> getAllHoSo() {
        return toDtoList(hoSoRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoSoDto> getHoSoByGiangVienHuongDan(Integer giangVienId) {
        GiangVien gv = giangVienRepository.findById(giangVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên!"));
        return toDtoList(hoSoRepository.findByDeTai_GiangVienHuongDan(gv));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoSoDto> getHoSoBySinhVien(Integer sinhVienId) {
        SinhVien sv = sinhVienRepository.findById(sinhVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên!"));
        return toDtoList(hoSoRepository.findBySinhVien(sv));
    }

    @Override
    @Transactional(readOnly = true)
    public HoSoDto getLatestHoSoBySinhVien(Integer sinhVienId) {
        SinhVien sv = sinhVienRepository.findById(sinhVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên!"));
        Optional<HoSo> hoSoOpt = hoSoRepository.findFirstBySinhVienOrderByNgayNopDesc(sv);
        return hoSoOpt.map(this::toDto).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public HoSo getHoSoById(Integer id) {
        return hoSoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ có ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public HoSoDto getHoSoDtoById(Integer id) {
        return toDto(getHoSoById(id));
    }

    @Override
    @Transactional
    public void nopHoSo(Integer sinhVienId, String loai, String filePath, String ghiChu) {
        SinhVien sv = sinhVienRepository.findById(sinhVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên!"));

        Optional<HoSo> existing = hoSoRepository.findFirstBySinhVienOrderByNgayNopDesc(sv);
        if (existing.isEmpty() || existing.get().getDeTai() == null) {
            throw new IllegalStateException("Bạn cần đăng ký đề tài trước khi nộp hồ sơ báo cáo!");
        }

        HoSo hoSo = existing.get();
        if (loai != null && !loai.trim().isEmpty()) {
            hoSo.setLoai(loai.trim());
        }
        hoSo.setFilePath(filePath != null ? filePath.trim() : null);
        hoSo.setGhiChu(ghiChu != null ? ghiChu.trim() : null);
        hoSo.setTrangThai("CHO_DUYET");
        hoSo.setNgayNop(LocalDateTime.now());

        hoSoRepository.save(hoSo);
    }

    @Override
    @Transactional
    public void capNhatHoSo(Integer hoSoId, String filePath, String ghiChu) {
        HoSo hoSo = getHoSoById(hoSoId);
        hoSo.setFilePath(filePath != null ? filePath.trim() : hoSo.getFilePath());
        if (ghiChu != null && !ghiChu.trim().isEmpty()) {
            hoSo.setGhiChu(ghiChu.trim());
        }
        hoSo.setTrangThai("CHO_DUYET");
        hoSo.setNgayNop(LocalDateTime.now());
        hoSoRepository.save(hoSo);
    }

    @Override
    @Transactional
    public void duyetHoSo(Integer hoSoId, Integer giangVienId, String ghiChu) {
        HoSo hoSo = getHoSoById(hoSoId);
        GiangVien gv = giangVienRepository.findById(giangVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên!"));

        // Quy tắc UC6: Chỉ giảng viên hướng dẫn của đề tài mới có quyền duyệt hồ sơ
        if (hoSo.getDeTai() == null || hoSo.getDeTai().getGiangVienHuongDan() == null ||
                !hoSo.getDeTai().getGiangVienHuongDan().getGiangVienId().equals(giangVienId)) {
            throw new IllegalArgumentException("Bạn không có quyền duyệt hồ sơ này vì không phải là Giảng viên hướng dẫn của đề tài!");
        }

        hoSo.setTrangThai("DA_DUYET");
        hoSo.setNguoiDuyet(gv);
        if (ghiChu != null && !ghiChu.trim().isEmpty()) {
            hoSo.setGhiChu(ghiChu.trim());
        }
        hoSoRepository.save(hoSo);
    }

    @Override
    @Transactional
    public void yeuCauChinhSua(Integer hoSoId, Integer giangVienId, String ghiChu) {
        HoSo hoSo = getHoSoById(hoSoId);
        GiangVien gv = giangVienRepository.findById(giangVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên!"));

        // Quy tắc UC6: Chỉ giảng viên hướng dẫn của đề tài mới có quyền yêu cầu chỉnh sửa hồ sơ
        if (hoSo.getDeTai() == null || hoSo.getDeTai().getGiangVienHuongDan() == null ||
                !hoSo.getDeTai().getGiangVienHuongDan().getGiangVienId().equals(giangVienId)) {
            throw new IllegalArgumentException("Bạn không có quyền yêu cầu chỉnh sửa hồ sơ này vì không phải là Giảng viên hướng dẫn của đề tài!");
        }

        hoSo.setTrangThai("YEU_CAU_CHINH_SUA");
        hoSo.setNguoiDuyet(gv);
        hoSo.setGhiChu(ghiChu != null ? ghiChu.trim() : "Yêu cầu chỉnh sửa lại nội dung báo cáo.");
        hoSoRepository.save(hoSo);
    }

    private List<HoSoDto> toDtoList(List<HoSo> list) {
        List<HoSoDto> dtos = new ArrayList<>();
        for (HoSo hs : list) {
            dtos.add(toDto(hs));
        }
        return dtos;
    }

    private HoSoDto toDto(HoSo hs) {
        HoSoDto dto = new HoSoDto(
                hs.getHoSoId(),
                hs.getSinhVien() != null ? hs.getSinhVien().getSinhVienId() : null,
                hs.getDeTai() != null ? hs.getDeTai().getDeTaiId() : null,
                hs.getLoai(),
                hs.getFilePath(),
                hs.getTrangThai(),
                hs.getGhiChu()
        );

        dto.setNgayNop(hs.getNgayNop());

        if (hs.getSinhVien() != null) {
            SinhVien sv = hs.getSinhVien();
            dto.setTenSinhVien(sv.getHoTen());
            dto.setMaSinhVien(sv.getMaSinhVien());
            dto.setLopSinhVien(sv.getLop());
            dto.setEmailSinhVien(sv.getEmail());
        }

        if (hs.getDeTai() != null) {
            dto.setMaDeTai(hs.getDeTai().getMaDeTai());
            dto.setTenDeTai(hs.getDeTai().getTenDeTai());
            if (hs.getDeTai().getGiangVienHuongDan() != null) {
                dto.setGiangVienHuongDanId(hs.getDeTai().getGiangVienHuongDan().getGiangVienId());
                dto.setTenGiangVienHuongDan(hs.getDeTai().getGiangVienHuongDan().getHoTen());
            }
        }

        if (hs.getNguoiDuyet() != null) {
            GiangVien nd = hs.getNguoiDuyet();
            dto.setNguoiDuyetId(nd.getGiangVienId());
            dto.setTenNguoiDuyet(nd.getHoTen());
            dto.setHocViNguoiDuyet(nd.getHocVi());
        }

        return dto;
    }
}
