package com.project.toeicmvp.util;

import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Tạo tài khoản admin và user mặc định khi ứng dụng khởi động
 * Cách sử dụng: mvn spring-boot:run
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n========================================");
        System.out.println("🔍 Kiểm tra và tạo tài khoản mặc định...");
        System.out.println("========================================\n");

        createAdminAccount();
        createNormalUserAccount();
        
        displayAllAccounts();
    }

    /**
     * Tạo tài khoản admin
     */
    private void createAdminAccount() {
        var opt = userRepository.findByEmail("admin@toeic.com");
        if (opt.isPresent()) {
            // Ensure stored admin has expected role and password (useful during dev)
            User admin = opt.get();
            boolean changed = false;
            String expectedHash = passwordEncoder.encode("Admin@123");
            if (!admin.getRole().equals(User.UserRole.ADMIN)) {
                admin.setRole(User.UserRole.ADMIN);
                changed = true;
            }
            // Overwrite password hash to known value for reliable login during development
            admin.setPasswordHash(expectedHash);
            changed = true;
            if (changed) {
                userRepository.save(admin);
                System.out.println("ℹ️  Admin account updated with default password and role (admin@toeic.com)");
            } else {
                System.out.println("ℹ️  Admin account already valid (admin@toeic.com)");
            }
            System.out.println();
        } else {
            User admin = new User();
            admin.setEmail("admin@toeic.com");
            admin.setFullName("Admin User");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setRole(User.UserRole.ADMIN);
            userRepository.save(admin);

            System.out.println("✅ TÀI KHOẢN ADMIN ĐÃ TẠO:");
            System.out.println("   📧 Email: admin@toeic.com");
            System.out.println("   🔑 Password: Admin@123");
            System.out.println("   👤 Role: ADMIN");
            System.out.println();
        }
    }

    /**
     * Tạo tài khoản user thường
     */
    private void createNormalUserAccount() {
        var opt = userRepository.findByEmail("user@toeic.com");
        if (opt.isPresent()) {
            User user = opt.get();
            boolean changed = false;
            if (!user.getRole().equals(User.UserRole.USER)) {
                user.setRole(User.UserRole.USER);
                changed = true;
            }
            user.setPasswordHash(passwordEncoder.encode("User@123"));
            changed = true;
            if (changed) {
                userRepository.save(user);
                System.out.println("ℹ️  User account updated with default password and role (user@toeic.com)");
            } else {
                System.out.println("ℹ️  User account already valid (user@toeic.com)");
            }
            System.out.println();
        } else {
            User user = new User();
            user.setEmail("user@toeic.com");
            user.setFullName("Normal User");
            user.setPasswordHash(passwordEncoder.encode("User@123"));
            user.setRole(User.UserRole.USER);
            userRepository.save(user);

            System.out.println("✅ TÀI KHOẢN USER ĐÃ TẠO:");
            System.out.println("   📧 Email: user@toeic.com");
            System.out.println("   🔑 Password: User@123");
            System.out.println("   👤 Role: USER");
            System.out.println();
        }
    }

    /**
     * Hiển thị tất cả tài khoản hiện có
     */
    private void displayAllAccounts() {
        long totalUsers = userRepository.count();
        
        System.out.println("========================================");
        System.out.println("📊 TỔNG SỐ TÀI KHOẢN: " + totalUsers);
        System.out.println("========================================");
        System.out.println("🔗 Login: http://localhost:8080/login");
        System.out.println("========================================\n");
    }
}
