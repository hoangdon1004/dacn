package com.project.toeicmvp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;

@Configuration
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Cho phép Localhost 8080 và 3000 (nếu có frontend riêng)
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:8080", "http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Cấu hình CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // 2. Cấu hình CSRF: CHỈ TẮT CHO API, GIỮ LẠI CHO WEB (AN TOÀN HƠN)
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**") // Bỏ qua check CSRF với các đường dẫn /api/...
            )
            
            // 3. Phân quyền truy cập (Authorize)
            .authorizeHttpRequests(auth -> auth
                // Tài nguyên tĩnh (CSS, JS, Ảnh) -> Ai cũng truy cập được
                .requestMatchers("/static/**", "/css/**", "/js/**", "/images/**", "/favicon.ico", "/error").permitAll()
                
                // Trang Auth (Login, Register) -> Ai cũng truy cập được
                .requestMatchers("/login", "/register", "/api/auth/**").permitAll()
                
                // Admin -> Cần quyền ADMIN
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                
                // Các API khác -> Cần đăng nhập (Authenticated)
                .requestMatchers("/api/**").authenticated()
                
                // Các trang người dùng -> Cần đăng nhập
                .requestMatchers("/exam/**", "/progress", "/adaptive/**", "/questions", "/dashboard", "/").authenticated()
                
                // Còn lại -> Cho phép hết (hoặc chặn tùy nhu cầu)
                .anyRequest().permitAll()
            )
            
            // 4. Cấu hình Form Login
            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/", true) // Login xong về trang chủ
                .permitAll()
            )
            
            // 5. Cấu hình Logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            
            // 6. Xử lý lỗi (Khi chưa đăng nhập hoặc không có quyền)
            .exceptionHandling(exception -> exception
                // Xử lý lỗi 401 (Chưa đăng nhập)
                .authenticationEntryPoint((request, response, authException) -> {
                    String requestUri = request.getRequestURI();
                    // Nếu là gọi API -> Trả về JSON lỗi
                    if (requestUri.startsWith("/api/")) {
                        response.setStatus(401);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"status\": 401, \"error\":\"Unauthorized\", \"message\":\"Bạn cần đăng nhập để thực hiện thao tác này.\"}");
                    } else {
                        // Nếu là truy cập trang Web -> Chuyển hướng về Login
                        response.sendRedirect("/login");
                    }
                })
                // Xử lý lỗi 403 (Không có quyền truy cập)
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    String requestUri = request.getRequestURI();
                    if (requestUri.startsWith("/api/")) {
                        response.setStatus(403);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"status\": 403, \"error\":\"Forbidden\", \"message\":\"Bạn không có quyền thực hiện thao tác này.\"}");
                    } else {
                        response.sendRedirect("/dashboard?error=access-denied");
                    }
                })
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        authBuilder.authenticationProvider(authProvider);
        return authBuilder.build();
    }
}