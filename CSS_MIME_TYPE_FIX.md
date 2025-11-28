# 🔧 Hướng Dẫn Sửa Lỗi CSS - Strict MIME Type Checking

## Vấn Đề
```
Refused to apply style from 'http://localhost:8080/css/style.css' 
because its MIME type ('application/json') is not a supported stylesheet MIME type, 
and strict MIME checking is enabled.
```

## 🔍 Nguyên Nhân
Spring Boot đã từ chối tệp CSS vì:
1. **Content Negotiation không cấu hình đúng** - MIME type của CSS không được xác định chính xác
2. **Strict MIME checking** - Browser yêu cầu MIME type chính xác là `text/css`
3. **Static resource handler không hoạt động** - Tệp CSS được return với MIME type sai (application/json)

## ✅ Giải Pháp Đã Áp Dụng

### 1️⃣ **Cập nhật WebConfig.java**
- Đổi `useRegisteredExtensionsOnly(true)` → `useRegisteredExtensionsOnly(false)`
- Thêm mapping MIME type chính xác cho tất cả file types
- Thêm resource handler cho `/images/**`

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
            .useRegisteredExtensionsOnly(false)  // ✅ Allow unregistered extensions
            .mediaType("css", MediaType.valueOf("text/css"))  // ✅ CSS = text/css
            .mediaType("js", MediaType.valueOf("application/javascript"))
            // ... other media types
    }
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // ✅ Map tất cả static resources
        registry
            .addResourceHandler("/static/**")
            .addResourceLocations("classpath:/static/")
            .setCachePeriod(3600);
        // ... other handlers
    }
}
```

### 2️⃣ **Cập nhật SecurityConfig.java**
- Thêm `/images/**` vào danh sách permitAll
- Đảm bảo tất cả static resources không cần authentication

```java
.requestMatchers("/static/**", "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
```

### 3️⃣ **Cập nhật HTML Templates**
Thay đổi tất cả đường dẫn CSS từ:
```html
<!-- ❌ Cũ -->
<link th:href="@{/css/style.css}" rel="stylesheet">
<link rel="stylesheet" href="../../static/dashboard.css">
```

Thành:
```html
<!-- ✅ Mới -->
<link th:href="@{/static/css/style.css}" rel="stylesheet" type="text/css">
<link th:href="@{/static/dashboard.css}" rel="stylesheet" type="text/css">
```

**Các file được cập nhật:**
- `templates/auth/login.html`
- `templates/auth/register.html`
- `templates/user/dashboard.html`
- `templates/admin/dashboard.html`

## 📋 Danh Sách File Thay Đổi

| File | Thay Đổi |
|------|---------|
| `WebConfig.java` | Cấu hình MIME type chính xác, thêm resource handlers |
| `SecurityConfig.java` | Cho phép public access `/images/**` |
| `login.html` | Cập nhật path CSS |
| `register.html` | Cập nhật path CSS |
| `dashboard.html` | Cập nhật path CSS |
| `admin/dashboard.html` | Cập nhật path CSS |

## 🚀 Cách Kiểm Tra

### Trên Browser
1. **Mở Developer Tools** → F12
2. **Vào tab Network**
3. **Refresh trang** → F5
4. **Tìm request `/css/style.css` hoặc `/static/css/style.css`**
5. Kiểm tra:
   - Status code: ✅ **200** (not 404, 401, 500)
   - Response headers: ✅ `Content-Type: text/css`
   - **Không có lỗi MIME type trong Console**

### Ví Dụ Response Header Đúng
```
HTTP/1.1 200 OK
Content-Type: text/css;charset=UTF-8
Content-Length: 4532
Cache-Control: max-age=3600
```

## 🔄 Rebuild & Restart

### 1. Clean Build
```bash
mvn clean install
```

### 2. Hoặc sử dụng Maven Wrapper
```bash
./mvnw clean install
```

### 3. Hoặc sử dụng Spring Boot Maven Plugin
```bash
./mvnw spring-boot:run
```

## 💡 Tips Bổ Sung

### Nếu vẫn gặp lỗi:
1. **Clear browser cache**: `Ctrl+Shift+Delete`
2. **Xóa thư mục target**: `rm -rf target/` hoặc delete folder
3. **Rebuild project**: `mvn clean package`
4. **Kiểm tra console** cho lỗi compilation

### Cấu trúc thư mục static đúng
```
src/main/resources/static/
├── css/
│   └── style.css          ✅ Đúng
├── js/
│   └── dashboard.js
├── images/
│   └── logo.png
├── dashboard.css          ✅ Có thể đặt ở đây
└── favicon.ico
```

### Headers cần có trong link tag
```html
<!-- ✅ Đầy đủ và đúng -->
<link th:href="@{/static/css/style.css}" 
      rel="stylesheet" 
      type="text/css">

<!-- ❌ Thiếu type attribute -->
<link th:href="@{/static/css/style.css}" 
      rel="stylesheet">
```

## 📊 Hiệu Suất

Cấu hình này cũng cải thiện hiệu suất:
- **Cache static files**: 3600 giây (1 giờ)
- **Favicon cache**: 86400 giây (1 ngày)
- **Giảm request từ client**: Browser sử dụng bản cached

## ❓ FAQ

### Q: Tại sao cần `type="text/css"`?
A: Đó là best practice cho HTML5. Nó giúp browser nhận biết đúng loại file.

### Q: Liên hệ gì giữa WebConfig và SecurityConfig?
A: 
- **WebConfig**: Cấu hình cách Spring serve tệp (content-type, location)
- **SecurityConfig**: Cấu hình quyền access (ai có thể lấy tệp)

### Q: Nếu path Thymeleaf sai sao?
A: Thymeleaf `@{...}` sẽ resolve context-path. Nếu context-path là `/`, thì `@{/static/css/style.css}` → `/static/css/style.css`

## ✨ Tóm Tắt

✅ **Những gì đã sửa:**
- Cấu hình MIME type chính xác trong WebConfig
- Thêm resource handlers cho tất cả static files
- Cập nhật Security rules cho static files
- Cập nhật tất cả HTML templates với đường dẫn chính xác

**CSS sẽ load bình thường bây giờ!** 🎉

---
**Ngày cập nhật**: 28/11/2025  
**Phiên bản**: v2.0 - Fix MIME Type Checking
