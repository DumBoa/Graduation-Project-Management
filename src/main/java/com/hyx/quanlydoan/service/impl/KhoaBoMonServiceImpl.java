package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.KhoaBoMonDto;
import com.hyx.quanlydoan.entity.KhoaBoMon;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.KhoaBoMonRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import com.hyx.quanlydoan.service.KhoaBoMonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class KhoaBoMonServiceImpl implements KhoaBoMonService {

    private final KhoaBoMonRepository khoaBoMonRepository;
    private final GiangVienRepository giangVienRepository;
    private final SinhVienRepository sinhVienRepository;

    public KhoaBoMonServiceImpl(KhoaBoMonRepository khoaBoMonRepository,
                               GiangVienRepository giangVienRepository,
                               SinhVienRepository sinhVienRepository) {
        this.khoaBoMonRepository = khoaBoMonRepository;
        this.giangVienRepository = giangVienRepository;
        this.sinhVienRepository = sinhVienRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<KhoaBoMonDto> getAllKhoaWithStats() {
        List<KhoaBoMon> list = khoaBoMonRepository.findAll();
        return toDtoList(list);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KhoaBoMonDto> searchKhoa(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllKhoaWithStats();
        }
        String cleanKw = keyword.trim();
        List<KhoaBoMon> list = khoaBoMonRepository.findByTenKhoaContainingIgnoreCaseOrMaKhoaContainingIgnoreCase(cleanKw, cleanKw);
        return toDtoList(list);
    }

    @Override
    @Transactional(readOnly = true)
    public KhoaBoMon getKhoaById(Integer id) {
        return khoaBoMonRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Khoa/Bộ môn có ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public KhoaBoMonDto getKhoaDtoById(Integer id) {
        KhoaBoMon k = getKhoaById(id);
        KhoaBoMonDto dto = new KhoaBoMonDto(k.getKhoaBoMonId(), k.getMaKhoa(), k.getTenKhoa(), k.getMoTa());
        dto.setSoLuongGiangVien(giangVienRepository.countByKhoaBoMon(k));
        dto.setSoLuongSinhVien(sinhVienRepository.countByKhoaBoMon(k));
        return dto;
    }

    @Override
    @Transactional
    public void createKhoa(KhoaBoMonDto dto) {
        if (khoaBoMonRepository.existsByMaKhoa(dto.getMaKhoa().trim())) {
            throw new IllegalArgumentException("Mã khoa '" + dto.getMaKhoa() + "' đã tồn tại trên hệ thống!");
        }

        KhoaBoMon k = new KhoaBoMon(
                dto.getMaKhoa().trim().toUpperCase(),
                dto.getTenKhoa().trim(),
                dto.getMoTa() != null ? dto.getMoTa().trim() : null
        );
        khoaBoMonRepository.save(k);
    }

    @Override
    @Transactional
    public void updateKhoa(Integer id, KhoaBoMonDto dto) {
        KhoaBoMon k = getKhoaById(id);

        String newMaKhoa = dto.getMaKhoa().trim().toUpperCase();
        if (!k.getMaKhoa().equalsIgnoreCase(newMaKhoa) && khoaBoMonRepository.existsByMaKhoa(newMaKhoa)) {
            throw new IllegalArgumentException("Mã khoa '" + newMaKhoa + "' đã tồn tại ở đơn vị khác!");
        }

        k.setMaKhoa(newMaKhoa);
        k.setTenKhoa(dto.getTenKhoa().trim());
        k.setMoTa(dto.getMoTa() != null ? dto.getMoTa().trim() : null);
        khoaBoMonRepository.save(k);
    }

    @Override
    @Transactional
    public void deleteKhoa(Integer id) {
        KhoaBoMon k = getKhoaById(id);

        long soGv = giangVienRepository.countByKhoaBoMon(k);
        if (soGv > 0) {
            throw new IllegalStateException("Không thể xóa Khoa '" + k.getTenKhoa() + "' vì đang có " + soGv + " giảng viên trực thuộc!");
        }

        long soSv = sinhVienRepository.countByKhoaBoMon(k);
        if (soSv > 0) {
            throw new IllegalStateException("Không thể xóa Khoa '" + k.getTenKhoa() + "' vì đang có " + soSv + " sinh viên trực thuộc!");
        }

        khoaBoMonRepository.delete(k);
    }

    private List<KhoaBoMonDto> toDtoList(List<KhoaBoMon> list) {
        List<KhoaBoMonDto> dtos = new ArrayList<>();
        for (KhoaBoMon k : list) {
            KhoaBoMonDto dto = new KhoaBoMonDto(k.getKhoaBoMonId(), k.getMaKhoa(), k.getTenKhoa(), k.getMoTa());
            dto.setSoLuongGiangVien(giangVienRepository.countByKhoaBoMon(k));
            dto.setSoLuongSinhVien(sinhVienRepository.countByKhoaBoMon(k));
            dtos.add(dto);
        }
        return dtos;
    }
}
