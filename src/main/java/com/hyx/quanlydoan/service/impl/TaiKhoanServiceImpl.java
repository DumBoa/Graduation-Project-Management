package com.hyx.quanlydoan.service.impl;

import com.hyx.quanlydoan.dto.TaiKhoanDto;
import com.hyx.quanlydoan.entity.TaiKhoan;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import com.hyx.quanlydoan.repository.TaiKhoanRepository;
import com.hyx.quanlydoan.service.TaiKhoanService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaiKhoanServiceImpl implements TaiKhoanService {

    private final TaiKhoanRepository taiKhoanRepository;
    private final SinhVienRepository sinhVienRepository;
    private final GiangVienRepository giangVienRepository;
    private final PasswordEncoder passwordEncoder;

    public TaiKhoanServiceImpl(TaiKhoanRepository taiKhoanRepository,
                               SinhVienRepository sinhVienRepository,
                               GiangVienRepository giangVienRepository,
                               PasswordEncoder passwordEncoder) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.giangVienRepository = giangVienRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaiKhoanDto> getAllTaiKhoan(String search, String vaiTro, Boolean trangThai) {
        return taiKhoanRepository.findAll().stream()
                .filter(tk -> {
                    if (search != null && !search.trim().isEmpty()) {
                        String s = search.trim().toLowerCase();
                        boolean matchTen = tk.getTenDangNhap() != null && tk.getTenDangNhap().toLowerCase().contains(s);
                        boolean matchHoTen = tk.getHoTen() != null && tk.getHoTen().toLowerCase().contains(s);
                        boolean matchEmail = tk.getEmail() != null && tk.getEmail().toLowerCase().contains(s);
                        if (!matchTen && !matchHoTen && !matchEmail) return false;
                    }
                    if (vaiTro != null && !vaiTro.trim().isEmpty()) {
                        if (!vaiTro.equalsIgnoreCase(tk.getVaiTro())) return false;
                    }
                    if (trangThai != null) {
                        if (!trangThai.equals(tk.getTrangThai())) return false;
                    }
                    return true;
                })
                .sorted(Comparator.comparing(TaiKhoan::getTaiKhoanId))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TaiKhoanDto getById(Integer id) {
        TaiKhoan tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản ID: " + id));
        return toDto(tk);
    }

    @Override
    @Transactional
    public void taoTaiKhoan(TaiKhoanDto dto) {
        if (taiKhoanRepository.existsByTenDangNhap(dto.getTenDangNhap().trim())) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại trong hệ thống: " + dto.getTenDangNhap());
        }
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            if (taiKhoanRepository.existsByEmail(dto.getEmail().trim())) {
                throw new RuntimeException("Email đã được sử dụng: " + dto.getEmail());
            }
        }

        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(dto.getTenDangNhap().trim());
        String rawPass = (dto.getMatKhau() != null && !dto.getMatKhau().trim().isEmpty()) ? dto.getMatKhau().trim() : "123456";
        tk.setMatKhau(passwordEncoder.encode(rawPass));
        tk.setHoTen(dto.getHoTen().trim());
        tk.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : null);
        tk.setVaiTro(dto.getVaiTro());
        tk.setTrangThai(dto.getTrangThai() != null ? dto.getTrangThai() : true);

        taiKhoanRepository.save(tk);
    }

    @Override
    @Transactional
    public void capNhatTaiKhoan(Integer id, TaiKhoanDto dto) {
        TaiKhoan tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản ID: " + id));

        // Validate unique email if changed
        if (dto.getEmail() != null && !dto.getEmail().trim().equalsIgnoreCase(tk.getEmail())) {
            if (taiKhoanRepository.existsByEmail(dto.getEmail().trim())) {
                throw new RuntimeException("Email đã tồn tại ở tài khoản khác: " + dto.getEmail());
            }
            tk.setEmail(dto.getEmail().trim());
        }

        tk.setHoTen(dto.getHoTen().trim());
        tk.setVaiTro(dto.getVaiTro());
        if (dto.getTrangThai() != null) {
            tk.setTrangThai(dto.getTrangThai());
        }

        // If new password provided
        if (dto.getMatKhau() != null && !dto.getMatKhau().trim().isEmpty()) {
            tk.setMatKhau(passwordEncoder.encode(dto.getMatKhau().trim()));
        }

        taiKhoanRepository.save(tk);
    }

    @Override
    @Transactional
    public void toggleTrangThai(Integer id) {
        TaiKhoan tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản ID: " + id));
        tk.setTrangThai(!Boolean.TRUE.equals(tk.getTrangThai()));
        taiKhoanRepository.save(tk);
    }

    @Override
    @Transactional
    public void resetMatKhau(Integer id, String matKhauMoi) {
        TaiKhoan tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản ID: " + id));
        String rawPass = (matKhauMoi != null && !matKhauMoi.trim().isEmpty()) ? matKhauMoi.trim() : "123456";
        tk.setMatKhau(passwordEncoder.encode(rawPass));
        taiKhoanRepository.save(tk);
    }

    @Override
    @Transactional
    public void xoaTaiKhoan(Integer id) {
        TaiKhoan tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản ID: " + id));

        if (sinhVienRepository.findByTaiKhoan(tk).isPresent()) {
            throw new RuntimeException("Tài khoản đang liên kết với Sinh viên. Vui lòng quản lý xóa thông tin Sinh viên trước!");
        }

        if (giangVienRepository.findByTaiKhoan(tk).isPresent()) {
            throw new RuntimeException("Tài khoản đang liên kết với Giảng viên. Vui lòng quản lý xóa thông tin Giảng viên trước!");
        }

        taiKhoanRepository.delete(tk);
    }

    private TaiKhoanDto toDto(TaiKhoan entity) {
        return new TaiKhoanDto(
                entity.getTaiKhoanId(),
                entity.getTenDangNhap(),
                entity.getHoTen(),
                entity.getEmail(),
                entity.getVaiTro(),
                entity.getTrangThai()
        );
    }
}
