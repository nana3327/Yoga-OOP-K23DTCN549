# Hệ thống quản lý trung tâm Yoga Vita

## Giới thiệu

`Yoga-OOP` là ứng dụng web quản lý trung tâm Yoga được xây dựng bằng Java Spring Boot theo mô hình hướng đối tượng và kiến trúc phân lớp. Hệ thống phục vụ ba nhóm người dùng: quản trị viên, giảng viên và học viên; dữ liệu được lưu trong MySQL và giao diện được render phía server bằng Thymeleaf.

Sinh viên thực hiện module cá nhân CN05: **Nguyễn Thị Cẩm Tú – K23DTCN549**.

## Công nghệ sử dụng

- Java 17, Maven 3.9 trở lên.
- Spring Boot 3.4.11: Spring MVC, Security, Validation, JDBC và Transaction.
- Thymeleaf, Thymeleaf Extras Spring Security.
- MySQL 8, MySQL Connector/J 9.3.0, `JdbcTemplate`, `PreparedStatement` và `RowMapper`.
- JUnit 5, Mockito và Spring Boot Test.
- HTML5, CSS3 và JavaScript/Thymeleaf expressions.

## Chức năng toàn hệ thống

### Chức năng công khai và xác thực

- Xem trang chủ, giới thiệu, danh sách/chi tiết lớp và đội ngũ giảng viên.
- Đăng ký tài khoản học viên; đăng nhập bằng username hoặc email.
- Mật khẩu BCrypt, CSRF cho form POST và chuyển trang theo vai trò sau đăng nhập.

### Quản trị viên (`ADMIN`)

- Dashboard thống kê học viên, giảng viên, lớp đang hoạt động và đăng ký chờ duyệt.
- Tìm kiếm, cập nhật, xóa mềm học viên và đồng bộ tài khoản.
- Tìm kiếm, thêm, xem/sửa, xóa mềm giảng viên; kiểm tra trùng email/số điện thoại và chặn xóa người còn phụ trách lớp.
- Tạo, cập nhật, xóa lớp; phân công giảng viên; kiểm tra trùng lịch và sinh các buổi học.
- Duyệt hoặc từ chối đăng ký lớp, kiểm soát sức chứa.
- Duyệt/từ chối chấm công; tạo kỳ lương từ công đã duyệt và ghi nhận thanh toán.

### Giảng viên (`TEACHER`)

- Xem dashboard gồm hồ sơ, lớp phụ trách, lịch/buổi dạy, đánh giá và tổng giờ dạy.
- Xem roster học viên, ghi điểm danh và hoàn tất buổi học thuộc phân công.
- Gửi đề nghị chấm công cho buổi đã hoàn thành; xem trạng thái công và bảng lương cá nhân.

### Học viên (`CUSTOMER`)

- Xem dashboard cá nhân, lớp đang học và lịch sử chuyên cần.
- Đăng ký hoặc hủy đăng ký lớp theo các quy tắc trạng thái.
- Đánh giá lớp đủ điều kiện tham gia.

## Kiến trúc

Luồng xử lý chính:

```text
Trình duyệt / Thymeleaf
        ↓
Controller (routing, binding, validation, view/redirect)
        ↓
Service + Service Implementation (nghiệp vụ, phân quyền, transaction)
        ↓
DAO Interface + Jdbc...DaoImpl (SQL, PreparedStatement, RowMapper)
        ↓
MySQL
```

Các interface Service/DAO tạo lớp trừu tượng; implementation được Spring Dependency Injection cung cấp tại runtime. Entity đóng gói dữ liệu nghiệp vụ, DTO tách dữ liệu biểu mẫu khỏi entity, còn enum giới hạn các trạng thái hợp lệ.

## Cấu trúc thư mục

```text
Yoga-OOP/
├── database/
│   ├── schema.sql                 # DDL, khóa ngoại và ràng buộc
│   └── seed.sql                   # Dữ liệu/tài khoản demo
├── docs/
│   └── COMMENT_AUDIT.md           # Báo cáo bao phủ comment và build
├── src/main/java/com/yoga/
│   ├── config/                    # Spring Security
│   ├── controller/                # admin, auth, customer, publicsite, teacher
│   ├── dao/                       # Hợp đồng DAO và implementation JDBC
│   ├── dto/                       # Form và dữ liệu tổng hợp cho view
│   ├── entity/                    # Đối tượng nghiệp vụ
│   ├── enums/                     # Trạng thái và vai trò
│   ├── exception/                 # Ngoại lệ nghiệp vụ/truy cập dữ liệu
│   ├── service/                   # Hợp đồng và implementation nghiệp vụ
│   └── util/                      # Quy tắc lịch và tính giá
├── src/main/resources/
│   ├── static/                    # CSS/tài nguyên tĩnh
│   ├── templates/                 # Thymeleaf views
│   └── application.properties     # Cấu hình dùng biến môi trường
├── src/test/java/                 # JUnit/Mockito tests
├── CONTRIBUTIONS.md               # Phạm vi đóng góp CN05
└── pom.xml
```

## Yêu cầu cài đặt

1. Cài JDK 17 và kiểm tra:

   ```powershell
   java -version
   javac -version
   ```

2. Cài Maven 3.9+ và thêm thư mục `bin` vào `PATH`:

   ```powershell
   mvn -version
   ```

3. Cài MySQL 8, khởi động MySQL Server và chuẩn bị một tài khoản có quyền tạo schema/bảng.

> Có thể dùng JDK mới hơn để chạy Maven, nhưng project luôn biên dịch theo Java 17 nhờ `<java.version>17</java.version>`.

## Khởi tạo database

Từ thư mục `Yoga-OOP`, chạy theo đúng thứ tự:

```powershell
cmd /c "mysql -u root -p < database\schema.sql"
cmd /c "mysql -u root -p yoga_oop < database\seed.sql"
```

Hoặc trong MySQL Workbench: mở và chạy `database/schema.sql`, sau đó chạy `database/seed.sql`. Schema dùng `utf8mb4`; không đổi thứ tự vì seed phụ thuộc các bảng và khóa ngoại đã tạo.

`seed.sql` dùng `ON DUPLICATE KEY UPDATE` để thuận tiện chạy lại trong môi trường demo. Không sử dụng dữ liệu/tài khoản demo cho production.

## Cấu hình kết nối database

Ứng dụng không lưu thông tin đăng nhập MySQL thật trong Git. Thiết lập biến môi trường trong PowerShell trước khi chạy:

```powershell
$env:YOGA_OOP_DB_URL = "jdbc:mysql://localhost:3306/yoga_oop?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh"
$env:YOGA_OOP_DB_USER = "root"
$env:YOGA_OOP_DB_PASSWORD = "mat-khau-mysql-cua-ban"
$env:PORT = "8080"
```

Các biến được đọc tại `src/main/resources/application.properties`. `spring.sql.init.mode=never`, do đó ứng dụng không tự chạy schema/seed. File `config.example.properties` chỉ là mẫu tham khảo; không commit `config.properties`, `.env` hoặc file chứa bí mật.

## Build, test và chạy

```powershell
# Biên dịch sạch và chạy test
mvn clean test

# Chạy test rồi đóng gói executable JAR
mvn package

# Chạy trực tiếp bằng Maven
mvn spring-boot:run

# Hoặc chạy JAR sau khi package
java -jar target/yoga-oop.jar
```

Sau khi khởi động, truy cập `http://localhost:8080` (hoặc cổng đã đặt trong `PORT`).

## Tài khoản demo đã xác minh

Sau khi import `seed.sql`, dùng mật khẩu chung **`Vita@123`**:

| Vai trò | Username | Email | Trang sau đăng nhập |
|---|---|---|---|
| Quản trị viên | `admin` | `admin@vita.test` | `/admin/dashboard` |
| Giảng viên | `teacher1` | `mai.anh@vita.test` | `/teacher/dashboard` |
| Học viên | `member01` | `member01@vita.test` | `/customer/dashboard` |

Username, email và liên kết vai trò/hồ sơ được đối chiếu trong `seed.sql`. Mật khẩu được xác minh bằng `BCryptPasswordEncoder(12)` đúng với cấu hình ứng dụng. Các tài khoản `teacher2`–`teacher5` và `member02`–`member20` cũng dùng cùng mật khẩu demo.

## Lỗi thường gặp

| Hiện tượng | Nguyên nhân thường gặp | Cách khắc phục |
|---|---|---|
| `mvn` không được nhận diện | Maven chưa cài/chưa có trong `PATH` | Cài Maven, mở terminal mới và kiểm tra `mvn -version`; IntelliJ cũng có Maven bundled trong thư mục plugin Maven. |
| `UnsupportedClassVersionError` hoặc lỗi release | Sai JDK | Đặt `JAVA_HOME` về JDK 17 và kiểm tra lại `java -version`, `mvn -version`. |
| `Communications link failure` | MySQL chưa chạy, sai host/cổng | Khởi động MySQL và kiểm tra `YOGA_OOP_DB_URL`. |
| `Access denied for user` | Sai username/password MySQL | Đặt lại `YOGA_OOP_DB_USER`, `YOGA_OOP_DB_PASSWORD` và kiểm tra quyền trên schema `yoga_oop`. |
| `Unknown database 'yoga_oop'` | Chưa import schema | Chạy `database/schema.sql` trước `database/seed.sql`. |
| Trang đăng nhập luôn báo sai | Chưa chạy seed hoặc tài khoản bị khóa | Import lại seed, kiểm tra cột `users.active` và dùng đúng mật khẩu demo. |
| Lỗi ký tự tiếng Việt | Client/database không dùng UTF-8 | Giữ tham số `characterEncoding=UTF-8`, schema `utf8mb4` và lưu source dưới UTF-8. |
| `Port 8080 was already in use` | Cổng bị ứng dụng khác chiếm | Đặt biến `PORT` sang cổng khác, ví dụ `$env:PORT="8081"`. |
| HTTP 403 khi gửi form | Thiếu CSRF hoặc sai vai trò | Gửi form qua Thymeleaf để có CSRF token và đăng nhập đúng vai trò. |
| Test Mockito cảnh báo dynamic agent trên JDK mới | Cảnh báo tương thích tương lai của Mockito/JDK | Không ảnh hưởng kết quả hiện tại; ưu tiên chạy project bằng JDK 17. |

## Tài liệu bổ sung

- [Phạm vi đóng góp CN05](CONTRIBUTIONS.md)
- [Báo cáo rà soát comment](docs/COMMENT_AUDIT.md)

Không đưa mật khẩu database thật, file môi trường, log, `target/` hoặc dữ liệu vật lý MySQL lên repository.
