# IT211_Session19_Bai03 — Phân tích & Thiết kế Tối ưu hóa Refresh Token

## Phần 1: Phân tích Logic

### 1. Phân tích các phương thức hiện có

#### RefreshTokenService (Interface)
| Phương thức | Mô tả | Hạn chế |
|---|---|---|
| `createRefreshToken(String username)` | Tạo RefreshToken mới với UUID, gán username, expiryDate, revoked=false | **Thiếu deviceId** — không định danh được thiết bị tạo token |
| `verifyExpiration(RefreshToken token)` | Kiểm tra token hết hạn hoặc đã revoked | Không có |
| `refreshToken(RefreshTokenRequest req)` | Cấp lại Access Token dựa vào Refresh Token cũ | Không trả về deviceId trong response |

#### RefreshTokenRepository
| Phương thức | Mô tả | Hạn chế |
|---|---|---|
| `findByToken(String token)` | Tìm token theo chuỗi | Không có |
| `deleteByUsername(String username)` | Xóa tất cả token của user | Thiếu `@Transactional`, xóa vật lý thay vì revoke |
| `findByUsername(String username)` | Lấy token theo username | Không lọc revoked |

### 2. Đánh giá cơ chế thu hồi token hiện tại

**Kịch bản hiện tại:**
- User đăng nhập trên Điện thoại (Token A) và Máy tính bảng (Token B)
- User đăng xuất trên Điện thoại → chỉ Token A bị xóa
- Token B trên Máy tính bảng **vẫn còn hiệu lực**

**Rủi ro bảo mật:**
- Nếu điện thoại bị mất, kẻ gian có thể dùng token còn hiệu lực trên thiết bị khác nếu có được thông tin đăng nhập
- Không có cách nào để thu hồi toàn bộ phiên đăng nhập từ xa

### 3. Hạn chế & Giải pháp đề xuất

| STT | Hạn chế | Mức độ | Giải pháp |
|---|---|---|---|
| 1 | Không định danh thiết bị | Cao | Thêm trường `deviceId` (UUID) vào RefreshToken entity |
| 2 | Logout chỉ xóa 1 token, không biết token nào của thiết bị nào | Cao | `/logout` nhận deviceId, `/logoutAllDevices` revoke toàn bộ |
| 3 | Không có cơ chế dọn dẹp token hết hạn | Trung bình | Scheduled task xóa token expired định kỳ |
| 4 | `deleteByUsername` xóa vật lý thay vì revoke | Thấp | Dùng `revokeAllByUsername` (set revoked = true) thay vì DELETE |
| 5 | Thiếu `@Transactional` trên thao tác xóa nhiều bản ghi | Trung bình | Thêm `@Transactional` trên các phương thức repository |
| 6 | Login không nhận/tạo deviceId | Cao | UserLogin nhận deviceId từ client, nếu null thì tự sinh UUID |

### 4. Tầm quan trọng của deviceId trong quản lý Refresh Token

**Định danh duy nhất thiết bị/phiên:**
Mỗi Refresh Token được gắn với một `deviceId` dạng UUID, cho phép server biết chính xác token nào được tạo từ thiết bị nào mà không cần dựa vào thông tin client không đáng tin cậy (IP, User-Agent).

**Hỗ trợ đa thiết bị:**
- User có thể đăng nhập trên N thiết bị cùng lúc
- Mỗi thiết bị có Refresh Token riêng, độc lập
- Đăng xuất thiết bị A không ảnh hưởng thiết bị B, C, ...

**Thu hồi chính xác:**
- `/logout` + `deviceId` → chỉ revoke token đúng thiết bị đó
- `/logoutAllDevices` → revoke **tất cả** token của user (dù là thiết bị nào)

**Bảo mật tăng cường:**
- Khi thiết bị bị mất/đánh cắp, user có thể logoutAllDevices ngay lập tức
- Phát hiện bất thường: nếu cùng deviceId nhưng IP/User-Agent khác → cảnh báo

---

## Phần 2: Thiết kế chi tiết

### 2.1. RefreshToken Entity (Mở rộng)

```java
@Entity
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String token;        // UUID
    private String username;     // chủ sở hữu
    private String deviceId;     // MỚI: định danh thiết bị
    private Instant expiryDate;  // thời gian hết hạn
    private boolean revoked;     // trạng thái thu hồi
}
```

### 2.2. Luồng dữ liệu deviceId

```
Login:
  Client gửi (username, password, deviceId?)
  → Nếu deviceId null/server tạo UUID mới
  → Tạo RefreshToken với deviceId
  → Trả về JWTResponse (token, refreshToken, deviceId)

Logout (thiết bị cụ thể):
  Client gửi { deviceId: "uuid-cua-thiet-bi" }
  → Server revokeByUsernameAndDeviceId(username, deviceId)
  → Chỉ token của thiết bị đó bị revoked = true

LogoutAllDevices:
  Client gọi /logoutAllDevices (không cần body)
  → Server revokeAllByUsername(username)
  → Tất cả token của user đều bị revoked = true
```

### 2.3. Các endpoint API

| Method | Endpoint | Auth | Body | Mô tả |
|---|---|---|---|---|
| POST | `/api/v1/auth/login` | No | `{username, password, deviceId?}` | Đăng nhập, trả về token + refreshToken + deviceId |
| POST | `/api/v1/auth/logout` | Yes | `{deviceId}` | Đăng xuất thiết bị cụ thể |
| POST | `/api/v1/auth/logoutAllDevices` | Yes | - | Đăng xuất tất cả thiết bị |
| POST | `/api/v1/auth/refresh-token` | No | `{refreshToken}` | Làm mới access token |

### 2.4. Cơ chế tự động dọn dẹp (Auto-cleanup)

**Phương thức:** `cleanExpiredTokens()` trong `RefreshTokenCleanupService`

```java
@Service
public class RefreshTokenCleanupService {
    @Scheduled(fixedRate = 3600000) // mỗi giờ
    @Transactional
    public void cleanExpiredTokens() {
        refreshTokenRepository.deleteByExpiryDateBefore(Instant.now());
    }
}
```

**Các bước triển khai:**
1. Thêm `@EnableScheduling` vào class Application
2. Tạo `RefreshTokenCleanupService` với `@Scheduled` method
3. Sử dụng `deleteByExpiryDateBefore(Instant.now)` — đã define trong repository
4. Log số lượng token đã xóa để monitor

**Lợi ích:**
- Giảm dung lượng DB
- Loại bỏ token expired — giảm diện tích tấn công
- Chạy nền, không ảnh hưởng request người dùng

---

## File structure triển khai

```
src/main/java/com/example/it211_session19_bai03/
├── It211Session19Bai03Application.java
├── advice/
│   └── ApiAdviceController.java
├── controller/
│   └── AuthController.java
├── model/
│   ├── dto/request/
│   │   ├── LogoutRequest.java
│   │   ├── RefreshTokenRequest.java
│   │   ├── UserDTO.java
│   │   └── UserLogin.java
│   ├── dto/response/
│   │   ├── ApiDataResponse.java
│   │   └── JWTResponse.java
│   └── entity/
│       ├── RefreshToken.java
│       ├── Role.java
│       └── Users.java
├── repository/
│   ├── RefreshTokenRepository.java
│   └── UserRepository.java
├── security/
│   ├── config/
│   │   ├── JWTAuthenticationEntryPoint.java
│   │   └── SpringSecurityConfig.java
│   ├── jwt/
│   │   ├── JWTAuthFilter.java
│   │   └── JWTProvider.java
│   └── principal/
│       ├── CustomUserDetails.java
│       └── CustomUserDetailsService.java
└── service/
    ├── RefreshTokenService.java
    ├── UserService.java
    └── impl/
        ├── RefreshTokenServiceImpl.java
        └── UserServiceImpl.java
```
