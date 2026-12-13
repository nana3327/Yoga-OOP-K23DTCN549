# Báo cáo rà soát comment source code

Ngày rà soát: 13/12/2026 (Asia/Seoul)

## Thống kê

| Chỉ số | Kết quả |
|---|---:|
| File Java | 101 |
| Class/interface/record/enum cấp file | 101 |
| Constructor và method được rà soát | 544 |
| Class có Javadoc | 101 |
| Constructor và method có Javadoc | 544 |
| Bao phủ Javadoc cấp class | 100% |
| Bao phủ Javadoc cấp method | 100% |

Số liệu method tính cả constructor, method trong interface, method private/protected và method override của RowMapper; không tính lambda, câu lệnh gọi hàm hoặc accessor do Java tự sinh cho `record`.

## Phạm vi đã rà soát

- Tất cả Java trong `src/main/java` và `src/test/java`.
- `database/schema.sql` và `database/seed.sql`; project không có `demo_queries.sql`.
- Các template trọng tâm CN05: quản trị giảng viên, duyệt công, bảng lương, dashboard giảng viên, điểm danh, công và lương cá nhân.
- Encoding source và comment được lưu UTF-8; `pom.xml` đã khai báo `project.build.sourceEncoding=UTF-8`.

## File còn thiếu comment

Không còn khai báo class, constructor hoặc method Java nào thiếu Javadoc theo phạm vi kiểm kê. Lambda và câu lệnh hiển nhiên không được comment máy móc.

## File thuộc module cá nhân CN05

- `controller/admin/TeacherAdminController.java`
- `controller/admin/TeacherWorkLogAdminController.java`
- `controller/admin/TeacherPayrollAdminController.java`
- `controller/teacher/TeacherDashboardController.java`
- `controller/teacher/TeacherAttendanceController.java`
- `controller/teacher/TeacherWorkLogController.java`
- `controller/teacher/TeacherFinanceController.java`
- `service/TeacherService.java`, `TeacherPortalService.java`, `TeacherWorkLogService.java`, `TeacherPayrollService.java`
- Các implementation tương ứng trong `service/impl`.
- `dao/TeacherDao.java`, `TeacherWorkLogDao.java`, `TeacherPayrollDao.java`, `ClassSessionDao.java`, `AttendanceDao.java`, `UserDao.java` và implementation JDBC tương ứng.
- `entity/Teacher.java`, `TeacherWorkLog.java`, `TeacherPayroll.java`, `ClassSession.java`, `Attendance.java`, `User.java`.
- DTO bắt đầu bằng `Teacher`, `AttendanceForm`, `AttendanceRosterRow`, `TeacherDashboard`.
- Template trong `templates/admin/teachers`, `admin/work-logs.html`, `admin/payrolls.html` và `templates/teacher`.
- `database/schema.sql`, `database/seed.sql`.

## Kết quả kiểm tra build và test

- Maven được tìm thấy tại bộ cài IntelliJ IDEA: Apache Maven 3.9.8.
- `mvn clean test`: **BUILD SUCCESS** lúc 21:46:08 ngày 13/12/2026; biên dịch 99 source chính và 2 source test theo Java 17.
- Kết quả test: **4 test, 0 failure, 0 error, 0 skipped**.
- `mvn package`: **BUILD SUCCESS** lúc 21:46:37 ngày 13/12/2026; tạo `target/yoga-oop.jar`.
- Lượt xác nhận cuối `mvn clean package`: **BUILD SUCCESS** lúc 21:50:57 ngày 13/12/2026; chạy lại đủ 4 test và tái tạo JAR từ source sạch.
- JDK chạy Maven: Java 26.0.1; Maven Compiler dùng `release 17` đúng cấu hình project.
- Cảnh báo Jansi/Mockito trên JDK 26 là cảnh báo tương thích tương lai, không làm thất bại compile, test hoặc package.
- Kiểm tra Git diff xác nhận không thay đổi logic nghiệp vụ/schema. Dữ liệu duy nhất được chuẩn hóa ngoài comment/tài liệu là hash mật khẩu tài khoản demo trong `seed.sql`, đã xác minh với `BCryptPasswordEncoder(12)` cho mật khẩu công khai `Vita@123`.
