package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.dto.PhanBienDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.PhanBien;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.PhanBienRepository;
import com.hyx.quanlydoan.service.PhanBienService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PhanBienServiceImpl implements PhanBienService {

    private final PhanBienRepository phanBienRepository;
    private final HoSoRepository hoSoRepository;
    private final GiangVienRepository giangVienRepository;

    public PhanBienServiceImpl(PhanBienRepository phanBienRepository,
                               HoSoRepository hoSoRepository,
                               GiangVienRepository giangVienRepository) {
        this.phanBienRepository = phanBienRepository;
        this.hoSoRepository = hoSoRepository;
        this.giangVienRepository = giangVienRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PhanBienDto> getAllPhanBien() {
        return toDtoList(phanBienRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PhanBienDto> getPhanBienByGiangVien(Integer giangVienId) {
        GiangVien gv = giangVienRepository.findById(giangVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên!"));
        return toDtoList(phanBienRepository.findByGiangVien(gv));
    }

    @Override
    @Transactional(readOnly = true)
    public PhanBienDto getPhanBienDtoById(Integer id) {
        PhanBien pb = phanBienRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin phản biện ID: " + id));
        return toDto(pb);
    }

    @Override
    @Transactional
    public void phanCongPhanBien(Integer hoSoId, Integer giangVienId) {
        HoSo hoSo = hoSoRepository.findById(hoSoId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ đồ án!"));
        GiangVien gv = giangVienRepository.findById(giangVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên phản biện!"));

        // Quy tắc nghiệp vụ bắt buộc: GV phản biện không được trùng với GV hướng dẫn
        if (hoSo.getDeTai() != null && hoSo.getDeTai().getGiangVienHuongDan() != null) {
            Integer gvhdId = hoSo.getDeTai().getGiangVienHuongDan().getGiangVienId();
            if (gvhdId.equals(giangVienId)) {
                throw new IllegalArgumentException("Giảng viên hướng dẫn không được phép kiêm nhiệm vai trò giảng viên phản biện cho chính đề tài này!");
            }
        }

        // Kiểm tra hồ sơ đã phân công phản biện chưa
        List<PhanBien> existing = phanBienRepository.findByHoSo(hoSo);
        if (!existing.isEmpty()) {
            throw new IllegalStateException("Hồ sơ này đã được phân công phản biện trước đó!");
        }

        PhanBien pb = new PhanBien();
        pb.setHoSo(hoSo);
        pb.setGiangVien(gv);
        phanBienRepository.save(pb);

        // Cập nhật trạng thái hồ sơ sang Đang phản biện
        hoSo.setTrangThai("DANG_PHAN_BIEN");
        hoSoRepository.save(hoSo);
    }

    @Override
    @Transactional
    public void chamDiemPhanBien(Integer phanBienId, BigDecimal diem, String nhanXet, String filePhanBien) {
        chamDiemPhanBien(phanBienId, null, diem, nhanXet, filePhanBien);
    }

    @Override
    @Transactional
    public void chamDiemPhanBien(Integer phanBienId, Integer giangVienId, BigDecimal diem, String nhanXet, String filePhanBien) {
        PhanBien pb = phanBienRepository.findById(phanBienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ phản biện!"));

        if (giangVienId != null && (pb.getGiangVien() == null || !pb.getGiangVien().getGiangVienId().equals(giangVienId))) {
            throw new IllegalArgumentException("Bạn không được phân công phản biện đề tài này!");
        }

        if (diem == null || diem.compareTo(BigDecimal.ZERO) < 0 || diem.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("Điểm phản biện phải nằm trong thang điểm từ 0.0 đến 10.0!");
        }

        pb.setDiem(diem);
        pb.setNhanXet(nhanXet != null ? nhanXet.trim() : null);
        pb.setFilePhanBien(filePhanBien != null ? filePhanBien.trim() : null);
        pb.setNgayPhanBien(LocalDateTime.now());
        phanBienRepository.save(pb);

        // Cập nhật trạng thái hồ sơ
        HoSo hoSo = pb.getHoSo();
        if (hoSo != null) {
            if (diem.compareTo(new BigDecimal("5.0")) >= 0) {
                hoSo.setTrangThai("DA_PHAN_BIEN"); // Đạt điều kiện ra hội đồng
            } else {
                hoSo.setTrangThai("YEU_CAU_CHINH_SUA"); // Điểm phản biện < 5 -> Chưa đủ điều kiện
            }
            hoSoRepository.save(hoSo);
        }
    }

    @Override
    @Transactional
    public void xoaPhanCong(Integer phanBienId) {
        PhanBien pb = phanBienRepository.findById(phanBienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phân công phản biện!"));

        if (pb.getDiem() != null) {
            throw new IllegalStateException("Không thể xóa phân công phản biện đã có điểm đánh giá!");
        }

        HoSo hoSo = pb.getHoSo();
        phanBienRepository.delete(pb);

        if (hoSo != null) {
            hoSo.setTrangThai("DA_DUYET"); // Trả về trạng thái đã duyệt chờ phân công lại
            hoSoRepository.save(hoSo);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoSoDto> getHoSoChoPhanBien() {
        List<HoSo> list = hoSoRepository.findByTrangThai("DA_DUYET");
        List<HoSoDto> dtos = new ArrayList<>();
        for (HoSo hs : list) {
            if (phanBienRepository.findByHoSo(hs).isEmpty()) {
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
                        dto.setNguoiDuyetId(hs.getDeTai().getGiangVienHuongDan().getGiangVienId());
                    }
                }
                dto.setFilePath(hs.getFilePath());
                dto.setLoai(hs.getLoai());
                dtos.add(dto);
            }
        }
        return dtos;
    }

    private List<PhanBienDto> toDtoList(List<PhanBien> list) {
        List<PhanBienDto> dtos = new ArrayList<>();
        for (PhanBien pb : list) {
            dtos.add(toDto(pb));
        }
        return dtos;
    }

    private PhanBienDto toDto(PhanBien pb) {
        PhanBienDto dto = new PhanBienDto(
                pb.getPhanBienId(),
                pb.getHoSo() != null ? pb.getHoSo().getHoSoId() : null,
                pb.getGiangVien() != null ? pb.getGiangVien().getGiangVienId() : null,
                pb.getNhanXet(),
                pb.getDiem(),
                pb.getFilePhanBien()
        );

        dto.setNgayPhanBien(pb.getNgayPhanBien());

        if (pb.getDiem() != null) {
            dto.setKetLuan(pb.getDiem().compareTo(new BigDecimal("5.0")) >= 0 ? "DAT" : "KHONG_DAT");
        } else {
            dto.setKetLuan("CHUA_CHAM");
        }

        if (pb.getHoSo() != null) {
            HoSo hs = pb.getHoSo();
            dto.setFilePathHoSo(hs.getFilePath());
            if (hs.getSinhVien() != null) {
                dto.setTenSinhVien(hs.getSinhVien().getHoTen());
                dto.setMaSinhVien(hs.getSinhVien().getMaSinhVien());
                dto.setLopSinhVien(hs.getSinhVien().getLop());
                dto.setEmailSinhVien(hs.getSinhVien().getEmail());
            }
            if (hs.getDeTai() != null) {
                dto.setDeTaiId(hs.getDeTai().getDeTaiId());
                dto.setMaDeTai(hs.getDeTai().getMaDeTai());
                dto.setTenDeTai(hs.getDeTai().getTenDeTai());
                if (hs.getDeTai().getGiangVienHuongDan() != null) {
                    dto.setGvHuongDanId(hs.getDeTai().getGiangVienHuongDan().getGiangVienId());
                    dto.setTenGvHuongDan(hs.getDeTai().getGiangVienHuongDan().getHoTen());
                }
            }
        }

        if (pb.getGiangVien() != null) {
            GiangVien gv = pb.getGiangVien();
            dto.setTenGiangVienPhanBien(gv.getHoTen());
            dto.setHocViGiangVienPhanBien(gv.getHocVi());
            dto.setEmailGiangVienPhanBien(gv.getEmail());
        }

        return dto;
    }
}
