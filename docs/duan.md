# HƯỚNG DẪN TRIỂN KHAI HỆ THỐNG

## 1. Mục tiêu

Bạn là Agent chịu trách nhiệm triển khai hệ thống web:

> **Hệ thống quản lý đồ án, khóa luận và hội đồng bảo vệ**

Hãy đọc **toàn bộ file này trước khi bắt đầu code**. Phần Use Case chi tiết bên dưới là **yêu cầu nghiệp vụ chính thức** của hệ thống và phải được sử dụng làm căn cứ để triển khai.

Mục tiêu là xây dựng một hệ thống web có thể chạy thực tế, có giao diện quản lý rõ ràng, có cơ sở dữ liệu, đăng nhập, phân quyền và xử lý đúng các nghiệp vụ đã mô tả.

**Không tự ý thêm hoặc thay đổi nghiệp vụ nếu không cần thiết.**

---

# 2. Công nghệ bắt buộc

Đề bài yêu cầu sử dụng các công nghệ sau:

* **Java**
* **Spring Boot**
* **Spring Security**
* **Spring Data JPA**
* **Thymeleaf**
* **PostgreSQL**

Không thay thế Thymeleaf bằng React/Vue/Angular.

Không thay thế Spring Data JPA bằng một ORM/framework khác.

Không thay thế PostgreSQL bằng database khác.

---

# 3. Kiến trúc hệ thống

Sử dụng kiến trúc **3 lớp (3-Layer Architecture)**:

```text
Presentation Layer
        ↓
Controller
        ↓
Service
        ↓
Repository
        ↓
Database
```

### Presentation Layer

Sử dụng Thymeleaf, HTML, CSS và JavaScript để xây dựng giao diện.

### Controller

Tiếp nhận request từ giao diện, kiểm tra dữ liệu đầu vào và gọi Service tương ứng.

Controller **không chứa nghiệp vụ phức tạp**.

### Service

Chứa toàn bộ nghiệp vụ của hệ thống.

Ví dụ:

* Duyệt hồ sơ.
* Phân công giảng viên.
* Phân công phản biện.
* Tạo hội đồng.
* Nhập kết quả.
* Kiểm tra trạng thái.
* Xử lý các quy tắc nghiệp vụ.

### Repository

Sử dụng Spring Data JPA để truy vấn và thao tác với database.

### Entity

Ánh xạ các đối tượng nghiệp vụ với các bảng trong PostgreSQL.

---

# 4. Định hướng nghiệp vụ của hệ thống

Đây là hệ thống **quản lý và lưu trữ toàn bộ quá trình thực hiện đồ án/khóa luận**, không phải hệ thống thay thế hoàn toàn hoạt động thực tế của nhà trường.

Các hoạt động thực tế vẫn có thể diễn ra bên ngoài hệ thống.

Ví dụ:

```text
GV hướng dẫn sinh viên ngoài thực tế
        ↓
GV cập nhật/đánh giá thông tin trên hệ thống
        ↓
Hệ thống lưu trữ
```

Tương tự:

```text
GV phản biện đọc đồ án
        ↓
Nhập nhận xét + điểm vào hệ thống
        ↓
Hệ thống lưu kết quả phản biện
```

Và:

```text
Sinh viên bảo vệ trước hội đồng
        ↓
Thành viên hội đồng nhập điểm
        ↓
Hệ thống lưu và tổng hợp kết quả
```

Hệ thống đóng vai trò **quản lý, lưu trữ, hỗ trợ quy trình và tổng hợp thông tin**.

---

# 5. Các vai trò chính

Hệ thống có 3 nhóm người dùng chính:

### Quản trị viên

Có quyền quản lý dữ liệu và cấu hình hệ thống.

Có thể thực hiện các chức năng như:

* Quản lý tài khoản.
* Quản lý sinh viên.
* Quản lý giảng viên.
* Quản lý khoa/bộ môn.
* Quản lý đề tài.
* Phân công phản biện.
* Quản lý hội đồng.
* Quản lý lịch bảo vệ.
* Quản lý kết quả.
* Xem báo cáo và thống kê.

### Giảng viên

Giảng viên có thể đảm nhận các vai trò nghiệp vụ khác nhau tùy theo phân công:

* Giảng viên hướng dẫn.
* Giảng viên phản biện.
* Thành viên hội đồng.
* Chủ tịch hội đồng.
* Thư ký hội đồng.

**Không tạo các loại tài khoản hoàn toàn riêng biệt cho từng vai trò nếu không cần thiết.**

Nên sử dụng tài khoản Giảng viên + cơ chế phân quyền/quan hệ phân công để xác định vai trò trong từng nghiệp vụ.

### Sinh viên

Sinh viên có thể:

* Xem thông tin cá nhân.
* Xem/đề xuất đề tài.
* Nộp hồ sơ.
* Cập nhật hồ sơ khi được phép.
* Xem trạng thái hồ sơ.
* Xem thông tin phản biện liên quan nếu nghiệp vụ cho phép.
* Xem lịch bảo vệ.
* Xem kết quả.

---

# 6. Đề tài

Đề tài là một đối tượng trung tâm của hệ thống.

Có thể có hai hướng hình thành đề tài:

### Trường hợp 1: Giảng viên tạo đề tài

```text
Giảng viên
    ↓
Tạo đề tài
    ↓
Đề tài được lưu
    ↓
Sinh viên xem và đăng ký
```

### Trường hợp 2: Sinh viên đề xuất đề tài

```text
Sinh viên
    ↓
Đề xuất đề tài
    ↓
GVHD xem xét
    ↓
Duyệt / Từ chối
    ↓
Đề tài được chấp nhận
```

Không bắt buộc mọi đề tài phải đi qua cùng một quy trình.

Nên sử dụng **trạng thái đề tài** để quản lý vòng đời thay vì tạo quá nhiều Use Case riêng.

Ví dụ:

```text
Chờ duyệt
    ↓
Đã duyệt
    ↓
Đã đăng ký
    ↓
Đang thực hiện
    ↓
Hoàn thành
```

Trạng thái thực tế có thể được điều chỉnh dựa trên nghiệp vụ trong các Use Case bên dưới.

---

# 7. Hồ sơ đồ án / khóa luận

Hồ sơ là phần gắn với quá trình sinh viên thực hiện một đề tài.

Cần phân biệt:

> **Đề tài** = nội dung/chủ đề sinh viên thực hiện.

> **Hồ sơ đồ án/khóa luận** = thông tin, tài liệu và quá trình thực hiện đề tài của sinh viên.

Luồng tổng quát:

```text
Đề tài
   ↓
Sinh viên
   ↓
Hồ sơ đồ án / khóa luận
   ↓
GVHD
   ↓
Phản biện
   ↓
Hội đồng
   ↓
Kết quả
```

---

# 8. Quy trình phản biện

Quy trình phản biện được định hướng như sau:

```text
Quản trị viên
    ↓
Phân công giảng viên phản biện
    ↓
Giảng viên phản biện
    ↓
Xem hồ sơ đồ án / khóa luận
    ↓
Đọc và đánh giá
    ↓
Nhập nhận xét
    ↓
Nhập điểm phản biện
    ↓
Lưu kết quả
```

Giảng viên phản biện **không phải là người hướng dẫn**.

Phản biện thực hiện việc đánh giá độc lập dựa trên hồ sơ/tài liệu được cung cấp.

---

# 9. Quy trình hội đồng bảo vệ

Luồng tổng quát:

```text
Quản trị viên
    ↓
Tạo hội đồng
    ↓
Thêm thành viên
    ↓
Phân công Chủ tịch
    ↓
Phân công Thư ký
    ↓
Tạo lịch bảo vệ
    ↓
Sinh viên tham gia bảo vệ
    ↓
Hội đồng nhập điểm / kết quả
    ↓
Lưu kết quả
```

Hệ thống không cần mô phỏng toàn bộ quá trình diễn ra trong phòng bảo vệ.

Chỉ cần quản lý:

* Hội đồng.
* Thành viên.
* Sinh viên được phân vào hội đồng.
* Thời gian/địa điểm.
* Điểm.
* Nhận xét nếu có.
* Kết quả cuối cùng.

---

# 10. Nhập và tổng hợp điểm

Không xây dựng hệ thống chấm điểm quá phức tạp nếu Use Case không yêu cầu.

Giảng viên có thể nhập điểm thông qua form.

Ví dụ:

```text
Điểm: [ 8.5 ]

Nhận xét:
[................................]

[Kết quả]
```

Các nguồn đánh giá có thể bao gồm:

* Đánh giá của GVHD.
* Đánh giá của GV phản biện.
* Đánh giá của hội đồng.

Hệ thống có trách nhiệm **lưu trữ và tổng hợp dữ liệu**.

Không tự ý đặt tỷ lệ phần trăm điểm nếu tài liệu nghiệp vụ không quy định.

---

# 11. Database

Sử dụng **PostgreSQL**.

Database phải được thiết kế dựa trên các Use Case và nghiệp vụ thực tế.

Các nhóm dữ liệu chính bao gồm:

* Tài khoản.
* Vai trò/quyền.
* Sinh viên.
* Giảng viên.
* Khoa/bộ môn.
* Đề tài.
* Hồ sơ đồ án/khóa luận.
* Tài liệu/file.
* Phân công hướng dẫn.
* Phản biện.
* Hội đồng.
* Thành viên hội đồng.
* Lịch bảo vệ.
* Điểm/kết quả.
* Báo cáo/thống kê nếu cần lưu trữ.

### Quy tắc khóa chính

Không sử dụng tên khóa chính chung chung là `id` cho tất cả các bảng nếu có thể đặt tên rõ nghĩa.

Ưu tiên cách đặt tên:

```text
tai_khoan_id
sinh_vien_id
giang_vien_id
de_tai_id
ho_so_id
hoi_dong_id
lich_bao_ve_id
```

Tên bảng và trường phải nhất quán trong toàn bộ project.

---

# 12. Spring Security

Spring Security dùng để:

* Đăng nhập.
* Đăng xuất.
* Xác thực tài khoản.
* Phân quyền.
* Bảo vệ các URL/chức năng.

Ví dụ:

```text
/admin/**
    → Quản trị viên

/giang-vien/**
    → Giảng viên

/sinh-vien/**
    → Sinh viên
```

Không chỉ ẩn nút trên giao diện.

Phải kiểm tra quyền **ở phía Backend**.

Người dùng không có quyền không được phép truy cập trực tiếp URL bằng cách nhập URL thủ công.

---

# 13. Giao diện

Giao diện cần theo hướng:

> **Clean / Minimal / Academic Management Dashboard**

Không cần màu mè hoặc hiệu ứng phức tạp.

Ưu tiên:

* Bố cục rõ ràng.
* Sidebar.
* Header.
* Dashboard.
* Bảng dữ liệu.
* Form nhập liệu.
* Modal khi phù hợp.
* Badge trạng thái.
* Pagination khi dữ liệu lớn.
* Search/filter.
* Responsive ở mức hợp lý.

Giao diện phải phù hợp với một **hệ thống quản lý nội bộ trường học**, không phải website thương mại.

---

# 14. Dashboard

Dashboard thay đổi theo vai trò.

### Quản trị viên

Có thể hiển thị:

* Tổng số sinh viên.
* Tổng số giảng viên.
* Tổng số đề tài.
* Số hồ sơ đang chờ duyệt.
* Số đề tài đang thực hiện.
* Lịch bảo vệ sắp tới.
* Thống kê kết quả.

### Giảng viên

Có thể hiển thị:

* Đề tài đang hướng dẫn.
* Hồ sơ cần xử lý.
* Hồ sơ được phân công phản biện.
* Lịch hội đồng.
* Các kết quả liên quan.

### Sinh viên

Có thể hiển thị:

* Đề tài hiện tại.
* GVHD.
* Trạng thái hồ sơ.
* File/tài liệu.
* Lịch bảo vệ.
* Kết quả.

Không cần cố gắng đưa tất cả dữ liệu lên Dashboard.

---

# 15. Quy tắc triển khai Use Case

Toàn bộ Use Case chi tiết ở phía dưới là **nguồn yêu cầu nghiệp vụ chính**.

Khi triển khai mỗi Use Case:

```text
Use Case
   ↓
Xác định dữ liệu cần thiết
   ↓
Entity
   ↓
Repository
   ↓
Service
   ↓
Controller
   ↓
Thymeleaf UI
   ↓
Kiểm tra quyền
   ↓
Test
```

Mỗi chức năng phải có đầy đủ luồng từ giao diện → Backend → Database.

Không tạo giao diện giả chỉ để hoàn thành màn hình.

Nếu có nút:

> Thêm / Sửa / Xóa / Duyệt / Lưu

thì nút đó phải thực sự thực hiện nghiệp vụ tương ứng.

---

# 16. Validation

Các form phải có validation cơ bản.

Ví dụ:

* Không để trống trường bắt buộc.
* Email đúng định dạng.
* Số điện thoại đúng định dạng.
* Điểm nằm trong phạm vi hợp lệ.
* Không cho phép dữ liệu trùng khi nghiệp vụ yêu cầu duy nhất.
* Không cho phép thao tác khi trạng thái hiện tại không phù hợp.

Validation phải được thực hiện ở Backend.

Frontend có thể hỗ trợ thêm để cải thiện trải nghiệm nhưng **không được chỉ dựa vào Frontend**.

---

# 17. Xử lý trạng thái

Các nghiệp vụ có trạng thái phải được quản lý rõ ràng.

Không cho phép người dùng thực hiện hành động không phù hợp với trạng thái hiện tại.

Ví dụ:

```text
Hồ sơ:
Chờ duyệt
    ↓
Đã duyệt
    ↓
Yêu cầu chỉnh sửa
    ↓
Nộp lại
    ↓
Đã duyệt
```

Không cho phép xóa hoặc thay đổi tùy ý nếu dữ liệu đã phát sinh các quan hệ quan trọng.

Ưu tiên kiểm soát nghiệp vụ trong Service.

---

# 18. File

Hệ thống có các tài liệu liên quan đến đồ án/khóa luận.

Khi triển khai chức năng file:

* Lưu thông tin file trong database.
* File vật lý có thể lưu trong thư mục của ứng dụng hoặc cơ chế lưu trữ phù hợp.
* Database lưu đường dẫn/thông tin cần thiết.
* Kiểm tra loại file.
* Kiểm tra kích thước file.
* Không cho phép người dùng không có quyền truy cập file.

Không lưu trực tiếp toàn bộ file lớn vào database nếu không cần thiết.

---

# 19. Báo cáo và thống kê

UC11 dùng để cung cấp các thông tin tổng hợp phục vụ quản lý.

Có thể bao gồm:

* Số lượng sinh viên.
* Số lượng giảng viên.
* Số lượng đề tài.
* Số lượng hồ sơ theo trạng thái.
* Số lượng sinh viên theo kết quả.
* Thống kê kết quả bảo vệ.
* Thống kê theo khoa/bộ môn.
* Thống kê theo thời gian.

Không cần xây dựng hệ thống BI phức tạp.

Chỉ cần các báo cáo phù hợp với nghiệp vụ của đề tài.

---

# 20. Quy tắc quan trọng khi code

### Không tự ý thay đổi Use Case

Nếu phát hiện một nghiệp vụ chưa rõ:

1. Kiểm tra các Use Case hiện có.
2. Kiểm tra các Entity liên quan.
3. Chọn cách triển khai phù hợp với nghiệp vụ hiện tại.
4. Không tự ý tạo thêm hàng loạt chức năng.

### Không over-engineering

Không xây dựng:

* Microservices.
* Docker/Kubernetes nếu không cần.
* REST API riêng cho Frontend nếu Thymeleaf đã xử lý trực tiếp.
* Kiến trúc quá phức tạp.
* Các design pattern không cần thiết.

Đây là một **ứng dụng Spring Boot monolithic** phục vụ bài tập lớn.

Ưu tiên:

> **Đơn giản → rõ ràng → đúng nghiệp vụ → dễ chạy → dễ trình bày.**

---

# 21. Thứ tự triển khai

Không code toàn bộ giao diện trước.

Triển khai theo từng tầng:

### Giai đoạn 1 — Khởi tạo project

* Spring Boot.
* Dependencies.
* Cấu hình PostgreSQL.
* Cấu hình JPA.
* Cấu hình Thymeleaf.
* Cấu hình Spring Security.
* Cấu trúc package.

### Giai đoạn 2 — Database và Entity

Xây dựng Entity và quan hệ giữa các Entity dựa trên Use Case.

### Giai đoạn 3 — Authentication

Hoàn thiện:

* Login.
* Logout.
* User.
* Role.
* Password mã hóa.
* Phân quyền.

### Giai đoạn 4 — Chức năng quản lý cơ bản

Triển khai các nhóm:

```text
Tài khoản
Sinh viên
Giảng viên
Khoa/Bộ môn
```

### Giai đoạn 5 — Nghiệp vụ chính

Triển khai:

```text
Đề tài
↓
Hồ sơ
↓
Phản biện
↓
Hội đồng
↓
Lịch bảo vệ
↓
Kết quả
```

### Giai đoạn 6 — Báo cáo và thống kê

Sau khi dữ liệu nghiệp vụ chính hoạt động ổn định mới xây dựng Dashboard và báo cáo.

### Giai đoạn 7 — Kiểm thử và hoàn thiện UI

Kiểm tra:

* Phân quyền.
* Validation.
* CRUD.
* Luồng nghiệp vụ.
* Database.
* Upload/download file.
* Các trường hợp lỗi.
* Giao diện.

---

# 22. Nguyên tắc làm việc của Agent

Trước khi triển khai một chức năng:

1. Đọc Use Case tương ứng.
2. Xác định Actor.
3. Xác định dữ liệu cần sử dụng.
4. Kiểm tra Entity/Database hiện tại.
5. Kiểm tra quyền truy cập.
6. Triển khai Backend.
7. Triển khai giao diện.
8. Test chức năng.
9. Kiểm tra các trường hợp lỗi.
10. Chỉ chuyển sang chức năng tiếp theo khi chức năng hiện tại hoạt động.

**Không được tạo code hàng loạt mà chưa kiểm tra project có chạy hay không.**

Sau mỗi nhóm chức năng, phải đảm bảo:

```text
Project build thành công
        ↓
Application chạy được
        ↓
Database kết nối được
        ↓
Chức năng hoạt động
        ↓
Không phá vỡ chức năng trước đó
```

---

# 23. Tiêu chí hoàn thành

Hệ thống được xem là hoàn thành khi:

* Có đăng nhập.
* Có phân quyền.
* Có giao diện riêng phù hợp với từng vai trò.
* Các Use Case chính được triển khai.
* CRUD hoạt động thực tế.
* Dữ liệu được lưu vào PostgreSQL.
* Các quan hệ dữ liệu hoạt động đúng.
* Quy trình đề tài hoạt động.
* Quy trình hồ sơ hoạt động.
* Quy trình phản biện hoạt động.
* Quy trình hội đồng hoạt động.
* Lịch bảo vệ hoạt động.
* Nhập và lưu kết quả hoạt động.
* Có báo cáo/thống kê cơ bản.
* Có validation.
* Không thể truy cập trái quyền.
* Project có thể build và chạy ổn định.

---

# 24. Yêu cầu quan trọng

**Không được tự ý thay đổi tên hoặc ý nghĩa của các Use Case đã được cung cấp bên dưới.**

Các Use Case bên dưới là yêu cầu nghiệp vụ đã được phân tích và thiết kế trước.

Nếu một Use Case có vẻ đơn giản hoặc có nhiều thao tác CRUD, **vẫn phải triển khai đầy đủ**.

Nếu một thao tác có thể thực hiện bên trong Use Case khác thì không cần tự ý tạo thêm Use Case mới.

Ví dụ:

```text
UC7.3 Cập nhật thông tin phản biện
    ├── Nhập nhận xét
    ├── Nhập điểm
    └── Lưu đánh giá
```

Không cần tự tạo thêm một Use Case "Nhập điểm phản biện" nếu nghiệp vụ đã nằm trong UC7.3.

Mục tiêu cuối cùng là xây dựng một hệ thống **đúng với Use Case, chạy được, có dữ liệu thật và có quy trình nghiệp vụ nhất quán**, thay vì chỉ tạo giao diện minh họa.

---

# 25. USE CASE CHI TIẾT

**Phần bên dưới là danh sách Use Case và đặc tả chi tiết đã được xây dựng.**

Agent phải đọc và tuân thủ các nội dung này trong quá trình triển khai.

[GIỮ NGUYÊN TOÀN BỘ PHẦN USE CASE ĐÃ ĐƯỢC CUNG CẤP BÊN DƯỚI]

* = Quản trị viên
** = Giảng viên
*** = GV hướng dẫn
**** = GV phản biện
***** = Thành viên hội đồng
****** = Chủ tịch hội đồng
******* = Thư ký hội đồng
+ = Sinh viên

HỆ THỐNG QUẢN LÝ ĐỒ ÁN / KHÓA LUẬN
│
├── UC1. Quản lý tài khoản và phân quyền (Quản trị viên)
│   ├── UC1.1 Thêm tài khoản *
│   ├── UC1.2 Cập nhật tài khoản *
│   ├── UC1.3 Xóa tài khoản *
│   ├── UC1.4 Khóa/Mở khóa tài khoản *
│   └── UC1.5 Phân quyền *
│
├── UC2. Quản lý sinh viên (Quản trị viên)
│   ├── UC2.1 Thêm sinh viên *
│   ├── UC2.2 Cập nhật sinh viên *
│   ├── UC2.3 Xóa sinh viên *
│   ├── UC2.4 Tra cứu sinh viên *
│   └── UC2.5 Xem chi tiết sinh viên *
│
├── UC3. Quản lý giảng viên (Quản trị viên)
│   ├── UC3.1 Thêm giảng viên *
│   ├── UC3.2 Cập nhật giảng viên *
│   ├── UC3.3 Xóa giảng viên *
│   ├── UC3.4 Tra cứu giảng viên *
│   └── UC3.5 Xem chi tiết giảng viên *
│
├── UC4. Quản lý khoa / bộ môn (Quản trị viên)
│   ├── UC4.1 Thêm khoa/bộ môn *
│   ├── UC4.2 Cập nhật khoa/bộ môn *
│   ├── UC4.3 Xóa khoa/bộ môn *
│   └── UC4.4 Tra cứu khoa/bộ môn *
│
├── UC5. Quản lý đề tài (Quản trị viên, Giảng viên)
│   ├── UC5.1 Thêm đề tài *
│   ├── UC5.2 Cập nhật đề tài *
│   ├── UC5.3 Xóa đề tài
│   ├── UC5.4 Tra cứu đề tài *
│   └── UC5.5 Xem chi tiết đề tài
│
├── UC6. Quản lý hồ sơ đồ án / khóa luận (Sinh viên, Quản trị viên, Giảng viên)
│   ├── UC6.1 Nộp hồ sơ đồ án/khóa luận +
│   ├── UC6.2 Cập nhật hồ sơ +
│   ├── UC6.3 Xem hồ sơ +
│   ├── UC6.4 Duyệt hồ sơ *
│   └── UC6.5 Yêu cầu chỉnh sửa **
│
├── UC7. Quản lý phản biện (Quản trị viên, Giảng viên)
│   ├── UC7.1 Phân công phản biện *
│   ├── UC7.2 Xem hồ sơ đồ án/khóa luận **
│   ├── UC7.3 Cập nhật thông tin phản biện **
│   └── UC7.4 Lưu trữ kết quả phản biện *
│
├── UC8. Quản lý hội đồng bảo vệ (Quản trị viên)
│   ├── UC8.1 Tạo hội đồng *
│   ├── UC8.2 Cập nhật hội đồng *
│   ├── UC8.3 Xóa hội đồng *
│   ├── UC8.4 Thêm thành viên *
│   ├── UC8.5 Phân công Chủ tịch *
│   └── UC8.6 Phân công Thư ký *
│
├── UC9. Quản lý lịch bảo vệ (Quản trị viên, Giảng viên, Sinh viên)
│   ├── UC9.1 Tạo lịch bảo vệ *
│   ├── UC9.2 Phân bổ sinh viên vào hội đồng
│   ├── UC9.3 Cập nhật lịch bảo vệ
│   └── UC9.4 Tra cứu lịch bảo vệ +/
│
└── UC10. Quản lý kết quả bảo vệ (Quản trị viên, Giảng viên, Sinh viên)
    ├── UC10.1 Cập nhật kết quả *
    ├── UC10.2 Lưu trữ file kết quả *
    ├── UC10.3 Tra cứu kết quả +
    └── UC10.4 Xem kết quả +/