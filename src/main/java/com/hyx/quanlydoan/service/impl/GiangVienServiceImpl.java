package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.GiangVienDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.entity.KhoaBoMon;
import com.hyx.quanlydoan.entity.TaiKhoan;
import com.hyx.quanlydoan.repository.*;
import com.hyx.quanlydoan.service.GiangVienService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class GiangVienServiceImpl implements GiangVienService {

    private final GiangVienRepository giangVienRepository;
    private final KhoaBoMonRepository khoaBoMonRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final DeTaiRepository deTaiRepository;
    private final PhanBienRepository phanBienRepository;
    private final ThanhVienHoiDongRepository thanhVienHoiDongRepository;
    private final PasswordEncoder passwordEncoder;

    public GiangVienServiceImpl(GiangVienRepository giangVienRepository,
                               KhoaBoMonRepository khoaBoMonRepository,
                               TaiKhoanRepository taiKhoanRepository,
                               DeTaiRepository deTaiRepository,
                               PhanBienRepository phanBienRepository,
                               ThanhVienHoiDongRepository thanhVienHoiDongRepository,
                               PasswordEncoder passwordEncoder) {
        this.giangVienRepository = giangVienRepository;
        this.khoaBoMonRepository = khoaBoMonRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.deTaiRepository = deTaiRepository;
        this.phanBienRepository = phanBienRepository;
        this.thanhVienHoiDongRepository = thanhVienHoiDongRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GiangVienDto> getAllGiangVien() {
        return toDtoList(giangVienRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GiangVienDto> searchGiangVien(String keyword, Integer khoaId) {
        List<GiangVien> list;
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            list = giangVienRepository.findByHoTenContainingIgnoreCaseOrMaGiangVienContainingIgnoreCaseOrEmailContainingIgnoreCase(kw, kw, kw);
        } else {
            list = giangVienRepository.findAll();
        }

        // Lọc theo Khoa nếu có chọn
        if (khoaId != null) {
            list = list.stream()
                    .filter(g -> g.getKhoaBoMon() != null && g.getKhoaBoMon().getKhoaBoMonId().equals(khoaId))
                    .toList();
        }

        return toDtoList(list);
    }

    @Override
    @Transactional(readOnly = true)
    public GiangVien getGiangVienById(Integer id) {
        return giangVienRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Giảng viên có ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public GiangVienDto getGiangVienDtoById(Integer id) {
        GiangVien gv = getGiangVienById(id);
        return toDto(gv);
    }

    @Override
    @Transactional
    public void createGiangVien(GiangVienDto dto) {
        String cleanMaGv = dto.getMaGiangVien().trim().toUpperCase();
        if (giangVienRepository.existsByMaGiangVien(cleanMaGv)) {
            throw new IllegalArgumentException("Mã giảng viên '" + cleanMaGv + "' đã tồn tại trên hệ thống!");
        }

        String cleanEmail = dto.getEmail().trim().toLowerCase();
        if (giangVienRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email '" + cleanEmail + "' đã được sử dụng bởi một giảng viên khác!");
        }

        KhoaBoMon khoa = khoaBoMonRepository.findById(dto.getKhoaBoMonId())
                .orElseThrow(() -> new IllegalArgumentException("Khoa / Bộ môn được chọn không hợp lệ!"));

        // Tự động tạo Tài khoản đăng nhập hệ thống cho Giảng viên
        String username = (dto.getTenDangNhap() != null && !dto.getTenDangNhap().trim().isEmpty())
                ? dto.getTenDangNhap().trim().toLowerCase()
                : cleanMaGv.toLowerCase();

        if (taiKhoanRepository.existsByTenDangNhap(username)) {
            throw new IllegalArgumentException("Tên đăng nhập '" + username + "' đã tồn tại!");
        }

        String rawPassword = (dto.getMatKhau() != null && !dto.getMatKhau().trim().isEmpty())
                ? dto.getMatKhau().trim()
                : "123456";

        TaiKhoan tk = new TaiKhoan(
                username,
                passwordEncoder.encode(rawPassword),
                dto.getHoTen().trim(),
                cleanEmail,
                "ROLE_GIANG_VIEN",
                true
        );
        taiKhoanRepository.save(tk);

        GiangVien gv = new GiangVien(
                cleanMaGv,
                dto.getHoTen().trim(),
                cleanEmail,
                dto.getSoDienThoai() != null ? dto.getSoDienThoai().trim() : null,
                dto.getHocVi() != null ? dto.getHocVi().trim() : "Thạc sĩ",
                khoa,
                tk
        );
        giangVienRepository.save(gv);
    }

    @Override
    @Transactional
    public void updateGiangVien(Integer id, GiangVienDto dto) {
        GiangVien gv = getGiangVienById(id);

        String cleanEmail = dto.getEmail().trim().toLowerCase();
        if (!gv.getEmail().equalsIgnoreCase(cleanEmail) && giangVienRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email '" + cleanEmail + "' đã thuộc về một giảng viên khác!");
        }

        KhoaBoMon khoa = khoaBoMonRepository.findById(dto.getKhoaBoMonId())
                .orElseThrow(() -> new IllegalArgumentException("Khoa / Bộ môn được chọn không hợp lệ!"));

        gv.setHoTen(dto.getHoTen().trim());
        gv.setEmail(cleanEmail);
        gv.setSoDienThoai(dto.getSoDienThoai() != null ? dto.getSoDienThoai().trim() : null);
        gv.setHocVi(dto.getHocVi() != null ? dto.getHocVi().trim() : "Thạc sĩ");
        gv.setKhoaBoMon(khoa);
        giangVienRepository.save(gv);

        // Đồng bộ họ tên và email sang tài khoản đăng nhập liên kết
        if (gv.getTaiKhoan() != null) {
            TaiKhoan tk = gv.getTaiKhoan();
            tk.setHoTen(dto.getHoTen().trim());
            tk.setEmail(cleanEmail);
            taiKhoanRepository.save(tk);
        }
    }

    @Override
    @Transactional
    public void deleteGiangVien(Integer id) {
        GiangVien gv = getGiangVienById(id);

        long soDeTai = deTaiRepository.countByGiangVienHuongDan(gv);
        if (soDeTai > 0) {
            throw new IllegalStateException("Không thể xóa Giảng viên '" + gv.getHoTen() + "' vì đang hướng dẫn " + soDeTai + " đề tài tốt nghiệp!");
        }

        long soPhanBien = phanBienRepository.countByGiangVien(gv);
        if (soPhanBien > 0) {
            throw new IllegalStateException("Không thể xóa Giảng viên '" + gv.getHoTen() + "' vì đã được phân công phản biện " + soPhanBien + " đồ án!");
        }

        long soHoiDong = thanhVienHoiDongRepository.countByGiangVien(gv);
        if (soHoiDong > 0) {
            throw new IllegalStateException("Không thể xóa Giảng viên '" + gv.getHoTen() + "' vì đang là thành viên của " + soHoiDong + " hội đồng bảo vệ!");
        }

        TaiKhoan tk = gv.getTaiKhoan();
        giangVienRepository.delete(gv);

        if (tk != null) {
            taiKhoanRepository.delete(tk);
        }
    }

    @Override
    @Transactional
    public boolean toggleTrangThaiTaiKhoan(Integer id) {
        GiangVien gv = getGiangVienById(id);
        TaiKhoan tk = gv.getTaiKhoan();
        if (tk == null) {
            throw new IllegalStateException("Giảng viên '" + gv.getHoTen() + "' chưa có tài khoản hệ thống!");
        }
        boolean newStatus = !Boolean.TRUE.equals(tk.getTrangThai());
        tk.setTrangThai(newStatus);
        taiKhoanRepository.save(tk);
        return newStatus;
    }

    @Override
    @Transactional
    public void resetMatKhau(Integer id, String newPassword) {
        GiangVien gv = getGiangVienById(id);
        TaiKhoan tk = gv.getTaiKhoan();
        if (tk == null) {
            throw new IllegalStateException("Giảng viên '" + gv.getHoTen() + "' chưa có tài khoản hệ thống!");
        }
        String pass = (newPassword != null && !newPassword.trim().isEmpty()) ? newPassword.trim() : "123456";
        tk.setMatKhau(passwordEncoder.encode(pass));
        taiKhoanRepository.save(tk);
    }

    @Override
    @Transactional
    public int bulkToggleStatus(List<Integer> ids, boolean status) {
        if (ids == null || ids.isEmpty()) return 0;
        int count = 0;
        for (Integer id : ids) {
            try {
                GiangVien gv = giangVienRepository.findById(id).orElse(null);
                if (gv != null && gv.getTaiKhoan() != null) {
                    gv.getTaiKhoan().setTrangThai(status);
                    taiKhoanRepository.save(gv.getTaiKhoan());
                    count++;
                }
            } catch (Exception ignored) {}
        }
        return count;
    }

    @Override
    @Transactional
    public int[] bulkDelete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return new int[]{0, 0};
        int deleted = 0;
        int skipped = 0;
        for (Integer id : ids) {
            try {
                GiangVien gv = giangVienRepository.findById(id).orElse(null);
                if (gv != null) {
                    long soDeTai = deTaiRepository.countByGiangVienHuongDan(gv);
                    long soPhanBien = phanBienRepository.countByGiangVien(gv);
                    long soHoiDong = thanhVienHoiDongRepository.countByGiangVien(gv);

                    if (soDeTai > 0 || soPhanBien > 0 || soHoiDong > 0) {
                        skipped++;
                    } else {
                        TaiKhoan tk = gv.getTaiKhoan();
                        giangVienRepository.delete(gv);
                        if (tk != null) {
                            taiKhoanRepository.delete(tk);
                        }
                        deleted++;
                    }
                }
            } catch (Exception e) {
                skipped++;
            }
        }
        return new int[]{deleted, skipped};
    }

    @Override
    @Transactional
    public int importFromCsv(byte[] csvBytes) {
        if (csvBytes == null || csvBytes.length == 0) return 0;
        int importedCount = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(csvBytes), StandardCharsets.UTF_8))) {
            String line;
            boolean firstLine = true;
            List<KhoaBoMon> allKhoa = khoaBoMonRepository.findAll();
            KhoaBoMon defaultKhoa = allKhoa.isEmpty() ? null : allKhoa.get(0);

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (firstLine && line.startsWith("\uFEFF")) {
                    line = line.substring(1).trim();
                }

                String[] parts = parseCsvLine(line);
                if (parts.length < 5) continue;

                String maGv = parts[0].trim();
                if (firstLine && (maGv.equalsIgnoreCase("Mã GV") || maGv.equalsIgnoreCase("Mã Giảng Viên") || maGv.equalsIgnoreCase("MGV"))) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;

                if (maGv.isEmpty()) continue;
                String cleanMaGv = maGv.toUpperCase();
                if (giangVienRepository.existsByMaGiangVien(cleanMaGv)) {
                    continue;
                }

                String hoTen = parts[1].trim();
                String hocVi = parts.length > 2 && !parts[2].trim().isEmpty() ? parts[2].trim() : "Thạc sĩ";
                String maKhoa = parts.length > 3 ? parts[3].trim() : "";
                String email = parts.length > 4 ? parts[4].trim().toLowerCase() : "";
                String soDienThoai = parts.length > 5 ? parts[5].trim() : "";

                if (email.isEmpty() || giangVienRepository.existsByEmail(email)) {
                    continue;
                }

                KhoaBoMon khoa = null;
                if (!maKhoa.isEmpty()) {
                    khoa = khoaBoMonRepository.findByMaKhoa(maKhoa).orElse(null);
                }
                if (khoa == null) {
                    khoa = defaultKhoa;
                }
                if (khoa == null) continue;

                String username = cleanMaGv.toLowerCase();
                if (taiKhoanRepository.existsByTenDangNhap(username)) {
                    continue;
                }

                TaiKhoan tk = new TaiKhoan(
                        username,
                        passwordEncoder.encode("123456"),
                        hoTen,
                        email,
                        "ROLE_GIANG_VIEN",
                        true
                );
                taiKhoanRepository.save(tk);

                GiangVien gv = new GiangVien(
                        cleanMaGv,
                        hoTen,
                        email,
                        soDienThoai.isEmpty() ? null : soDienThoai,
                        hocVi,
                        khoa,
                        tk
                );
                giangVienRepository.save(gv);
                importedCount++;
            }
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xử lý file CSV: " + e.getMessage(), e);
        }
        return importedCount;
    }

    private String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().trim());
        return tokens.toArray(new String[0]);
    }

    private List<GiangVienDto> toDtoList(List<GiangVien> list) {
        List<GiangVienDto> dtos = new ArrayList<>();
        for (GiangVien gv : list) {
            dtos.add(toDto(gv));
        }
        return dtos;
    }

    private GiangVienDto toDto(GiangVien gv) {
        GiangVienDto dto = new GiangVienDto(
                gv.getGiangVienId(),
                gv.getMaGiangVien(),
                gv.getHoTen(),
                gv.getEmail(),
                gv.getSoDienThoai(),
                gv.getHocVi(),
                gv.getKhoaBoMon() != null ? gv.getKhoaBoMon().getKhoaBoMonId() : null
        );

        if (gv.getKhoaBoMon() != null) {
            dto.setTenKhoa(gv.getKhoaBoMon().getTenKhoa());
        }

        if (gv.getTaiKhoan() != null) {
            dto.setTenDangNhap(gv.getTaiKhoan().getTenDangNhap());
            dto.setTrangThaiTaiKhoan(gv.getTaiKhoan().getTrangThai());
        }

        dto.setSoDeTaiHuongDan(deTaiRepository.countByGiangVienHuongDan(gv));
        dto.setSoHoSoPhanBien(phanBienRepository.countByGiangVien(gv));
        dto.setSoHoiDongThamGia(thanhVienHoiDongRepository.countByGiangVien(gv));

        List<com.hyx.quanlydoan.entity.DeTai> deTais = deTaiRepository.findByGiangVienHuongDan(gv);
        List<String> dtNames = new ArrayList<>();
        for (com.hyx.quanlydoan.entity.DeTai dt : deTais) {
            dtNames.add(dt.getMaDeTai() + " - " + dt.getTenDeTai());
        }
        dto.setDanhSachDeTai(dtNames);

        return dto;
    }
}
