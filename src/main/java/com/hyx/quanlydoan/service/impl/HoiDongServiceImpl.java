package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.HoiDongDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.HoiDong;
import com.hyx.quanlydoan.entity.ThanhVienHoiDong;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.HoiDongRepository;
import com.hyx.quanlydoan.repository.LichBaoVeRepository;
import com.hyx.quanlydoan.repository.ThanhVienHoiDongRepository;
import com.hyx.quanlydoan.service.HoiDongService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class HoiDongServiceImpl implements HoiDongService {

    private final HoiDongRepository hoiDongRepository;
    private final ThanhVienHoiDongRepository thanhVienHoiDongRepository;
    private final GiangVienRepository giangVienRepository;
    private final LichBaoVeRepository lichBaoVeRepository;

    public HoiDongServiceImpl(HoiDongRepository hoiDongRepository,
                              ThanhVienHoiDongRepository thanhVienHoiDongRepository,
                              GiangVienRepository giangVienRepository,
                              LichBaoVeRepository lichBaoVeRepository) {
        this.hoiDongRepository = hoiDongRepository;
        this.thanhVienHoiDongRepository = thanhVienHoiDongRepository;
        this.giangVienRepository = giangVienRepository;
        this.lichBaoVeRepository = lichBaoVeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoiDongDto> getAllHoiDong() {
        return toDtoList(hoiDongRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public HoiDong getHoiDongById(Integer id) {
        return hoiDongRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hội đồng có ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public HoiDongDto getHoiDongDtoById(Integer id) {
        return toDto(getHoiDongById(id));
    }

    @Override
    @Transactional
    public void createHoiDong(HoiDongDto dto) {
        String cleanMa = dto.getMaHoiDong().trim().toUpperCase();
        if (hoiDongRepository.existsByMaHoiDong(cleanMa)) {
            throw new IllegalArgumentException("Mã hội đồng '" + cleanMa + "' đã tồn tại!");
        }

        HoiDong hd = new HoiDong(
                cleanMa,
                dto.getTenHoiDong().trim(),
                dto.getDiaDiem() != null ? dto.getDiaDiem().trim() : null,
                dto.getMoTa() != null ? dto.getMoTa().trim() : null,
                dto.getTrangThai() != null ? dto.getTrangThai() : "CHUA_BAO_VE"
        );
        hoiDongRepository.save(hd);
    }

    @Override
    @Transactional
    public void updateHoiDong(Integer id, HoiDongDto dto) {
        HoiDong hd = getHoiDongById(id);
        hd.setTenHoiDong(dto.getTenHoiDong().trim());
        hd.setDiaDiem(dto.getDiaDiem() != null ? dto.getDiaDiem().trim() : null);
        hd.setMoTa(dto.getMoTa() != null ? dto.getMoTa().trim() : null);
        if (dto.getTrangThai() != null) {
            hd.setTrangThai(dto.getTrangThai());
        }
        hoiDongRepository.save(hd);
    }

    @Override
    @Transactional
    public void deleteHoiDong(Integer id) {
        HoiDong hd = getHoiDongById(id);

        long soLich = lichBaoVeRepository.findByHoiDong(hd).size();
        if (soLich > 0) {
            throw new IllegalStateException("Không thể xóa hội đồng '" + hd.getTenHoiDong() + "' vì đã có " + soLich + " lịch bảo vệ!");
        }

        // Xóa thành viên hội đồng trước
        thanhVienHoiDongRepository.deleteByHoiDong(hd);
        hoiDongRepository.delete(hd);
    }

    @Override
    @Transactional
    public void themThanhVien(Integer hoiDongId, Integer giangVienId, String vaiTro) {
        HoiDong hd = getHoiDongById(hoiDongId);
        GiangVien gv = giangVienRepository.findById(giangVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên!"));

        if (thanhVienHoiDongRepository.existsByHoiDongAndGiangVien(hd, gv)) {
            throw new IllegalArgumentException("Giảng viên '" + gv.getHoTen() + "' đã có trong hội đồng này!");
        }

        ThanhVienHoiDong tv = new ThanhVienHoiDong(hd, gv, vaiTro != null ? vaiTro : "UY_VIEN");
        thanhVienHoiDongRepository.save(tv);
    }

    @Override
    @Transactional
    public void xoaThanhVien(Integer thanhVienHoiDongId) {
        thanhVienHoiDongRepository.deleteById(thanhVienHoiDongId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoiDongDto> getHoiDongByGiangVien(Integer giangVienId) {
        GiangVien gv = giangVienRepository.findById(giangVienId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên!"));
        List<ThanhVienHoiDong> memberships = thanhVienHoiDongRepository.findByGiangVien(gv);
        List<HoiDongDto> dtos = new ArrayList<>();
        for (ThanhVienHoiDong m : memberships) {
            HoiDongDto dto = toDto(m.getHoiDong());
            dto.setVaiTroCuaToi(m.getVaiTro());
            dtos.add(dto);
        }
        return dtos;
    }

    private List<HoiDongDto> toDtoList(List<HoiDong> list) {
        List<HoiDongDto> dtos = new ArrayList<>();
        for (HoiDong hd : list) {
            dtos.add(toDto(hd));
        }
        return dtos;
    }

    private HoiDongDto toDto(HoiDong hd) {
        HoiDongDto dto = new HoiDongDto(
                hd.getHoiDongId(),
                hd.getMaHoiDong(),
                hd.getTenHoiDong(),
                hd.getDiaDiem(),
                hd.getMoTa(),
                hd.getTrangThai()
        );

        List<ThanhVienHoiDong> members = thanhVienHoiDongRepository.findByHoiDong(hd);
        dto.setSoLuongThanhVien(members.size());

        List<HoiDongDto.ThanhVienDto> memberDtos = new ArrayList<>();
        for (ThanhVienHoiDong m : members) {
            GiangVien gv = m.getGiangVien();
            HoiDongDto.ThanhVienDto tvDto = new HoiDongDto.ThanhVienDto(
                    m.getThanhVienHoiDongId(),
                    gv != null ? gv.getGiangVienId() : null,
                    gv != null ? gv.getMaGiangVien() : null,
                    gv != null ? gv.getHoTen() : null,
                    gv != null ? gv.getHocVi() : null,
                    gv != null && gv.getKhoaBoMon() != null ? gv.getKhoaBoMon().getTenKhoa() : null,
                    m.getVaiTro()
            );
            memberDtos.add(tvDto);

            if ("CHU_TICH".equalsIgnoreCase(m.getVaiTro()) && gv != null) {
                dto.setTenChuTich(gv.getHocVi() + " " + gv.getHoTen());
            } else if ("THU_KY".equalsIgnoreCase(m.getVaiTro()) && gv != null) {
                dto.setTenThuKy(gv.getHocVi() + " " + gv.getHoTen());
            }
        }
        dto.setDanhSachThanhVien(memberDtos);

        dto.setSoLuongSinhVien(lichBaoVeRepository.findByHoiDong(hd).size());
        return dto;
    }
}
