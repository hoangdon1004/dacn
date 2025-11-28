package com.project.toeicmvp.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * Tự động chạy script SQL khi ứng dụng khởi động
 * Script: data-init.sql trong resources folder
 */
@Component
public class DataInitializationRunner implements CommandLineRunner {

    private final DataSource dataSource;

    public DataInitializationRunner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            // Chạy script SQL nếu file tồn tại
            try {
                ScriptUtils.executeSqlScript(
                    connection,
                    new ClassPathResource("data-init.sql")
                );
                System.out.println("\n========================================");
                System.out.println("✅ Script data-init.sql đã được thực thi!");
                System.out.println("========================================\n");
            } catch (Exception e) {
                // File không tồn tại hoặc có lỗi - không là vấn đề lớn
                System.out.println("⚠️  File data-init.sql không được tìm thấy hoặc đã chạy");
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi chạy script initialization: " + e.getMessage());
        }
    }
}
