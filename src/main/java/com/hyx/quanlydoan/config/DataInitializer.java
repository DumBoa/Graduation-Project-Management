package com.hyx.quanlydoan.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

//@Component
public class DataInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) {
        // Toàn bộ dữ liệu mẫu đã được tách sang file docs/dulieumau.txt
        // để quản lý trực tiếp bằng câu lệnh SQL bên phía Database.
    }
}
