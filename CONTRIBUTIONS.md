# Đóng góp cá nhân CN05

- Sinh viên: Nguyễn Thị Cẩm Tú
- MSSV: K23DTCN549
- Module: Quản lý giảng viên và hoạt động giảng dạy

Tài liệu này mô tả các thành phần thực sự tồn tại trong source Java Spring Boot. Việc liệt kê nhằm phục vụ thuyết minh phạm vi CN05, không thay thế lịch sử Git và không khẳng định quyền tác giả đối với phần chưa có căn cứ xác nhận.

| STT | Đường dẫn file | Class | Method chính | Chức năng | Trách nhiệm | Bảng liên quan | Liên hệ module khác |
|---:|---|---|---|---|---|---|---|
| 1 | `src/main/java/com/yoga/controller/admin/TeacherAdminController.java` | `TeacherAdminController` | `list`, `createForm`, `create`, `editForm`, `update`, `delete` | CRUD và tìm kiếm giảng viên | Binding/validation, gọi service, chọn view/redirect | `teachers`, `users`, `classes` | Security, quản trị lớp |
| 2 | `src/main/java/com/yoga/service/TeacherService.java` | `TeacherService` | toàn bộ hợp đồng | Trừu tượng hóa nghiệp vụ hồ sơ giảng viên | Tách Controller khỏi cách lưu JDBC | — | DAO, Spring DI |
| 3 | `src/main/java/com/yoga/service/impl/TeacherServiceImpl.java` | `TeacherServiceImpl` | `create`, `update`, `delete`, `validateUnique` | Đồng bộ hồ sơ và tài khoản | Kiểm tra trùng, lớp đang phụ trách, xóa mềm; transaction rollback khi có exception | `teachers`, `users`, `classes` | Security, quản lý lớp |
| 4 | `src/main/java/com/yoga/dao/TeacherDao.java` | `TeacherDao` | `search`, `existsEmail`, `hasCurrentClasses`, `softDelete` | Hợp đồng truy xuất giảng viên | Che giấu chi tiết JDBC | — | Service giảng viên |
| 5 | `src/main/java/com/yoga/dao/impl/JdbcTeacherDaoImpl.java` | `JdbcTeacherDaoImpl` | toàn bộ method DAO | SELECT/INSERT/UPDATE, đếm lớp và xóa mềm | PreparedStatement, RowMapper, lọc `deleted_at` | `teachers`, `classes` | Dashboard, lớp học |
| 6 | `src/main/java/com/yoga/dao/UserDao.java`, `src/main/java/com/yoga/dao/impl/JdbcUserDaoImpl.java` | `UserDao`, `JdbcUserDaoImpl` | `insert`, `updateTeacherAccountEmail`, `setTeacherAccountActive` | Đồng bộ tài khoản giảng viên | Bảo đảm email/active theo hồ sơ | `users`, `teachers` | Đăng nhập, phân quyền |
| 7 | `src/main/java/com/yoga/entity/Teacher.java` | `Teacher` | constructor, getter | Mô hình hồ sơ giảng viên | Kế thừa `Person`, đóng gói kinh nghiệm/chuyên môn/trạng thái | `teachers` | Lớp, tài khoản |
| 8 | `src/main/java/com/yoga/dto/TeacherForm.java`, `src/main/java/com/yoga/dto/TeacherCreateForm.java` | DTO biểu mẫu | getter/setter | Dữ liệu thêm/sửa giảng viên | Validation trước Service; biểu mẫu tạo có thêm tài khoản/mật khẩu | — | Controller, Thymeleaf |
| 9 | `src/main/java/com/yoga/controller/teacher/TeacherDashboardController.java` | `TeacherDashboardController` | `dashboard` | Trang tổng quan giảng viên | Lấy danh tính từ `Authentication` | nhiều bảng CN05 | Lớp, review |
| 10 | `src/main/java/com/yoga/service/impl/TeacherPortalServiceImpl.java` | `TeacherPortalServiceImpl` | `dashboard` | Tổng hợp lớp, buổi, review, công và lương | Chỉ lấy dữ liệu đúng hồ sơ tài khoản TEACHER | `users`, `teachers`, `classes`, `class_sessions`, `class_reviews`, `teacher_work_logs`, `teacher_payrolls` | Các service lớp/công/lương |
| 11 | `src/main/java/com/yoga/controller/teacher/TeacherAttendanceController.java` | `TeacherAttendanceController` | `roster`, `mark`, `complete` | Danh sách học viên và điểm danh | Validation, flash message, chuyển hướng | `registrations`, `class_sessions`, `attendances` | Đăng ký lớp |
| 12 | `src/main/java/com/yoga/service/impl/AttendanceServiceImpl.java` | `AttendanceServiceImpl` | `rosterForTeacher`, `markForTeacher`, `completeSession` | Điểm danh an toàn theo phân công | Kiểm tra tài khoản, buổi và đăng ký hợp lệ | `users`, `class_sessions`, `registrations`, `attendances` | Học viên, lớp |
| 13 | `src/main/java/com/yoga/dao/impl/JdbcAttendanceDaoImpl.java` | `JdbcAttendanceDaoImpl` | `roster`, `upsert` | Truy vấn roster và lưu điểm danh | JOIN đăng ký/học viên, cập nhật idempotent | `attendances`, `registrations`, `customers` | Chuyên cần |
| 14 | `src/main/java/com/yoga/controller/teacher/TeacherWorkLogController.java` | `TeacherWorkLogController` | `submit` | Gửi đề nghị chấm công | Đối chiếu sessionId và dữ liệu thời gian | `teacher_work_logs`, `class_sessions` | Dashboard giảng viên |
| 15 | `src/main/java/com/yoga/controller/admin/TeacherWorkLogAdminController.java` | `TeacherWorkLogAdminController` | `list`, `approve`, `reject` | Duyệt/từ chối công | Chỉ nhận POST, thông báo kết quả | `teacher_work_logs`, `users` | Phân quyền ADMIN |
| 16 | `src/main/java/com/yoga/service/impl/TeacherWorkLogServiceImpl.java` | `TeacherWorkLogServiceImpl` | `submit`, `approve`, `reject` | Chấm công và tính tiền công | Kiểm tra phân công, trạng thái, cửa sổ ±2 giờ; chụp đơn giá; transaction | `teacher_work_logs`, `class_sessions`, `users` | Điểm danh, lương |
| 17 | `src/main/java/com/yoga/dao/impl/JdbcTeacherWorkLogDaoImpl.java` | `JdbcTeacherWorkLogDaoImpl` | `lockApprovedLogs`, `summarizeLogs`, `attachToPayroll` | Lưu, khóa và tổng hợp công | `FOR UPDATE`, `SUM`, liên kết kỳ lương chống tính trùng | `teacher_work_logs` | Bảng lương |
| 18 | `src/main/java/com/yoga/controller/admin/TeacherPayrollAdminController.java` | `TeacherPayrollAdminController` | `list`, `generate`, `paid` | Tạo và thanh toán kỳ lương | Nhận khoảng ngày, xử lý lỗi nghiệp vụ | `teacher_payrolls`, `teacher_work_logs` | Giảng viên, tài chính |
| 19 | `src/main/java/com/yoga/service/impl/TeacherPayrollServiceImpl.java` | `TeacherPayrollServiceImpl` | `generate`, `markPaid` | Tính lương từ công đã duyệt | Khóa công, tổng hợp phút/tiền, gắn kỳ trong một transaction | `teacher_payrolls`, `teacher_work_logs` | Chấm công |
| 20 | `database/schema.sql`, `database/seed.sql` | SQL | DDL/DML | Cấu trúc và dữ liệu minh họa CN05 | Khóa ngoại, CHECK, unique, soft delete, dữ liệu demo | toàn bộ bảng CN05 | Toàn hệ thống |

## Danh mục file hỗ trợ CN05

Các file dưới đây tham gia trực tiếp vào luồng CN05 nhưng là hợp đồng, mô hình dữ liệu, giao diện hoặc thành phần dùng chung. Đường dẫn tính từ thư mục `Yoga-OOP`.

| Đường dẫn chính xác | Class/thành phần | Method hoặc nội dung liên quan | Bảng CSDL | Phân loại |
|---|---|---|---|---|
| `src/main/java/com/yoga/controller/teacher/TeacherFinanceController.java` | `TeacherFinanceController` | `workLogs`, `payrolls` | `teacher_work_logs`, `teacher_payrolls` | Cá nhân CN05 |
| `src/main/java/com/yoga/service/TeacherPortalService.java` | `TeacherPortalService` | `dashboard` | nhiều bảng tổng hợp CN05 | Cá nhân CN05 – hợp đồng |
| `src/main/java/com/yoga/service/TeacherWorkLogService.java` | `TeacherWorkLogService` | `forTeacher`, `pendingForAdmin`, `submit`, `approve`, `reject` | `teacher_work_logs` | Cá nhân CN05 – hợp đồng |
| `src/main/java/com/yoga/service/TeacherPayrollService.java` | `TeacherPayrollService` | `allForAdmin`, `forTeacher`, `generate`, `markPaid` | `teacher_payrolls`, `teacher_work_logs` | Cá nhân CN05 – hợp đồng |
| `src/main/java/com/yoga/service/AttendanceService.java` | `AttendanceService` | `rosterForTeacher`, `markForTeacher`, `completeSession` | `attendances`, `class_sessions` | Dùng chung CN05/lớp học |
| `src/main/java/com/yoga/dao/TeacherWorkLogDao.java` | `TeacherWorkLogDao` | CRUD, khóa và tổng hợp công | `teacher_work_logs` | Cá nhân CN05 – hợp đồng DAO |
| `src/main/java/com/yoga/dao/TeacherPayrollDao.java` | `TeacherPayrollDao` | tạo, tra cứu và thanh toán kỳ | `teacher_payrolls` | Cá nhân CN05 – hợp đồng DAO |
| `src/main/java/com/yoga/dao/ClassSessionDao.java` | `ClassSessionDao` | `findSessions`, `findById`, `complete`, `completedMinutes` | `class_sessions` | Dùng chung lớp/CN05 |
| `src/main/java/com/yoga/dao/AttendanceDao.java` | `AttendanceDao` | `roster`, `upsert`, `historyForCustomer` | `attendances`, `registrations`, `customers` | Dùng chung học viên/CN05 |
| `src/main/java/com/yoga/dao/WorkLogTotals.java` | `WorkLogTotals` | record `approvedMinutes`, `amount` | kết quả tổng hợp `teacher_work_logs` | Cá nhân CN05 – DTO DAO |
| `src/main/java/com/yoga/dao/impl/JdbcTeacherPayrollDaoImpl.java` | `JdbcTeacherPayrollDaoImpl` | implementation của `TeacherPayrollDao` | `teacher_payrolls` | Cá nhân CN05 |
| `src/main/java/com/yoga/dao/impl/JdbcClassSessionDaoImpl.java` | `JdbcClassSessionDaoImpl` | truy vấn/hoàn tất buổi, thống kê phút | `class_sessions` | Dùng chung lớp/CN05 |
| `src/main/java/com/yoga/entity/Person.java` | `Person` | constructor, getter thông tin chung | nền tảng cho `teachers`, `customers` | Dùng chung – lớp cha |
| `src/main/java/com/yoga/entity/User.java` | `User` | dữ liệu tài khoản, role, liên kết teacher | `users` | Dùng chung Security/CN05 |
| `src/main/java/com/yoga/entity/ClassSession.java` | `ClassSession` | dữ liệu buổi và snapshot giảng viên | `class_sessions` | Dùng chung lớp/CN05 |
| `src/main/java/com/yoga/entity/Attendance.java` | `Attendance` | dữ liệu điểm danh | `attendances` | Dùng chung học viên/CN05 |
| `src/main/java/com/yoga/entity/TeacherWorkLog.java` | `TeacherWorkLog` | dữ liệu giờ thực tế, đơn giá, tiền, trạng thái | `teacher_work_logs` | Cá nhân CN05 |
| `src/main/java/com/yoga/entity/TeacherPayroll.java` | `TeacherPayroll` | dữ liệu kỳ, phút duyệt, tổng lương | `teacher_payrolls` | Cá nhân CN05 |
| `src/main/java/com/yoga/dto/TeacherDashboard.java` | `TeacherDashboard` | record tổng hợp dashboard | dữ liệu từ nhiều bảng CN05 | Cá nhân CN05 |
| `src/main/java/com/yoga/dto/TeacherWorkLogForm.java` | `TeacherWorkLogForm` | getter/setter và validation thời gian | — | Cá nhân CN05 – form |
| `src/main/java/com/yoga/dto/AttendanceForm.java` | `AttendanceForm` | getter/setter và validation điểm danh | — | Dùng chung CN05/học viên |
| `src/main/java/com/yoga/dto/AttendanceRosterRow.java` | `AttendanceRosterRow` | record một dòng roster | JOIN đăng ký/học viên/điểm danh | Dùng chung CN05/học viên |
| `src/main/java/com/yoga/enums/TeacherStatus.java` | `TeacherStatus` | trạng thái công tác | `teachers.status` | Cá nhân CN05 |
| `src/main/java/com/yoga/enums/WorkLogStatus.java` | `WorkLogStatus` | trạng thái công | `teacher_work_logs.status` | Cá nhân CN05 |
| `src/main/java/com/yoga/enums/SessionStatus.java` | `SessionStatus` | trạng thái buổi | `class_sessions.status` | Dùng chung lớp/CN05 |
| `src/main/java/com/yoga/enums/AttendanceStatus.java` | `AttendanceStatus` | trạng thái chuyên cần | `attendances.status` | Dùng chung học viên/CN05 |
| `src/test/java/com/yoga/service/impl/TeacherWorkLogServiceImplTest.java` | `TeacherWorkLogServiceImplTest` | kiểm thử quyền sở hữu buổi và giới hạn chấm công | DAO được mock | Cá nhân CN05 – test |
| `src/main/resources/templates/admin/teachers/list.html` | Thymeleaf | tìm kiếm, danh sách và xóa mềm | dữ liệu `teachers/classes` | Cá nhân CN05 – giao diện |
| `src/main/resources/templates/admin/teachers/form.html` | Thymeleaf | form thêm/sửa và tài khoản ban đầu | dữ liệu `teachers/users` | Cá nhân CN05 – giao diện |
| `src/main/resources/templates/admin/work-logs.html` | Thymeleaf | duyệt/từ chối công | `teacher_work_logs` | Cá nhân CN05 – giao diện |
| `src/main/resources/templates/admin/payrolls.html` | Thymeleaf | tạo kỳ và ghi nhận thanh toán | `teacher_payrolls` | Cá nhân CN05 – giao diện |
| `src/main/resources/templates/teacher/dashboard.html` | Thymeleaf | lớp, buổi, đánh giá và giờ dạy | nhiều bảng CN05 | Cá nhân CN05 – giao diện |
| `src/main/resources/templates/teacher/attendance.html` | Thymeleaf | roster, điểm danh, hoàn tất buổi | `attendances`, `class_sessions` | Dùng chung CN05/học viên |
| `src/main/resources/templates/teacher/work-logs.html` | Thymeleaf | lịch sử công cá nhân | `teacher_work_logs` | Cá nhân CN05 – giao diện |
| `src/main/resources/templates/teacher/payrolls.html` | Thymeleaf | bảng lương cá nhân | `teacher_payrolls` | Cá nhân CN05 – giao diện |

## Phân loại nguồn đóng góp

- Kế thừa nghiệp vụ team: các khái niệm dùng chung như tài khoản, lớp, đăng ký, học viên và cấu hình bảo mật.
- Chuyển đổi sang Java: tổ chức theo Controller–Service–DAO, DTO validation, JdbcTemplate/RowMapper và Thymeleaf trong project `Yoga-OOP`.
- Cải tiến thể hiện trong source: xóa mềm hồ sơ và vô hiệu hóa tài khoản đồng bộ; kiểm tra trùng liên hệ; chặn xóa giảng viên còn lớp; snapshot phân công/đơn giá; duyệt công trước tính lương; khóa bản ghi công để tránh tính lương trùng.

Các nhận định trên mô tả kỹ thuật hiện có. Căn cứ tác giả cuối cùng vẫn phải đối chiếu lịch sử commit hoặc biên bản phân công của nhóm.
