# EduThesis — Hệ thống Quản lý Đồ án Tốt nghiệp & Hội đồng Bảo vệ

Ứng dụng web monolithic xây dựng bằng **Java 21 + Spring Boot 4**, hỗ trợ quản lý trọn vẹn quy trình đồ án/khóa luận tốt nghiệp từ khâu đề xuất đề tài, đăng ký, nộp & duyệt hồ sơ, phân công phản biện độc lập, lập hội đồng & xếp lịch bảo vệ trực quan cho đến tổng hợp điểm 3 thành phần.

---

## 1. Công nghệ sử dụng

- **Backend:** Java 21, Spring Boot 4.1.1, Spring Web MVC, Spring Security, Spring Data JPA (Hibernate), Bean Validation (`jakarta.validation`)
- **Frontend:** Thymeleaf, Bootstrap 5.3, Bootstrap Icons, HTML5/CSS3/Vanilla JavaScript
- **Database:** PostgreSQL
- **Testing:** JUnit 5, Mockito
- **Build tool:** Maven Wrapper (`mvnw` / `mvnw.cmd`)

---

## 2. Kiến trúc & Phân quyền

Dự án tổ chức theo kiến trúc **3 lớp (Controller → Service → Repository → PostgreSQL)** cùng **DTO** và **Spring Security RBAC**:

| Vai trò | Đường dẫn | Chức năng chính |
| :--- | :--- | :--- |
| **Quản trị viên (`ROLE_ADMIN`)** | `/admin/**` | Quản lý tài khoản, khoa/bộ môn, sinh viên, giảng viên (hỗ trợ import CSV & thao tác hàng loạt); phê duyệt đề tài; theo dõi hồ sơ; phân công phản biện chéo; thành lập hội đồng; xếp lịch bảo vệ theo lịch tuần; quản lý kết quả & báo cáo thống kê. |
| **Giảng viên (`ROLE_GIANG_VIEN`)** | `/giang-vien/**` | Đề xuất đề tài hướng dẫn; duyệt hồ sơ & chấm điểm hướng dẫn (chỉ SV của mình); chấm phản biện độc lập; xem hội đồng tham gia và nhập điểm bảo vệ (chỉ Chủ tịch / Thư ký). |
| **Sinh viên (`ROLE_SINH_VIEN`)** | `/sinh-vien/**` | Theo dõi tiến độ đồ án; đăng ký / hủy đăng ký đề tài (1 SV / 1 đề tài); nộp / cập nhật báo cáo đồ án; xem lịch bảo vệ; tra cứu bảng điểm 3 thành phần & xếp loại. |

---

## 3. Luồng nghiệp vụ chính & Ràng buộc dữ liệu

```text
GV đề xuất đề tài (CHO_DUYET)
        ↓
Admin phê duyệt (DA_DUYET)
        ↓
Sinh viên đăng ký đề tài (DA_DANG_KY) → Nộp link báo cáo (CHO_DUYET)
        ↓
GVHD thẩm định & chấm Điểm Hướng Dẫn (DA_DUYET / YEU_CAU_CHINH_SUA)
        ↓
Admin phân công GV Phản biện độc lập (DANG_PHAN_BIEN)
        ↓
GVPB chấm Điểm Phản Biện (DA_PHAN_BIEN nếu >= 5.0, ngược lại YEU_CAU_CHINH_SUA)
        ↓
Admin lập Hội đồng & Xếp lịch bảo vệ (CHO_BAO_VE)
        ↓
Chủ tịch / Thư ký Hội đồng chấm Điểm Hội Đồng
        ↓
Hệ thống tự tính Điểm ĐATN = (Điểm HD + Điểm PB + Điểm HĐ) / 3 → Xếp loại & Kết luận
```

**Các ràng buộc bảo mật & nghiệp vụ đã triển khai:**
- Kiểm soát quyền sở hữu ở Backend (chặn IDOR khi SV cập nhật hồ sơ hoặc GV sửa/xóa đề tài của người khác).
- Khóa chỉnh sửa hồ sơ/hủy đăng ký sau khi hồ sơ đã được GVHD duyệt hoặc chuyển sang vòng phản biện/hội đồng.
- Chặn GVHD tự làm giảng viên phản biện cho chính đề tài mình hướng dẫn.
- Chỉ **Chủ tịch** hoặc **Thư ký** hội đồng mới được nhập/sửa điểm bảo vệ.
- Bật bảo vệ **CSRF** cho form Thymeleaf và các request AJAX `fetch()`, hỗ trợ **Remember-Me (30 ngày)** và mã hóa mật khẩu **BCrypt**.

---

## 4. Hướng dẫn cài đặt & Chạy dự án

### Yêu cầu môi trường
- JDK 21+
- PostgreSQL 14+

### Các bước chạy local
1. Tạo database PostgreSQL tên `java_db` (hoặc tùy chỉnh qua biến môi trường).
2. Copy `.env.example` thành `.env` (hoặc tạo `src/main/resources/application-local.properties`) và điền thông tin kết nối DB:
   ```properties
   DB_URL=jdbc:postgresql://localhost:5432/java_db
   DB_USERNAME=postgres
   DB_PASSWORD=your_postgres_password
   ```
3. Chạy ứng dụng:
   ```bash
   ./mvnw spring-boot:run
   ```
   Trên Windows PowerShell:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Truy cập trình duyệt tại `http://localhost:8080/login`.

---

## 5. Kiểm thử

Chạy toàn bộ unit tests & context test:

```powershell
.\mvnw.cmd test
```
