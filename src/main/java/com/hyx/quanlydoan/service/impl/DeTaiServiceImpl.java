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
import com.hyx.quanlydoan.service.DeTaiService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DeTaiServiceImpl implements DeTaiService {

    private final DeTaiRepository deTaiRepository;
    private final GiangVienRepository giangVienRepository;
    private final SinhVienRepository sinhVienRepository;
    private final HoSoRepository hoSoRepository;

    public DeTaiServiceImpl(DeTaiRepository deTaiRepository,
                            GiangVienRepository giangVienRepository,
                            SinhVienRepository sinhVienRepository,
                            HoSoRepository hoSoRepository) {
        this.deTaiRepository = deTaiRepository;
        this.giangVienRepository = giangVienRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.hoSoRepository = hoSoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeTaiDto> getAllDeTai() {
        return toDtoList(deTaiRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeTaiDto> searchDeTai(String keyword, String trangThai, Integer khoaId, Integer giangVienId) {
        List<DeTai> list;
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            list = deTaiRepository.findByTenDeTaiContainingIgnoreCaseOrMaDeTaiContainingIgnoreCaseOrLinhVucContainingIgnoreCase(kw, kw, kw);
        } else {
            list = deTaiRepository.findAll();
        }

        if (trangThai != null && !trangThai.trim().isEmpty()) {
            list = list.stream()
                    .filter(d -> d.getTrangThai() != null && d.getTrangThai().equalsIgnoreCase(trangThai.trim()))
                    .toList();
        }

        if (giangVienId != null) {
            list = list.stream()
                    .filter(d -> d.getGiangVienHuongDan() != null && d.getGiangVienHuongDan().getGiangVienId().equals(giangVienId))
                    .toList();
        }

        if (khoaId != null) {
            list = list.stream()
                    .filter(d -> d.getGiangVienHuongDan() != null &&
                            d.getGiangVienHuongDan().getKhoaBoMon() != null &&
                            d.getGiangVienHuongDan().getKhoaBoMon().getKhoaBoMonId().equals(khoaId))
                    .toList();
        }

        return toDtoList(list);
    }

    @Override
    @Transactional(readOnly = true)
    public DeTai getDeTaiById(Integer id) {
        return deTaiRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Đề tài có ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public DeTaiDto getDeTaiDtoById(Integer id) {
        return toDto(getDeTaiById(id));
    }

    @Override
    @Transactional
    public void createDeTai(DeTaiDto dto) {
        String cleanMaDeTai = dto.getMaDeTai().trim().toUpperCase();
        if (deTaiRepository.existsByMaDeTai(cleanMaDeTai)) {
            throw new IllegalArgumentException("Mã đề tài '" + cleanMaDeTai + "' đã tồn tại trên hệ thống!");
        }

        GiangVien gv = null;
        if (dto.getGiangVienHuongDanId() != null) {
            gv = giangVienRepository.findById(dto.getGiangVienHuongDanId())
                    .orElseThrow(() -> new IllegalArgumentException("Giảng viên hướng dẫn được chọn không hợp lệ!"));
        }

        String initialStatus = (dto.getTrangThai() != null && !dto.getTrangThai().trim().isEmpty())
                ? dto.getTrangThai().trim()
                : "DA_DUYET"; // Mặc định khi Admin tạo là đã duyệt để sinh viên có thể đăng ký

        DeTai deTai = new DeTai(
                cleanMaDeTai,
                dto.getTenDeTai().trim(),
                dto.getMoTa() != null ? dto.getMoTa().trim() : null,
                dto.getLinhVuc() != null ? dto.getLinhVuc().trim() : null,
                gv,
                initialStatus
        );
        deTaiRepository.save(deTai);
    }

    @Override
    @Transactional
    public void updateDeTai(Integer id, DeTaiDto dto) {
        DeTai deTai = getDeTaiById(id);

        if (dto.getGiangVienHuongDanId() != null) {
            GiangVien gv = giangVienRepository.findById(dto.getGiangVienHuongDanId())
                    .orElseThrow(() -> new IllegalArgumentException("Giảng viên hướng dẫn không hợp lệ!"));
            deTai.setGiangVienHuongDan(gv);
        }

        deTai.setTenDeTai(dto.getTenDeTai().trim());
        deTai.setMoTa(dto.getMoTa() != null ? dto.getMoTa().trim() : null);
        deTai.setLinhVuc(dto.getLinhVuc() != null ? dto.getLinhVuc().trim() : null);

        if (dto.getTrangThai() != null && !dto.getTrangThai().trim().isEmpty()) {
            deTai.setTrangThai(dto.getTrangThai().trim());
        }

        deTaiRepository.save(deTai);
    }

    @Override
    @Transactional
    public void updateDeTaiByGiangVien(Integer id, Integer giangVienId, DeTaiDto dto) {
        DeTai deTai = getDeTaiById(id);

        if (deTai.getGiangVienHuongDan() == null || !deTai.getGiangVienHuongDan().getGiangVienId().equals(giangVienId)) {
            throw new IllegalArgumentException("Bạn không có quyền chỉnh sửa đề tài của giảng viên khác!");
        }

        long soHoSo = hoSoRepository.countByDeTai(deTai);
        if (soHoSo > 0 || "DA_DANG_KY".equalsIgnoreCase(deTai.getTrangThai())
                || "DANG_THUC_HIEN".equalsIgnoreCase(deTai.getTrangThai())
                || "HOAN_THANH".equalsIgnoreCase(deTai.getTrangThai())) {
            throw new IllegalStateException("Không thể chỉnh sửa đề tài đã có sinh viên đăng ký hoặc đã hoàn thành!");
        }

        deTai.setTenDeTai(dto.getTenDeTai().trim());
        deTai.setMoTa(dto.getMoTa() != null ? dto.getMoTa().trim() : null);
        deTai.setLinhVuc(dto.getLinhVuc() != null ? dto.getLinhVuc().trim() : null);

        // Nếu đề tài từng bị từ chối, khi GV chỉnh sửa lại sẽ đưa về chờ duyệt
        if ("TU_CHOI".equalsIgnoreCase(deTai.getTrangThai())) {
            deTai.setTrangThai("CHO_DUYET");
        }

        deTaiRepository.save(deTai);
    }

    @Override
    @Transactional
    public void deleteDeTai(Integer id) {
        DeTai deTai = getDeTaiById(id);

        long soHoSo = hoSoRepository.countByDeTai(deTai);
        if (soHoSo > 0) {
            throw new IllegalStateException("Không thể xóa đề tài '" + deTai.getTenDeTai() + "' vì đã có " + soHoSo + " sinh viên đăng ký hoặc nộp hồ sơ!");
        }

        deTaiRepository.delete(deTai);
    }

    @Override
    @Transactional
    public void deleteDeTaiByGiangVien(Integer id, Integer giangVienId) {
        DeTai deTai = getDeTaiById(id);
        if (deTai.getGiangVienHuongDan() == null || !deTai.getGiangVienHuongDan().getGiangVienId().equals(giangVienId)) {
            throw new IllegalArgumentException("Bạn không có quyền xóa đề tài của giảng viên khác!");
        }
        deleteDeTai(id);
    }

    @Override
    @Transactional
    public void duyetDeTai(Integer id) {
        DeTai deTai = getDeTaiById(id);
        deTai.setTrangThai("DA_DUYET");
        deTaiRepository.save(deTai);
    }

    @Override
    @Transactional
    public void tuChoiDeTai(Integer id) {
        DeTai deTai = getDeTaiById(id);
        deTai.setTrangThai("TU_CHOI");
        deTaiRepository.save(deTai);
    }

    @Override
    @Transactional
    public void dangKyDeTai(Integer deTaiId, Integer sinhVienId) {
        DeTai deTai = getDeTaiById(deTaiId);
        SinhVien sv = sinhVienRepository.findById(sinhVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên!"));

        // Kiểm tra xem sinh viên đã có hồ sơ/đề tài nào chưa
        long countHoSo = hoSoRepository.countBySinhVien(sv);
        if (countHoSo > 0) {
            throw new IllegalStateException("Bạn đã đăng ký một đề tài tốt nghiệp trước đó rồi!");
        }

        // Kiểm tra đề tài còn mở cho đăng ký không
        if (!"DA_DUYET".equalsIgnoreCase(deTai.getTrangThai())) {
            throw new IllegalStateException("Đề tài này hiện không ở trạng thái sẵn sàng để đăng ký!");
        }

        // Tạo hồ sơ đồ án bước đầu cho sinh viên
        HoSo hoSo = new HoSo(
                sv,
                deTai,
                "DO_AN",
                null,
                "CHO_DUYET",
                "Sinh viên đăng ký đề tài trực tuyến trên hệ thống"
        );
        hoSo.setNgayNop(LocalDateTime.now());
        hoSoRepository.save(hoSo);

        // Chuyển trạng thái đề tài sang Đã đăng ký
        deTai.setTrangThai("DA_DANG_KY");
        deTaiRepository.save(deTai);
    }

    @Override
    @Transactional
    public void huyDangKyDeTai(Integer deTaiId, Integer sinhVienId) {
        DeTai deTai = getDeTaiById(deTaiId);
        SinhVien sv = sinhVienRepository.findById(sinhVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên!"));

        List<HoSo> list = hoSoRepository.findBySinhVien(sv);
        boolean found = false;
        for (HoSo hs : list) {
            if (hs.getDeTai() != null && hs.getDeTai().getDeTaiId().equals(deTaiId)) {
                found = true;
                String st = hs.getTrangThai();
                if (!"CHO_DUYET".equalsIgnoreCase(st) && !"YEU_CAU_CHINH_SUA".equalsIgnoreCase(st)) {
                    throw new IllegalStateException("Không thể hủy đăng ký sau khi hồ sơ đã được duyệt hoặc đã chuyển sang phản biện/bảo vệ!");
                }
                hoSoRepository.delete(hs);
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Bạn chưa đăng ký đề tài này!");
        }

        deTai.setTrangThai("DA_DUYET");
        deTaiRepository.save(deTai);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeTaiDto> getDeTaiByGiangVien(Integer giangVienId) {
        GiangVien gv = giangVienRepository.findById(giangVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên!"));
        return toDtoList(deTaiRepository.findByGiangVienHuongDan(gv));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeTaiDto> getDeTaiAvailableForRegistration() {
        return toDtoList(deTaiRepository.findByTrangThai("DA_DUYET"));
    }

    private List<DeTaiDto> toDtoList(List<DeTai> list) {
        List<DeTaiDto> dtos = new ArrayList<>();
        for (DeTai dt : list) {
            dtos.add(toDto(dt));
        }
        return dtos;
    }

    private DeTaiDto toDto(DeTai dt) {
        DeTaiDto dto = new DeTaiDto(
                dt.getDeTaiId(),
                dt.getMaDeTai(),
                dt.getTenDeTai(),
                dt.getMoTa(),
                dt.getLinhVuc(),
                dt.getGiangVienHuongDan() != null ? dt.getGiangVienHuongDan().getGiangVienId() : null,
                dt.getTrangThai()
        );

        dto.setCreatedAt(dt.getCreatedAt());

        if (dt.getGiangVienHuongDan() != null) {
            GiangVien gv = dt.getGiangVienHuongDan();
            dto.setTenGiangVienHuongDan(gv.getHoTen());
            dto.setHocViGiangVien(gv.getHocVi());
            if (gv.getKhoaBoMon() != null) {
                dto.setKhoaId(gv.getKhoaBoMon().getKhoaBoMonId());
                dto.setTenKhoa(gv.getKhoaBoMon().getTenKhoa());
            }
        }

        dto.setSoHoSo(hoSoRepository.countByDeTai(dt));

        List<HoSo> hoSos = hoSoRepository.findByDeTai(dt);
        if (!hoSos.isEmpty()) {
            HoSo latest = hoSos.get(0);
            if (latest.getSinhVien() != null) {
                dto.setSinhVienId(latest.getSinhVien().getSinhVienId());
                dto.setMaSinhVien(latest.getSinhVien().getMaSinhVien());
                dto.setTenSinhVien(latest.getSinhVien().getHoTen());
                dto.setLopSinhVien(latest.getSinhVien().getLop());
            }
        }

        return dto;
    }
}
