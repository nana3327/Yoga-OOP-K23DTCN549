-- Dữ liệu minh họa có thể chạy lặp nhờ ON DUPLICATE KEY UPDATE; không dùng cho môi trường thật.
USE yoga_oop;

-- Sáu hồ sơ giảng viên phục vụ danh sách, tìm kiếm, phân công và tình huống xóa mềm.
INSERT INTO teachers (id, name, phone, email, birthday, exp_year, specialty, description, status) VALUES
(1, 'Nguyễn Mai Anh', '0901000001', 'mai.anh@vita.test', '1988-03-12', 12, 'Hatha Yoga', 'Chuyên hướng dẫn người mới bắt đầu và căn chỉnh tư thế.', 'ACTIVE'),
(2, 'Trần Minh Châu', '0901000002', 'minh.chau@vita.test', '1991-07-24', 9, 'Vinyasa Yoga', 'Tập trung vào nhịp thở và chuyển động liên tục.', 'ACTIVE'),
(3, 'Lê Thu Hà', '0901000003', 'thu.ha@vita.test', '1985-11-02', 15, 'Yoga trị liệu', 'Có kinh nghiệm hướng dẫn vận động nhẹ nhàng.', 'ACTIVE'),
(4, 'Phạm Quốc Bảo', '0901000004', 'quoc.bao@vita.test', '1993-01-18', 7, 'Power Yoga', 'Hướng dẫn sức bền và kỹ thuật an toàn.', 'ACTIVE'),
(5, 'Võ Ngọc Lan', '0901000005', 'ngoc.lan@vita.test', '1990-05-30', 10, 'Yin Yoga', 'Chuyên các lớp thư giãn và phục hồi.', 'ACTIVE'),
(6, 'Đặng Hải Yến', '0901000006', 'hai.yen@vita.test', '1995-09-10', 4, 'Yoga cơ bản', 'Giảng viên chưa được phân công lớp, dùng để demo xóa hồ sơ.', 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name), status = VALUES(status);

-- Hai mươi học viên mẫu để kiểm thử sức chứa lớp, đăng ký và điểm danh.
INSERT INTO customers (id, name, phone, email, birthday, gender, address) VALUES
(1, 'Nguyễn Hoàng An', '0912000001', 'member01@vita.test', '1997-02-11', 'female', 'Ba Đình, Hà Nội'),
(2, 'Trần Đức Minh', '0912000002', 'member02@vita.test', '1994-06-05', 'male', 'Đống Đa, Hà Nội'),
(3, 'Lê Ngọc Ánh', '0912000003', 'member03@vita.test', '1998-09-17', 'female', 'Cầu Giấy, Hà Nội'),
(4, 'Phạm Gia Huy', '0912000004', 'member04@vita.test', '1992-12-01', 'male', 'Hai Bà Trưng, Hà Nội'),
(5, 'Vũ Thùy Linh', '0912000005', 'member05@vita.test', '1996-04-22', 'female', 'Tây Hồ, Hà Nội'),
(6, 'Đỗ Quang Vinh', '0912000006', 'member06@vita.test', '1990-08-14', 'male', 'Thanh Xuân, Hà Nội'),
(7, 'Bùi Khánh Ly', '0912000007', 'member07@vita.test', '1999-03-07', 'female', 'Hoàng Mai, Hà Nội'),
(8, 'Hoàng Tuấn Kiệt', '0912000008', 'member08@vita.test', '1993-10-19', 'male', 'Long Biên, Hà Nội'),
(9, 'Đặng Minh Nguyệt', '0912000009', 'member09@vita.test', '1995-01-26', 'female', 'Nam Từ Liêm, Hà Nội'),
(10, 'Nguyễn Hải Đăng', '0912000010', 'member10@vita.test', '1989-07-09', 'male', 'Bắc Từ Liêm, Hà Nội'),
(11, 'Phan Mỹ Duyên', '0912000011', 'member11@vita.test', '1997-11-13', 'female', 'Hà Đông, Hà Nội'),
(12, 'Đinh Thành Nam', '0912000012', 'member12@vita.test', '1991-05-02', 'male', 'Gia Lâm, Hà Nội'),
(13, 'Mai Phương Thảo', '0912000013', 'member13@vita.test', '2000-02-28', 'female', 'Hoàn Kiếm, Hà Nội'),
(14, 'Đoàn Anh Tú', '0912000014', 'member14@vita.test', '1994-09-05', 'male', 'Đông Anh, Hà Nội'),
(15, 'Dương Bảo Trân', '0912000015', 'member15@vita.test', '1998-12-16', 'female', 'Thanh Trì, Hà Nội'),
(16, 'Trịnh Minh Khang', '0912000016', 'member16@vita.test', '1992-03-21', 'male', 'Mê Linh, Hà Nội'),
(17, 'Cao Thu Trang', '0912000017', 'member17@vita.test', '1996-06-10', 'female', 'Sóc Sơn, Hà Nội'),
(18, 'Lý Nhật Quang', '0912000018', 'member18@vita.test', '1988-10-03', 'male', 'Sơn Tây, Hà Nội'),
(19, 'Ngô Hà My', '0912000019', 'member19@vita.test', '1999-08-25', 'female', 'Thạch Thất, Hà Nội'),
(20, 'Tạ Anh Quân', '0912000020', 'member20@vita.test', '1993-04-14', 'male', 'Chương Mỹ, Hà Nội')
ON DUPLICATE KEY UPDATE name = VALUES(name), address = VALUES(address);

-- Tài khoản theo ba vai trò; teacher_id/customer_id liên kết tài khoản với hồ sơ tương ứng.
INSERT INTO users (id, username, email, password_hash, role, customer_id, teacher_id, active) VALUES
(1, 'admin', 'admin@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'ADMIN', NULL, NULL, TRUE),
(2, 'teacher1', 'mai.anh@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'TEACHER', NULL, 1, TRUE),
(3, 'teacher2', 'minh.chau@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'TEACHER', NULL, 2, TRUE),
(4, 'teacher3', 'thu.ha@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'TEACHER', NULL, 3, TRUE),
(5, 'teacher4', 'quoc.bao@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'TEACHER', NULL, 4, TRUE),
(6, 'teacher5', 'ngoc.lan@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'TEACHER', NULL, 5, TRUE),
(7, 'member01', 'member01@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 1, NULL, TRUE),
(8, 'member02', 'member02@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 2, NULL, TRUE),
(9, 'member03', 'member03@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 3, NULL, TRUE),
(10, 'member04', 'member04@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 4, NULL, TRUE),
(11, 'member05', 'member05@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 5, NULL, TRUE),
(12, 'member06', 'member06@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 6, NULL, TRUE),
(13, 'member07', 'member07@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 7, NULL, TRUE),
(14, 'member08', 'member08@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 8, NULL, TRUE),
(15, 'member09', 'member09@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 9, NULL, TRUE),
(16, 'member10', 'member10@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 10, NULL, TRUE),
(17, 'member11', 'member11@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 11, NULL, TRUE),
(18, 'member12', 'member12@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 12, NULL, TRUE),
(19, 'member13', 'member13@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 13, NULL, TRUE),
(20, 'member14', 'member14@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 14, NULL, TRUE),
(21, 'member15', 'member15@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 15, NULL, TRUE),
(22, 'member16', 'member16@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 16, NULL, TRUE),
(23, 'member17', 'member17@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 17, NULL, TRUE),
(24, 'member18', 'member18@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 18, NULL, TRUE),
(25, 'member19', 'member19@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 19, NULL, TRUE),
(26, 'member20', 'member20@vita.test', '$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K', 'CUSTOMER', 20, NULL, TRUE)
ON DUPLICATE KEY UPDATE active = VALUES(active);

-- Các lớp mẫu có lịch, học phí, sức chứa và giảng viên phụ trách khác nhau.
INSERT INTO classes (id, teacher_id, name, weekdays, start_time, end_time, start_date, end_date, quantity, price, location, description) VALUES
(1, 1, 'Hatha Yoga nền tảng', '1,3,5', '07:00:00', '08:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 60 DAY), 8, 450000, 'Phòng Sen', 'Lớp nhập môn, tập trung tư thế và hơi thở.'),
(2, 2, 'Vinyasa buổi sáng', '2,4,6', '08:30:00', '09:30:00', DATE_SUB(CURDATE(), INTERVAL 14 DAY), DATE_ADD(CURDATE(), INTERVAL 75 DAY), 12, 520000, 'Phòng Mộc', 'Chuỗi chuyển động theo nhịp thở.'),
(3, 3, 'Yoga trị liệu nhẹ nhàng', '1,3', '10:00:00', '11:00:00', DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_ADD(CURDATE(), INTERVAL 90 DAY), 10, 600000, 'Phòng An', 'Bài tập nhẹ, có điều chỉnh theo thể trạng.'),
(4, 4, 'Power Yoga cuối tuần', '6,7', '15:00:00', '16:15:00', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 90 DAY), 10, 650000, 'Phòng Năng Lượng', 'Rèn sức bền và khả năng kiểm soát tư thế.'),
(5, 5, 'Yin Yoga thư giãn', '2,5', '18:00:00', '19:00:00', DATE_ADD(CURDATE(), INTERVAL 7 DAY), DATE_ADD(CURDATE(), INTERVAL 100 DAY), 14, 480000, 'Phòng Tĩnh', 'Lớp phục hồi, phù hợp sau giờ làm.'),
(6, 2, 'Yoga căn chỉnh nâng cao', '1,4', '18:00:00', '19:00:00', DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 100 DAY), 6, 700000, 'Phòng Mộc', 'Lớp nâng cao với sĩ số giới hạn.')
ON DUPLICATE KEY UPDATE name = VALUES(name), teacher_id = VALUES(teacher_id);

-- Đăng ký ở đủ trạng thái để kiểm thử duyệt, hủy, sức chứa và quyền điểm danh.
INSERT INTO registrations (id, customer_id, class_id, package_months, discount_percent, final_price, status, note) VALUES
(1, 1, 1, 3, 5, 1282500, 'CONFIRMED', 'Đã xác nhận - đủ điều kiện điểm danh'),
(2, 2, 1, 1, 0, 450000, 'CONFIRMED', NULL),
(3, 3, 1, 6, 10, 2430000, 'CONFIRMED', NULL),
(4, 4, 1, 1, 0, 450000, 'CONFIRMED', NULL),
(5, 5, 1, 1, 0, 450000, 'CONFIRMED', NULL),
(6, 6, 1, 1, 0, 450000, 'CONFIRMED', NULL),
(7, 7, 1, 1, 0, 450000, 'CONFIRMED', NULL),
(8, 8, 1, 1, 0, 450000, 'CONFIRMED', 'Lớp đạt sức chứa để demo chặn duyệt'),
(9, 9, 2, 1, 0, 520000, 'PENDING', 'Đang chờ admin duyệt'),
(10, 10, 2, 3, 5, 1482000, 'CONFIRMED', NULL),
(11, 11, 2, 1, 0, 520000, 'CANCELLED', 'Học viên đã hủy'),
(12, 12, 3, 1, 0, 600000, 'PENDING', NULL),
(13, 13, 3, 6, 10, 3240000, 'CONFIRMED', NULL),
(14, 14, 4, 1, 0, 650000, 'CONFIRMED', NULL),
(15, 15, 4, 3, 5, 1852500, 'CONFIRMED', NULL),
(16, 16, 5, 1, 0, 480000, 'PENDING', NULL),
(17, 17, 5, 12, 20, 4608000, 'CONFIRMED', NULL),
(18, 18, 6, 1, 0, 700000, 'PENDING', NULL),
(19, 19, 6, 1, 0, 700000, 'CANCELLED', 'Đơn đã hủy'),
(20, 20, 2, 1, 0, 520000, 'CONFIRMED', NULL)
ON DUPLICATE KEY UPDATE status = VALUES(status), note = VALUES(note);

-- Mốc tuần động giúp dữ liệu buổi học vẫn có ý nghĩa tại ngày chạy seed.
SET @monday_this_week = DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY);
SET @monday_previous_week = DATE_SUB(@monday_this_week, INTERVAL 7 DAY);
SET @monday_next_week = DATE_ADD(@monday_this_week, INTERVAL 7 DAY);

-- Buổi đã hoàn thành dùng cho điểm danh/chấm công; buổi tương lai dùng cho dashboard giảng viên.
INSERT INTO class_sessions (id, class_id, teacher_id, starts_at, ends_at, status, note) VALUES
(1, 1, 1, TIMESTAMP(@monday_previous_week, '07:00:00'), TIMESTAMP(@monday_previous_week, '08:00:00'), 'COMPLETED', NULL),
(2, 1, 1, TIMESTAMP(DATE_ADD(@monday_previous_week, INTERVAL 2 DAY), '07:00:00'), TIMESTAMP(DATE_ADD(@monday_previous_week, INTERVAL 2 DAY), '08:00:00'), 'COMPLETED', NULL),
(3, 1, 1, TIMESTAMP(@monday_this_week, '07:00:00'), TIMESTAMP(@monday_this_week, '08:00:00'), 'COMPLETED', NULL),
(4, 2, 2, TIMESTAMP(DATE_ADD(@monday_this_week, INTERVAL 1 DAY), '08:30:00'), TIMESTAMP(DATE_ADD(@monday_this_week, INTERVAL 1 DAY), '09:30:00'), 'COMPLETED', NULL),
(5, 3, 3, TIMESTAMP(@monday_this_week, '10:00:00'), TIMESTAMP(@monday_this_week, '11:00:00'), 'COMPLETED', NULL),
(6, 1, 1, TIMESTAMP(@monday_next_week, '07:00:00'), TIMESTAMP(@monday_next_week, '08:00:00'), 'SCHEDULED', NULL),
(7, 2, 2, TIMESTAMP(DATE_ADD(@monday_next_week, INTERVAL 1 DAY), '08:30:00'), TIMESTAMP(DATE_ADD(@monday_next_week, INTERVAL 1 DAY), '09:30:00'), 'SCHEDULED', NULL),
(8, 4, 4, TIMESTAMP(DATE_ADD(@monday_next_week, INTERVAL 5 DAY), '15:00:00'), TIMESTAMP(DATE_ADD(@monday_next_week, INTERVAL 5 DAY), '16:15:00'), 'SCHEDULED', NULL)
ON DUPLICATE KEY UPDATE status = VALUES(status);

-- Kết quả điểm danh mẫu liên kết đăng ký hợp lệ, buổi học và tài khoản giảng viên đánh dấu.
INSERT INTO attendances (id, registration_id, session_id, status, note, marked_by) VALUES
(1, 1, 1, 'PRESENT', 'Tập đầy đủ', 2),
(2, 2, 1, 'LATE', 'Đến muộn 5 phút', 2),
(3, 3, 1, 'ABSENT', NULL, 2),
(4, 1, 2, 'PRESENT', NULL, 2),
(5, 4, 2, 'EXCUSED', 'Đã báo nghỉ', 2),
(6, 1, 3, 'PRESENT', NULL, 2),
(7, 10, 4, 'PRESENT', NULL, 3),
(8, 13, 5, 'LATE', NULL, 4)
ON DUPLICATE KEY UPDATE status = VALUES(status), note = VALUES(note);

-- Đánh giá mẫu của học viên đối với các lớp đã tham gia.
INSERT INTO class_reviews (id, customer_id, class_id, rating, comment) VALUES
(1, 1, 1, 5, 'Giảng viên hướng dẫn rõ ràng, lớp học rất dễ theo dõi.'),
(2, 2, 1, 4, 'Không gian yên tĩnh và bài tập phù hợp.'),
(3, 10, 2, 5, 'Buổi học tràn đầy năng lượng.'),
(4, 13, 3, 5, 'Bài tập nhẹ nhàng, được điều chỉnh chu đáo.')
ON DUPLICATE KEY UPDATE rating = VALUES(rating), comment = VALUES(comment);

-- Kỳ lương mẫu để minh họa số phút đã duyệt và tổng tiền của giảng viên.
INSERT INTO teacher_payrolls (id, teacher_id, period_start, period_end, approved_minutes, total_amount, status) VALUES
(1, 1, DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 1 DAY), 120, 600000, 'APPROVED')
ON DUPLICATE KEY UPDATE approved_minutes = VALUES(approved_minutes), total_amount = VALUES(total_amount);

-- Công đã trả lương và công đang chờ duyệt dùng để kiểm thử toàn bộ quy trình CN05.
INSERT INTO teacher_work_logs
(id, teacher_id, session_id, payroll_id, actual_start, actual_end, approved_minutes, hourly_rate_snapshot, amount, status, approved_by, approved_at, note) VALUES
(1, 1, 1, 1, TIMESTAMP(@monday_previous_week, '06:55:00'), TIMESTAMP(@monday_previous_week, '08:00:00'), 60, 300000, 300000, 'PAID', 1, NOW(), 'Công buổi đã xác nhận'),
(2, 1, 2, 1, TIMESTAMP(DATE_ADD(@monday_previous_week, INTERVAL 2 DAY), '06:58:00'), TIMESTAMP(DATE_ADD(@monday_previous_week, INTERVAL 2 DAY), '08:00:00'), 60, 300000, 300000, 'PAID', 1, NOW(), 'Công buổi đã xác nhận'),
(3, 1, 3, NULL, TIMESTAMP(@monday_this_week, '06:58:00'), TIMESTAMP(@monday_this_week, '08:00:00'), 0, 300000, 0, 'PENDING', NULL, NULL, 'Chờ admin xác nhận'),
(4, 2, 4, NULL, TIMESTAMP(DATE_ADD(@monday_this_week, INTERVAL 1 DAY), '08:28:00'), TIMESTAMP(DATE_ADD(@monday_this_week, INTERVAL 1 DAY), '09:30:00'), 0, 280000, 0, 'PENDING', NULL, NULL, 'Chờ admin xác nhận')
ON DUPLICATE KEY UPDATE status = VALUES(status), note = VALUES(note);
