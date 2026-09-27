package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.SinhVienDto;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.KhoaBoMon;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.entity.TaiKhoan;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.KhoaBoMonRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import com.hyx.quanlydoan.repository.TaiKhoanRepository;
import com.hyx.quanlydoan.service.SinhVienService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SinhVienServiceImpl implements SinhVienService {

    private final SinhVienRepository sinhVienRepository;
    private final KhoaBoMonRepository khoaBoMonRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final HoSoRepository hoSoRepository;
    private final PasswordEncoder passwordEncoder;

    public SinhVienServiceImpl(SinhVienRepository sinhVienRepository,
                               KhoaBoMonRepository khoaBoMonRepository,
                               TaiKhoanRepository taiKhoanRepository,
                               HoSoRepository hoSoRepository,
                               PasswordEncoder passwordEncoder) {
        this.sinhVienRepository = sinhVienRepository;
        this.khoaBoMonRepository = khoaBoMonRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.hoSoRepository = hoSoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SinhVienDto> getAllSinhVien() {
        return toDtoList(sinhVienRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SinhVienDto> searchSinhVien(String keyword, Integer khoaId) {
        List<SinhVien> list;
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            list = sinhVienRepository.findByHoTenContainingIgnoreCaseOrMaSinhVienContainingIgnoreCaseOrEmailContainingIgnoreCase(kw, kw, kw);
        } else {
            list = sinhVienRepository.findAll();
        }

        if (khoaId != null) {
            list = list.stream()
                    .filter(s -> s.getKhoaBoMon() != null && s.getKhoaBoMon().getKhoaBoMonId().equals(khoaId))
                    .toList();
        }

        return toDtoList(list);
    }

    @Override
    @Transactional(readOnly = true)
    public SinhVien getSinhVienById(Integer id) {
        return sinhVienRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Sinh viên có ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public SinhVienDto getSinhVienDtoById(Integer id) {
        SinhVien sv = getSinhVienById(id);
        return toDto(sv);
    }

    @Override
    @Transactional
    public void createSinhVien(SinhVienDto dto) {
        String cleanMaSv = dto.getMaSinhVien().trim().toUpperCase();
        if (sinhVienRepository.existsByMaSinhVien(cleanMaSv)) {
            throw new IllegalArgumentException("Mã sinh viên '" + cleanMaSv + "' đã tồn tại trên hệ thống!");
        }

        String cleanEmail = dto.getEmail().trim().toLowerCase();
        if (sinhVienRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email '" + cleanEmail + "' đã được sử dụng bởi một sinh viên khác!");
        }

        KhoaBoMon khoa = khoaBoMonRepository.findById(dto.getKhoaBoMonId())
                .orElseThrow(() -> new IllegalArgumentException("Khoa / Bộ môn được chọn không hợp lệ!"));

        // Tự động tạo Tài khoản hệ thống cho Sinh viên (ROLE_SINH_VIEN)
        String username = (dto.getTenDangNhap() != null && !dto.getTenDangNhap().trim().isEmpty())
                ? dto.getTenDangNhap().trim().toLowerCase()
                : cleanMaSv.toLowerCase();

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
                "ROLE_SINH_VIEN",
                true
        );
        taiKhoanRepository.save(tk);

        SinhVien sv = new SinhVien(
                cleanMaSv,
                dto.getHoTen().trim(),
                cleanEmail,
                dto.getSoDienThoai() != null ? dto.getSoDienThoai().trim() : null,
                dto.getLop() != null ? dto.getLop().trim().toUpperCase() : null,
                khoa,
                tk
        );
        sinhVienRepository.save(sv);
    }

    @Override
    @Transactional
    public void updateSinhVien(Integer id, SinhVienDto dto) {
        SinhVien sv = getSinhVienById(id);

        String cleanEmail = dto.getEmail().trim().toLowerCase();
        if (!sv.getEmail().equalsIgnoreCase(cleanEmail) && sinhVienRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email '" + cleanEmail + "' đã thuộc về một sinh viên khác!");
        }

        KhoaBoMon khoa = khoaBoMonRepository.findById(dto.getKhoaBoMonId())
                .orElseThrow(() -> new IllegalArgumentException("Khoa / Bộ môn được chọn không hợp lệ!"));

        sv.setHoTen(dto.getHoTen().trim());
        sv.setEmail(cleanEmail);
        sv.setSoDienThoai(dto.getSoDienThoai() != null ? dto.getSoDienThoai().trim() : null);
        sv.setLop(dto.getLop() != null ? dto.getLop().trim().toUpperCase() : null);
        sv.setKhoaBoMon(khoa);
        sinhVienRepository.save(sv);

        // Đồng bộ họ tên và email sang tài khoản đăng nhập liên kết
        if (sv.getTaiKhoan() != null) {
            TaiKhoan tk = sv.getTaiKhoan();
            tk.setHoTen(dto.getHoTen().trim());
            tk.setEmail(cleanEmail);
            taiKhoanRepository.save(tk);
        }
    }

    @Override
    @Transactional
    public void deleteSinhVien(Integer id) {
        SinhVien sv = getSinhVienById(id);

        long soHoSo = hoSoRepository.countBySinhVien(sv);
        if (soHoSo > 0) {
            throw new IllegalStateException("Không thể xóa Sinh viên '" + sv.getHoTen() + "' vì đã có " + soHoSo + " hồ sơ / đồ án trong hệ thống!");
        }

        TaiKhoan tk = sv.getTaiKhoan();
        sinhVienRepository.delete(sv);

        if (tk != null) {
            taiKhoanRepository.delete(tk);
        }
    }

    @Override
    @Transactional
    public boolean toggleTrangThaiTaiKhoan(Integer id) {
        SinhVien sv = getSinhVienById(id);
        TaiKhoan tk = sv.getTaiKhoan();
        if (tk == null) {
            throw new IllegalStateException("Sinh viên '" + sv.getHoTen() + "' chưa có tài khoản hệ thống!");
        }
        boolean newStatus = !Boolean.TRUE.equals(tk.getTrangThai());
        tk.setTrangThai(newStatus);
        taiKhoanRepository.save(tk);
        return newStatus;
    }

    @Override
    @Transactional
    public void resetMatKhau(Integer id, String newPassword) {
        SinhVien sv = getSinhVienById(id);
        TaiKhoan tk = sv.getTaiKhoan();
        if (tk == null) {
            throw new IllegalStateException("Sinh viên '" + sv.getHoTen() + "' chưa có tài khoản hệ thống!");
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
                SinhVien sv = sinhVienRepository.findById(id).orElse(null);
                if (sv != null && sv.getTaiKhoan() != null) {
                    sv.getTaiKhoan().setTrangThai(status);
                    taiKhoanRepository.save(sv.getTaiKhoan());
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
                SinhVien sv = sinhVienRepository.findById(id).orElse(null);
                if (sv != null) {
                    long soHoSo = hoSoRepository.countBySinhVien(sv);
                    if (soHoSo > 0) {
                        skipped++;
                    } else {
                        TaiKhoan tk = sv.getTaiKhoan();
                        sinhVienRepository.delete(sv);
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

                String maSv = parts[0].trim();
                if (firstLine && (maSv.equalsIgnoreCase("Mã SV") || maSv.equalsIgnoreCase("MSSV") || maSv.equalsIgnoreCase("Mã Sinh Viên"))) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;

                if (maSv.isEmpty()) continue;
                String cleanMaSv = maSv.toUpperCase();
                if (sinhVienRepository.existsByMaSinhVien(cleanMaSv)) {
                    continue;
                }

                String hoTen = parts[1].trim();
                String lop = parts.length > 2 ? parts[2].trim().toUpperCase() : "";
                String maKhoa = parts.length > 3 ? parts[3].trim() : "";
                String email = parts.length > 4 ? parts[4].trim().toLowerCase() : "";
                String soDienThoai = parts.length > 5 ? parts[5].trim() : "";

                if (email.isEmpty() || sinhVienRepository.existsByEmail(email)) {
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

                String username = cleanMaSv.toLowerCase();
                if (taiKhoanRepository.existsByTenDangNhap(username)) {
                    continue;
                }

                TaiKhoan tk = new TaiKhoan(
                        username,
                        passwordEncoder.encode("123456"),
                        hoTen,
                        email,
                        "ROLE_SINH_VIEN",
                        true
                );
                taiKhoanRepository.save(tk);

                SinhVien sv = new SinhVien(
                        cleanMaSv,
                        hoTen,
                        email,
                        soDienThoai.isEmpty() ? null : soDienThoai,
                        lop.isEmpty() ? null : lop,
                        khoa,
                        tk
                );
                sinhVienRepository.save(sv);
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

    private List<SinhVienDto> toDtoList(List<SinhVien> list) {
        List<SinhVienDto> dtos = new ArrayList<>();
        for (SinhVien sv : list) {
            dtos.add(toDto(sv));
        }
        return dtos;
    }

    private SinhVienDto toDto(SinhVien sv) {
        SinhVienDto dto = new SinhVienDto(
                sv.getSinhVienId(),
                sv.getMaSinhVien(),
                sv.getHoTen(),
                sv.getEmail(),
                sv.getSoDienThoai(),
                sv.getLop(),
                sv.getKhoaBoMon() != null ? sv.getKhoaBoMon().getKhoaBoMonId() : null
        );

        if (sv.getKhoaBoMon() != null) {
            dto.setTenKhoa(sv.getKhoaBoMon().getTenKhoa());
        }

        if (sv.getTaiKhoan() != null) {
            dto.setTenDangNhap(sv.getTaiKhoan().getTenDangNhap());
            dto.setTrangThaiTaiKhoan(sv.getTaiKhoan().getTrangThai());
        }

        dto.setSoHoSo(hoSoRepository.countBySinhVien(sv));

        Optional<HoSo> latestHoSo = hoSoRepository.findFirstBySinhVienOrderByNgayNopDesc(sv);
        if (latestHoSo.isPresent()) {
            HoSo hs = latestHoSo.get();
            dto.setTrangThaiHoSo(hs.getTrangThai());
            if (hs.getDeTai() != null) {
                dto.setMaDeTai(hs.getDeTai().getMaDeTai());
                dto.setTenDeTai(hs.getDeTai().getTenDeTai());
                if (hs.getDeTai().getGiangVienHuongDan() != null) {
                    dto.setGvHuongDan(hs.getDeTai().getGiangVienHuongDan().getHoTen());
                }
            }
        }

        return dto;
    }
}
