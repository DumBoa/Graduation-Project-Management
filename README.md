# EduThesis — Graduation Thesis & Defense Committee Management System

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-RBAC%20%2B%20CSRF-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14%2B-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Server--Side%20UI-005F0F?style=flat-square&logo=thymeleaf&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit%205-Mockito-25A162?style=flat-square&logo=junit5&logoColor=white)

**EduThesis** is a monolithic academic web application built with **Java 21** and **Spring Boot 4** that digitizes the entire graduation thesis lifecycle—from topic proposal and student registration to advisor review, independent peer review, defense committee scheduling, and automated 3-component grading.

---

## Table of Contents

- [Key Highlights](#-key-highlights)
- [Tech Stack](#-tech-stack)
- [System Architecture & Project Structure](#-system-architecture--project-structure)
- [End-to-End Business Workflow](#-end-to-end-business-workflow)
- [Database Design (11 Entities)](#-database-design-11-entities)
- [Role-Based Access & Features](#-role-based-access--features)
- [Security & Domain Rules](#-security--domain-rules)
- [Getting Started](#-getting-started)
- [Running Tests](#-running-tests)

---

## ✨ Key Highlights

- **Complete 3-Role Academic Workflow:** Dedicated portals for **Admin (`/admin/**`)**, **Lecturer (`/giang-vien/**`)**, and **Student (`/sinh-vien/**`)** backed by 22 Spring MVC controllers and 28 Thymeleaf templates.
- **Interactive Weekly Defense Calendar:** Timetable grid view + list view supporting week navigation, council filtering, and AJAX-powered schedule updates.
- **Automated 3-Component Grading:** Calculates final thesis score via `(Advisor Score + Reviewer Score + Council Score) / 3`, automatically assigning classification (`Xuất sắc`, `Giỏi`, `Khá`, `Trung bình`, `Không đạt`) and pass/fail status (`DAT` / `KHONG_DAT`).
- **Production-Minded Security:** Spring Security RBAC, BCrypt password hashing, CSRF protection (including `fetch()` AJAX hooks), 30-day Remember-Me, and server-side ownership checks to prevent IDOR.
- **Tested Core Logic:** 16 JUnit 5 + Mockito unit tests and Spring Boot context test verifying grading math, state locks, and conflict-of-interest rules.

---
<img width="1482" height="732" alt="Screenshot 2026-12-08 104107" src="https://github.com/user-attachments/assets/cff215b3-e43b-4213-8267-9a834b071d1e" />

<img width="1465" height="732" alt="Screenshot 2026-12-08 104127" src="https://github.com/user-attachments/assets/221bb814-3d87-4479-ae49-23c1f453d2ce" />

## 🛠 Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Framework** | Java 21, Spring Boot 4.1.1, Spring Web MVC |
| **Security & Validation** | Spring Security, BCrypt, CSRF, Bean Validation (`jakarta.validation`) |
| **Data & Persistence** | Spring Data JPA, Hibernate, PostgreSQL |
| **Frontend & UI** | Thymeleaf, `thymeleaf-extras-springsecurity6`, HTML5, CSS3, Vanilla JS (Fetch API), Bootstrap 5.3, Bootstrap Icons |
| **Testing & Build** | JUnit 5, Mockito, Maven Wrapper (`mvnw` / `mvnw.cmd`) |

---

## 🏗 System Architecture & Project Structure

The application follows a **3-Layer Architecture** (`Controller → Service → Repository → PostgreSQL`) with DTO separation and centralized pagination/error views.

```text
src/
├── main/
│   ├── java/com/hyx/quanlydoan/
│   │   ├── config/          # SecurityConfig, SuccessHandler, GlobalModelAttributes
│   │   ├── controller/
│   │   │   ├── admin/       # 12 controllers (Dashboard, Users, Topics, Dossiers, Review, Council, Schedule, Grades, Stats)
│   │   │   ├── auth/        # Login & role-based home redirect
│   │   │   ├── giangvien/   # 5 controllers (Dashboard, Advisor Topics, Dossier Review, Peer Review, Council Grading)
│   │   │   └── sinhvien/    # 4 controllers (Progress Dashboard, Topic Registration, Dossier Submission, Results)
│   │   ├── dto/             # Request/response DTOs with Bean Validation
│   │   ├── entity/          # 11 JPA entities mapped to PostgreSQL tables
│   │   ├── enums/           # Domain status enums
│   │   ├── repository/      # 11 Spring Data JPA repositories
│   │   ├── service/         # Service interfaces & transactional implementations
│   │   └── util/            # PaginationUtil
│   └── resources/
│       ├── static/css/      # Enterprise dashboard styling
│       ├── templates/       # 28 Thymeleaf views (admin, giangvien, sinhvien, auth, layout, error)
│       └── application.properties
└── test/java/com/hyx/quanlydoan/
    ├── QuanlydoanApplicationTests.java
    └── service/impl/        # Unit tests for DeTai, HoSo, PhanBien, and KetQuaBaoVe services
```

---

## 🔄 End-to-End Business Workflow

```mermaid
flowchart TD
    A["Lecturer proposes topic (CHO_DUYET)"] --> B["Admin approves topic (DA_DUYET)"]
    B --> C["Student registers 1 topic (DA_DANG_KY) & submits report (CHO_DUYET)"]
    C --> D{"Advisor reviews dossier"}
    D -- "Needs revision" --> E["YEU_CAU_CHINH_SUA (Student resubmits)"]
    E --> D
    D -- "Approved + Advisor Score" --> F["DA_DUYET -> Admin assigns independent Reviewer (DANG_PHAN_BIEN)"]
    F --> G{"Reviewer grades (>= 5.0?)"}
    G -- "< 5.0" --> E
    G -- ">= 5.0" --> H["DA_PHAN_BIEN -> Admin assigns Council & Defense Schedule (CHO_BAO_VE)"]
    H --> I["Council Chair/Secretary enters Defense Score"]
    I --> J["Auto-calculate Final GPA = (Advisor + Reviewer + Council) / 3"]
    J --> K["HOAN_THANH (DAT) / KHONG_DAT"]
```

---

## 🗄 Database Design (11 Entities)

```mermaid
erDiagram
    KHOA_BO_MON ||--o{ GIANG_VIEN : "belongs to"
    KHOA_BO_MON ||--o{ SINH_VIEN : "belongs to"
    TAI_KHOAN ||--o| GIANG_VIEN : "links"
    TAI_KHOAN ||--o| SINH_VIEN : "links"
    GIANG_VIEN ||--o{ DE_TAI : "advises"
    SINH_VIEN ||--o{ HO_SO : "submits"
    DE_TAI ||--o{ HO_SO : "assigned to"
    HO_SO ||--o{ PHAN_BIEN : "reviewed in"
    GIANG_VIEN ||--o{ PHAN_BIEN : "reviews"
    HOI_DONG ||--o{ THANH_VIEN_HOI_DONG : "has"
    GIANG_VIEN ||--o{ THANH_VIEN_HOI_DONG : "serves as"
    HOI_DONG ||--o{ LICH_BAO_VE : "hosts"
    HO_SO ||--o| LICH_BAO_VE : "scheduled for"
    LICH_BAO_VE ||--o| KET_QUA_BAO_VE : "produces"
```

---

## 👥 Role-Based Access & Features

| Role | Base Route | Core Capabilities |
| :--- | :--- | :--- |
| **Admin (`ROLE_ADMIN`)** | `/admin/**` | Manage accounts, departments, lecturers, and students (CSV import & bulk status/delete actions); approve/reject topics; inspect dossiers; assign cross-reviewers; organize defense councils; schedule defense slots via weekly calendar; adjust grades; view executive dashboard & department statistics (print-ready). |
| **Lecturer (`ROLE_GIANG_VIEN`)** | `/giang-vien/**` | Propose/manage own topics; review dossiers and assign advisor scores exclusively for supervised students; grade assigned peer-review dossiers; view defense councils and submit council grades (restricted to Chair / Secretary). |
| **Student (`ROLE_SINH_VIEN`)** | `/sinh-vien/**` | Track live 4-stage thesis progress on dashboard; register/cancel topic; submit or revise dossier links while editable; view defense schedule; inspect 3-component scores, final GPA, classification, and committee feedback. |

---

## 🔒 Security & Domain Rules

- **Authentication & Route Protection:** Spring Security guards `/admin/**`, `/giang-vien/**`, and `/sinh-vien/**` with BCrypt password encoding, 30-day Remember-Me tokens, and custom `403` / `404` / fallback error pages.
- **CSRF Protection:** Enabled globally for Thymeleaf forms (`th:action`) and automatically attached to same-origin mutating `fetch()` requests via header metadata.
- **Anti-IDOR Ownership Validation:**
  - Students can only update their own dossiers (`HoSoServiceImpl.capNhatHoSo`).
  - Lecturers can only edit/delete topics they own (`DeTaiServiceImpl.updateDeTaiByGiangVien`, `deleteDeTaiByGiangVien`), approve/reject dossiers of their own advisees, and grade reviews assigned to them.
- **State Machine Locks & Integrity Guards:**
  - Maximum 1 active topic registration per student; registration cancellation and dossier edits are blocked once approved by the advisor or moved to review/defense.
  - Advisors cannot be assigned as peer reviewers for their own topics (`PhanBienServiceImpl`).
  - Only Council **Chair (`CHU_TICH`)** or **Secretary (`THU_KY`)** can record or modify defense scores (`GiangVienHoiDongController`).
  - Credential hygiene: database passwords are externalized via environment variables / gitignored `application-local.properties`.

---

## 🚀 Getting Started

### Prerequisites
- **JDK 21+**
- **PostgreSQL 14+**

### Local Setup
1. **Clone the repository**
   ```bash
   git clone https://github.com/DumBoa/Graduation-Project-Management.git
   cd Graduation-Project-Management
   ```

2. **Create a PostgreSQL database**
   ```sql
   CREATE DATABASE java_db;
   ```

3. **Configure credentials** (never commit secrets):
   Copy `.env.example` to `.env` (or create `src/main/resources/application-local.properties`):
   ```properties
   DB_URL=jdbc:postgresql://localhost:5432/java_db
   DB_USERNAME=postgres
   DB_PASSWORD=your_postgres_password
   ```

4. **Run the application**
   - Linux / macOS:
     ```bash
     ./mvnw spring-boot:run
     ```
   - Windows PowerShell:
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```

5. Open `http://localhost:8080/login` in your browser.

---

## 🧪 Running Tests

Run the full test suite (16 tests: Spring Boot context load + JUnit 5 & Mockito unit tests for `DeTaiServiceImpl`, `HoSoServiceImpl`, `PhanBienServiceImpl`, and `KetQuaBaoVeServiceImpl`):

```powershell
.\mvnw.cmd test
```

Expected result:
```text
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
