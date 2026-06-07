# Hệ thống Quản lý Kho - Bảo mật JWT & Thống kê Stream API

## Tổng quan
Đây là ứng dụng Spring Boot monolithic để quản lý kho hàng với xác thực JWT và thống kê đơn hàng sử dụng Java Stream API.

## Công nghệ sử dụng
- **Framework**: Spring Boot 4.0.6
- **Bảo mật**: Spring Security với JWT (Access Token + Refresh Token)
- **Cơ sở dữ liệu**: MySQL với Spring Data JPA
- **Phiên bản Java**: 17
- **Công cụ xây dựng**: Gradle

## Tính năng

### Module Bảo mật
- **Xác thực JWT**: Access Token (10 phút) và Refresh Token (3 ngày)
- **Quản lý Token**: Refresh token được lưu trong database với hỗ trợ thu hồi
- **Quản lý Session**: Đăng xuất thu hồi tất cả token đang hoạt động của người dùng
- **Endpoint được bảo vệ**: Tất cả endpoint đơn hàng yêu cầu access token hợp lệ

### Module Thống kê (Stream API)
- **API Tóm tắt Đơn hàng**: GET `/api/inventory/orders/my-summary`
- **Chỉ dùng Stream API**: Không sử dụng vòng lặp truyền thống hoặc mảng trong tầng Service
- **Tính năng**:
  - Lọc đơn hàng COMPLETED
  - Tính tổng tiền chi tiêu sử dụng `flatMap()`, `mapToDouble()`, `sum()`
  - Trích xuất tên sản phẩm không trùng lặp sử dụng `flatMap()`, `map()`, `distinct()`

## Cơ sở dữ liệu

### Các thực thể (Entities)
- **AppUser**: id, username, password, email
- **UserToken**: id, refresh_token, is_revoked, is_expired, user_id
- **Product**: id, name, price
- **PurchaseOrder**: id, order_date, status (PENDING, COMPLETED, CANCELED), user_id
- **OrderItem**: id, order_id, product_id, quantity, unit_price

## Các API Endpoint

### Xác thực (Authentication)
- `POST /api/inventory/auth/login` - Đăng nhập với username/password
- `POST /api/inventory/auth/refresh` - Làm mới access token
- `POST /api/inventory/auth/logout` - Đăng xuất (thu hồi tất cả token)

### Đơn hàng (Orders)
- `GET /api/inventory/orders/my-summary` - Lấy thống kê đơn hàng của người dùng (yêu cầu xác thực)

## Cấu hình

### Cơ sở dữ liệu
Cập nhật `src/main/resources/application.properties` với thông tin đăng nhập MySQL của bạn:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/inventory_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Mật khẩu JWT
Cập nhật JWT secret trong `application.properties` cho môi trường production.

## Chạy ứng dụng

1. **Khởi động cơ sở dữ liệu MySQL**
2. **Chạy ứng dụng**:
   ```bash
   ./gradlew bootRun
   ```
   hoặc trên Windows:
   ```bash
   gradlew.bat bootRun
   ```

## Kiểm thử

### Người dùng thử
Ứng dụng tự động khởi tạo người dùng thử khi khởi động:
- **Username**: `testuser`
- **Password**: `password123`

### Dữ liệu thử mẫu
- Sản phẩm: Laptop ($1500), Mouse ($25), Keyboard ($75)
- 2 đơn hàng COMPLETED
- 1 đơn hàng PENDING (không được tính trong thống kê)

### Ví dụ kiểm thử API

#### 1. Đăng nhập
```bash
curl -X POST http://localhost:8080/api/inventory/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

Phản hồi:
```json
{
  "accessToken": "...",
  "refreshToken": "..."
}
```

#### 2. Lấy Thống kê Đơn hàng
```bash
curl -X GET http://localhost:8080/api/inventory/orders/my-summary \
  -H "Authorization: Bearer <access_token>"
```

Phản hồi:
```json
{
  "totalSpent": 1625.00,
  "purchasedItems": ["Laptop", "Mouse", "Keyboard"]
}
```

#### 3. Làm mới Token
```bash
curl -X POST http://localhost:8080/api/inventory/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refresh_token>"}'
```

#### 4. Đăng xuất
```bash
curl -X POST http://localhost:8080/api/inventory/auth/logout \
  -H "Authorization: Bearer <access_token>"
```

## Cấu trúc dự án
```
src/main/java/btvn/ex3/
├── config/
│   ├── DataInitializer.java
│   └── SecurityConfig.java
├── controller/
│   ├── AuthController.java
│   └── OrderController.java
├── dto/
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   ├── OrderSummaryDTO.java
│   └── RefreshTokenRequest.java
├── entity/
│   ├── AppUser.java
│   ├── OrderItem.java
│   ├── Product.java
│   ├── PurchaseOrder.java
│   └── UserToken.java
├── repository/
│   ├── AppUserRepository.java
│   ├── OrderItemRepository.java
│   ├── ProductRepository.java
│   ├── PurchaseOrderRepository.java
│   └── UserTokenRepository.java
├── security/
│   ├── CustomUserDetailsService.java
│   └── JwtAuthFilter.java
├── service/
│   ├── AuthService.java
│   └── OrderService.java
├── util/
│   └── JwtUtil.java
└── Ex3Application.java
```

## Chi tiết triển khai chính

### Sử dụng Stream API (OrderService)
Phương thức `OrderService.getMyOrderSummary()` minh họa việc sử dụng Stream API thuần túy:
- `filter()` - Lọc đơn hàng COMPLETED
- `flatMap()` - Làm phẳng các mục đơn hàng
- `mapToDouble()` - Tính tổng từng mục
- `sum()` - Tổng hợp tổng tiền chi tiêu
- `distinct()` - Loại bỏ tên sản phẩm trùng lặp

### Quy trình Bảo mật JWT
1. Người dùng đăng nhập → Access Token + Refresh Token được tạo
2. Refresh Token được lưu vào database
3. Access Token được sử dụng cho các request đã xác thực
4. JwtAuthFilter xác thực token và kiểm tra database để xem có bị thu hồi không
5. Đăng xuất đánh dấu tất cả token của người dùng là đã thu hồi

## Ghi chú
- Tất cả mật khẩu được mã hóa bằng BCrypt
- JWT token được ký bằng HMAC-SHA
- Schema cơ sở dữ liệu tự động tạo/cập nhật khi khởi động
- Không sử dụng vòng lặp truyền thống hoặc mảng trong tầng Service (chỉ dùng Stream API)
