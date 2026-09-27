package com.hyx.quanlydoan.config;

import com.hyx.quanlydoan.entity.*;
import com.hyx.quanlydoan.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TaiKhoanRepository taiKhoanRepository;
    private final KhoaBoMonRepository khoaBoMonRepository;
    private final GiangVienRepository giangVienRepository;
    private final SinhVienRepository sinhVienRepository;
    private final DeTaiRepository deTaiRepository;
    private final HoSoRepository hoSoRepository;
    private final PhanBienRepository phanBienRepository;
    private final HoiDongRepository hoiDongRepository;
    private final ThanhVienHoiDongRepository thanhVienHoiDongRepository;
    private final LichBaoVeRepository lichBaoVeRepository;
    private final KetQuaBaoVeRepository ketQuaBaoVeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(TaiKhoanRepository taiKhoanRepository,
                           KhoaBoMonRepository khoaBoMonRepository,
                           GiangVienRepository giangVienRepository,
                           SinhVienRepository sinhVienRepository,
                           DeTaiRepository deTaiRepository,
                           HoSoRepository hoSoRepository,
                           PhanBienRepository phanBienRepository,
                           HoiDongRepository hoiDongRepository,
                           ThanhVienHoiDongRepository thanhVienHoiDongRepository,
                           LichBaoVeRepository lichBaoVeRepository,
                           KetQuaBaoVeRepository ketQuaBaoVeRepository,
                           PasswordEncoder passwordEncoder) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.khoaBoMonRepository = khoaBoMonRepository;
        this.giangVienRepository = giangVienRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.deTaiRepository = deTaiRepository;
        this.hoSoRepository = hoSoRepository;
        this.phanBienRepository = phanBienRepository;
        this.hoiDongRepository = hoiDongRepository;
        this.thanhVienHoiDongRepository = thanhVienHoiDongRepository;
        this.lichBaoVeRepository = lichBaoVeRepository;
        this.ketQuaBaoVeRepository = ketQuaBaoVeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // =========================================================================
        // 0. XÓA TOÀN BỘ DỮ LIỆU CŨ THEO ĐÚNG THỨ TỰ RÀNG BUỘC KHÓA NGOẠI (FK)
        // =========================================================================
        ketQuaBaoVeRepository.deleteAllInBatch();
        lichBaoVeRepository.deleteAllInBatch();
        thanhVienHoiDongRepository.deleteAllInBatch();
        hoiDongRepository.deleteAllInBatch();
        phanBienRepository.deleteAllInBatch();
        hoSoRepository.deleteAllInBatch();
        deTaiRepository.deleteAllInBatch();
        sinhVienRepository.deleteAllInBatch();
        giangVienRepository.deleteAllInBatch();
        taiKhoanRepository.deleteAllInBatch();
        khoaBoMonRepository.deleteAllInBatch();

        // =========================================================================
        // 1. KHỞI TẠO KHOA / BỘ MÔN
        // =========================================================================
        KhoaBoMon khoaCntt = khoaBoMonRepository.save(new KhoaBoMon(
                "CNTT",
                "Khoa Công nghệ thông tin",
                "Đào tạo kỹ sư Phần mềm, Mạng máy tính và Trí tuệ nhân tạo"
        ));

        KhoaBoMon khoaHttt = khoaBoMonRepository.save(new KhoaBoMon(
                "HTTT",
                "Khoa Hệ thống thông tin",
                "Đào tạo chuyên gia Hệ thống thông tin, An toàn dữ liệu và Phân tích nghiệp vụ"
        ));

        // =========================================================================
        // 2. KHỞI TẠO TÀI KHOẢN VÀ HỒ SƠ GIẢNG VIÊN (3 GIẢNG VIÊN ĐỦ VAI TRÒ)
        // =========================================================================
        // 2.1 Quản trị viên
        TaiKhoan tkAdmin = taiKhoanRepository.save(new TaiKhoan(
                "admin",
                passwordEncoder.encode("123456"),
                "Quản Trị Viên Hệ Thống",
                "admin@university.edu.vn",
                "ROLE_ADMIN",
                true
        ));

        // 2.2 Giảng viên 1: TS. Nguyễn Văn A (GVHD, GVPB, Chủ tịch Hội đồng)
        TaiKhoan tkGv1 = taiKhoanRepository.save(new TaiKhoan(
                "gv_nguyenvana",
                passwordEncoder.encode("123456"),
                "TS. Nguyễn Văn A",
                "nguyenvana@university.edu.vn",
                "ROLE_GIANG_VIEN",
                true
        ));
        GiangVien gv1 = giangVienRepository.save(new GiangVien(
                "GV001",
                "Nguyễn Văn A",
                "nguyenvana@university.edu.vn",
                "0912345678",
                "Tiến sĩ",
                khoaCntt,
                tkGv1
        ));

        // 2.3 Giảng viên 2: ThS. Trần Thị B (GVHD, GVPB, Thư ký Hội đồng)
        TaiKhoan tkGv2 = taiKhoanRepository.save(new TaiKhoan(
                "gv_tranthib",
                passwordEncoder.encode("123456"),
                "ThS. Trần Thị B",
                "tranthib@university.edu.vn",
                "ROLE_GIANG_VIEN",
                true
        ));
        GiangVien gv2 = giangVienRepository.save(new GiangVien(
                "GV002",
                "Trần Thị B",
                "tranthib@university.edu.vn",
                "0987654321",
                "Thạc sĩ",
                khoaHttt,
                tkGv2
        ));

        // 2.4 Giảng viên 3: PGS.TS. Lê Thị C (GVHD, Ủy viên Hội đồng)
        TaiKhoan tkGv3 = taiKhoanRepository.save(new TaiKhoan(
                "gv_lethic",
                passwordEncoder.encode("123456"),
                "PGS.TS. Lê Thị C",
                "lethic@university.edu.vn",
                "ROLE_GIANG_VIEN",
                true
        ));
        GiangVien gv3 = giangVienRepository.save(new GiangVien(
                "GV003",
                "Lê Thị C",
                "lethic@university.edu.vn",
                "0933445566",
                "Phó Giáo sư",
                khoaCntt,
                tkGv3
        ));

        // =========================================================================
        // 3. KHỞI TẠO TÀI KHOẢN VÀ HỒ SƠ SINH VIÊN (4 SINH VIÊN)
        // =========================================================================
        // 3.1 Sinh viên 1: Đào Huy Hoàng (Đồ án CNTT, mới nộp báo cáo chờ GVHD duyệt)
        TaiKhoan tkSv1 = taiKhoanRepository.save(new TaiKhoan(
                "sv_hoang",
                passwordEncoder.encode("123456"),
                "Đào Huy Hoàng",
                "hoang.dh21@student.edu.vn",
                "ROLE_SINH_VIEN",
                true
        ));
        SinhVien sv1 = sinhVienRepository.save(new SinhVien(
                "20210001",
                "Đào Huy Hoàng",
                "hoang.dh21@student.edu.vn",
                "0911223344",
                "DCCNTT14.1",
                khoaCntt,
                tkSv1
        ));

        // 3.2 Sinh viên 2: Trần Phương Linh (Khóa luận HTTT, đã qua phản biện và bảo vệ xong)
        TaiKhoan tkSv2 = taiKhoanRepository.save(new TaiKhoan(
                "sv_linh",
                passwordEncoder.encode("123456"),
                "Trần Phương Linh",
                "linh.tp21@student.edu.vn",
                "ROLE_SINH_VIEN",
                true
        ));
        SinhVien sv2 = sinhVienRepository.save(new SinhVien(
                "20210002",
                "Trần Phương Linh",
                "linh.tp21@student.edu.vn",
                "0922334455",
                "DCHTTT14.2",
                khoaHttt,
                tkSv2
        ));

        // 3.3 Sinh viên 3: Nguyễn Hải Nam (Đồ án AI, bị yêu cầu chỉnh sửa)
        TaiKhoan tkSv3 = taiKhoanRepository.save(new TaiKhoan(
                "sv_nam",
                passwordEncoder.encode("123456"),
                "Nguyễn Hải Nam",
                "nam.nh21@student.edu.vn",
                "ROLE_SINH_VIEN",
                true
        ));
        SinhVien sv3 = sinhVienRepository.save(new SinhVien(
                "20210003",
                "Nguyễn Hải Nam",
                "nam.nh21@student.edu.vn",
                "0933445566",
                "DCCNTT14.2",
                khoaCntt,
                tkSv3
        ));

        // 3.4 Sinh viên 4: Vũ Minh Quang (Đồ án KH Dữ liệu, mới nộp báo cáo chờ duyệt)
        TaiKhoan tkSv4 = taiKhoanRepository.save(new TaiKhoan(
                "sv_quang",
                passwordEncoder.encode("123456"),
                "Vũ Minh Quang",
                "quang.vm21@student.edu.vn",
                "ROLE_SINH_VIEN",
                true
        ));
        SinhVien sv4 = sinhVienRepository.save(new SinhVien(
                "20210004",
                "Vũ Minh Quang",
                "quang.vm21@student.edu.vn",
                "0944556677",
                "DCCNTT14.3",
                khoaCntt,
                tkSv4
        ));

        // =========================================================================
        // 4. KHỞI TẠO ĐỀ TÀI ĐỒ ÁN / KHÓA LUẬN
        // =========================================================================
        // Đề tài 1: GVHD là TS. Nguyễn Văn A
        DeTai dt1 = deTaiRepository.save(new DeTai(
                "DT001",
                "Xây dựng hệ thống quản lý đồ án và khóa luận tốt nghiệp trực tuyến",
                "Hệ thống web hoàn chỉnh phân quyền 3 lớp hỗ trợ quản lý toàn bộ quy trình bảo vệ đồ án tốt nghiệp.",
                "Kỹ thuật phần mềm",
                gv1,
                "DANG_THUC_HIEN"
        ));

        // Đề tài 2: GVHD là ThS. Trần Thị B
        DeTai dt2 = deTaiRepository.save(new DeTai(
                "DT002",
                "Giải pháp bảo mật và kiểm soát truy cập dữ liệu y tế trên nền tảng Cloud",
                "Nghiên cứu mô hình mã hóa dữ liệu đầu cuối và phân quyền truy cập hồ sơ bệnh án điện tử.",
                "An toàn thông tin",
                gv2,
                "HOAN_THANH"
        ));

        // Đề tài 3: GVHD là TS. Nguyễn Văn A
        DeTai dt3 = deTaiRepository.save(new DeTai(
                "DT003",
                "Nghiên cứu ứng dụng mạng nơ-ron tích chập (CNN) phát hiện bệnh qua ảnh X-quang",
                "Xây dựng mô hình học sâu hỗ trợ bác sĩ chẩn đoán sớm tổn thương phổi dựa trên ảnh X-quang lồng ngực.",
                "Trí tuệ nhân tạo",
                gv1,
                "DANG_THUC_HIEN"
        ));

        // Đề tài 4: GVHD là PGS.TS. Lê Thị C
        DeTai dt4 = deTaiRepository.save(new DeTai(
                "DT004",
                "Xây dựng hệ thống khuyến nghị khóa học trực tuyến dựa trên phân tích hành vi người học",
                "Ứng dụng lọc cộng tác và biểu diễn đồ thị tri thức để gợi ý lộ trình học tập cá nhân hóa.",
                "Khoa học dữ liệu",
                gv3,
                "DANG_THUC_HIEN"
        ));

        // =========================================================================
        // 5. KHỞI TẠO HỒ SƠ ĐỒ ÁN / KHÓA LUẬN
        // =========================================================================
        // Hồ sơ 1: SV Đào Huy Hoàng nộp đồ án DT001 (GVHD: gv1) -> Trạng thái: CHO_DUYET
        HoSo hs1 = hoSoRepository.save(new HoSo(
                sv1,
                dt1,
                "DO_AN",
                "https://drive.google.com/file/d/demo-baocao-dt001.pdf",
                "CHO_DUYET",
                "Báo cáo tiến độ đồ án giai đoạn cuối và tài liệu đặc tả kiến trúc"
        ));

        // Hồ sơ 2: SV Trần Phương Linh nộp khóa luận DT002 (GVHD: gv2) -> Trạng thái: DA_PHAN_BIEN
        HoSo hs2 = new HoSo(
                sv2,
                dt2,
                "KHOA_LUAN",
                "https://drive.google.com/file/d/demo-baocao-dt002.pdf",
                "DA_PHAN_BIEN",
                "Báo cáo khóa luận tốt nghiệp chuyên ngành Hệ thống thông tin"
        );
        hs2.setNguoiDuyet(gv2);
        hs2 = hoSoRepository.save(hs2);

        // Hồ sơ 3: SV Nguyễn Hải Nam nộp đồ án DT003 (GVHD: gv1) -> Trạng thái: YEU_CAU_CHINH_SUA
        HoSo hs3 = new HoSo(
                sv3,
                dt3,
                "DO_AN",
                "https://drive.google.com/file/d/demo-baocao-dt003.pdf",
                "YEU_CAU_CHINH_SUA",
                "Cần bổ sung thực nghiệm đánh giá độ chính xác với tập dữ liệu chuẩn và cập nhật tài liệu thiết kế hệ thống."
        );
        hs3.setNguoiDuyet(gv1);
        hs3 = hoSoRepository.save(hs3);

        // Hồ sơ 4: SV Vũ Minh Quang nộp đồ án DT004 (GVHD: gv3) -> Trạng thái: CHO_DUYET
        HoSo hs4 = hoSoRepository.save(new HoSo(
                sv4,
                dt4,
                "DO_AN",
                "https://drive.google.com/file/d/demo-baocao-dt004.pdf",
                "CHO_DUYET",
                "Báo cáo đề cương và tiến độ nghiên cứu hệ thống khuyến nghị học tập"
        ));

        // =========================================================================
        // 6. PHÂN CÔNG PHẢN BIỆN (QUY TẮC BẮT BUỘC: GVPB KHÁC GVHD)
        // =========================================================================
        // 6.1 Hồ sơ 1 (do gv1 hướng dẫn) -> Phân công gv2 (ThS. Trần Thị B) phản biện (Chưa chấm)
        phanBienRepository.save(new PhanBien(
                hs1,
                gv2,
                null,
                null,
                null
        ));

        // 6.2 Hồ sơ 2 (do gv2 hướng dẫn) -> Phân công gv1 (TS. Nguyễn Văn A) phản biện (ĐÃ CHẤM: 8.5)
        PhanBien pb2 = new PhanBien(
                hs2,
                gv1,
                "Báo cáo trình bày mạch lạc, phương pháp nghiên cứu chặt chẽ, demo hoạt động tốt. Đồng ý cho bảo vệ.",
                new BigDecimal("8.5"),
                "https://drive.google.com/file/d/nhan-xet-pb-dt002.pdf"
        );
        pb2.setNgayPhanBien(LocalDateTime.now().minusDays(2));
        phanBienRepository.save(pb2);

        // =========================================================================
        // 7. KHỞI TẠO HỘI ĐỒNG BẢO VỆ & PHÂN VAI THÀNH VIÊN
        // =========================================================================
        HoiDong hd1 = hoiDongRepository.save(new HoiDong(
                "HD-2026-01",
                "Hội đồng Đánh giá Khóa luận & Đồ án CNTT - HTTT 01",
                "Phòng 402 - Giảng đường A1",
                "Hội đồng chuyên môn CNTT & HTTT kỳ bảo vệ tốt nghiệp đợt 1 năm học 2025 - 2026",
                "CHUA_BAO_VE"
        ));

        // Phân công vai trò hội đồng rõ ràng theo Use Case:
        // - TS. Nguyễn Văn A: Chủ tịch hội đồng
        // - ThS. Trần Thị B: Thư ký hội đồng
        // - PGS.TS. Lê Thị C: Ủy viên hội đồng
        thanhVienHoiDongRepository.save(new ThanhVienHoiDong(hd1, gv1, "CHU_TICH"));
        thanhVienHoiDongRepository.save(new ThanhVienHoiDong(hd1, gv2, "THU_KY"));
        thanhVienHoiDongRepository.save(new ThanhVienHoiDong(hd1, gv3, "UY_VIEN"));

        // =========================================================================
        // 8. KHỞI TẠO LỊCH BẢO VỆ CHO CÁC SINH VIÊN
        // =========================================================================
        // Ca 1: SV Đào Huy Hoàng (Đồ án DT001) - Chưa chấm điểm
        LichBaoVe lbv1 = lichBaoVeRepository.save(new LichBaoVe(
                hs1,
                hd1,
                LocalDateTime.now().plusDays(1).withHour(8).withMinute(30).withSecond(0).withNano(0),
                "Phòng 402 - Giảng đường A1",
                "DA_LEN_LICH",
                "Bảo vệ đồ án tốt nghiệp đợt 1"
        ));

        // Ca 2: SV Trần Phương Linh (Khóa luận DT002) - ĐÃ BẢO VỆ VÀ CÓ KẾT QUẢ
        LichBaoVe lbv2 = lichBaoVeRepository.save(new LichBaoVe(
                hs2,
                hd1,
                LocalDateTime.now().minusHours(2),
                "Phòng 402 - Giảng đường A1",
                "DA_HOAN_THANH",
                "Bảo vệ khóa luận tốt nghiệp đợt 1"
        ));

        // =========================================================================
        // 9. LƯU KẾT QUẢ BẢO VỆ (KẾT QUẢ CỦA CA BẢO VỆ 2)
        // =========================================================================
        KetQuaBaoVe kq2 = new KetQuaBaoVe(
                lbv2,
                new BigDecimal("9.0"),
                "Sinh viên nắm rất vững kiến thức chuyên môn, demo chạy ổn định trên nền tảng đám mây, tự tin trả lời tốt toàn bộ các câu hỏi phản biện của Hội đồng.",
                "DAT",
                "https://drive.google.com/file/d/bien-ban-hd-01-sv02.pdf"
        );
        ketQuaBaoVeRepository.save(kq2);
    }
}
