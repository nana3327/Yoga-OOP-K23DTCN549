-- Khởi tạo schema UTF-8 cho toàn bộ dữ liệu nghiệp vụ của hệ thống Yoga Vita.
CREATE DATABASE IF NOT EXISTS yoga_oop
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE yoga_oop;

-- Hồ sơ học viên; deleted_at hỗ trợ xóa mềm và các khóa duy nhất chống trùng liên hệ.
CREATE TABLE IF NOT EXISTS customers (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(100) NOT NULL,
  birthday DATE NOT NULL,
  gender VARCHAR(10) NOT NULL,
  address VARCHAR(255) NULL,
  note VARCHAR(255) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_customers_phone (phone),
  UNIQUE KEY uq_customers_email (email),
  KEY idx_customers_name (name),
  CONSTRAINT chk_customers_gender CHECK (gender IN ('male', 'female', 'other'))
) ENGINE=InnoDB;

-- Hồ sơ giảng viên của CN05; trạng thái công tác tách biệt với trạng thái tài khoản đăng nhập.
CREATE TABLE IF NOT EXISTS teachers (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(100) NOT NULL,
  birthday DATE NOT NULL,
  exp_year SMALLINT UNSIGNED NOT NULL DEFAULT 0,
  specialty VARCHAR(100) NOT NULL DEFAULT 'Yoga tổng hợp',
  description VARCHAR(500) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_teachers_phone (phone),
  UNIQUE KEY uq_teachers_email (email),
  KEY idx_teachers_name (name),
  KEY idx_teachers_status (status, deleted_at),
  CONSTRAINT chk_teachers_experience CHECK (exp_year <= 80),
  CONSTRAINT chk_teachers_status CHECK (status IN ('ACTIVE', 'ON_LEAVE', 'INACTIVE'))
) ENGINE=InnoDB;

-- Tài khoản xác thực; mỗi tài khoản chỉ liên kết tối đa một hồ sơ học viên hoặc giảng viên.
CREATE TABLE IF NOT EXISTS users (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username VARCHAR(100) NOT NULL,
  email VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  customer_id BIGINT UNSIGNED NULL,
  teacher_id BIGINT UNSIGNED NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_users_username (username),
  UNIQUE KEY uq_users_email (email),
  UNIQUE KEY uq_users_customer (customer_id),
  UNIQUE KEY uq_users_teacher (teacher_id),
  CONSTRAINT fk_users_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL,
  CONSTRAINT fk_users_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE SET NULL,
  CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'TEACHER', 'CUSTOMER')),
  CONSTRAINT chk_users_one_profile CHECK (customer_id IS NULL OR teacher_id IS NULL)
) ENGINE=InnoDB;

-- Lớp Yoga và phân công giảng viên; khóa ngoại RESTRICT bảo vệ lịch sử nghiệp vụ.
CREATE TABLE IF NOT EXISTS classes (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  teacher_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(100) NOT NULL,
  weekdays VARCHAR(20) NOT NULL COMMENT 'Ngày trong tuần, 1=Thứ Hai đến 7=Chủ Nhật',
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  quantity INT UNSIGNED NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  location VARCHAR(100) NOT NULL,
  description VARCHAR(500) NOT NULL DEFAULT '',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL,
  PRIMARY KEY (id),
  KEY idx_classes_teacher_period (teacher_id, start_date, end_date, deleted_at),
  KEY idx_classes_start_date (start_date, deleted_at),
  CONSTRAINT fk_classes_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT,
  CONSTRAINT chk_classes_capacity CHECK (quantity > 0),
  CONSTRAINT chk_classes_price CHECK (price >= 0),
  CONSTRAINT chk_classes_period CHECK (end_date >= start_date),
  CONSTRAINT chk_classes_time CHECK (end_time > start_time)
) ENGINE=InnoDB;

-- Đăng ký lớp của học viên; chỉ bản ghi chưa xóa mới được các DAO nghiệp vụ sử dụng.
CREATE TABLE IF NOT EXISTS registrations (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  customer_id BIGINT UNSIGNED NOT NULL,
  class_id BIGINT UNSIGNED NOT NULL,
  package_months TINYINT UNSIGNED NOT NULL,
  discount_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
  final_price DECIMAL(12,2) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  note VARCHAR(255) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL,
  PRIMARY KEY (id),
  KEY idx_registrations_class_status (class_id, status, deleted_at),
  KEY idx_registrations_customer_status (customer_id, status, deleted_at),
  CONSTRAINT fk_registrations_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
  CONSTRAINT fk_registrations_class FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE RESTRICT,
  CONSTRAINT chk_registrations_months CHECK (package_months IN (1, 3, 6, 12)),
  CONSTRAINT chk_registrations_discount CHECK (discount_percent BETWEEN 0 AND 100),
  CONSTRAINT chk_registrations_price CHECK (final_price >= 0),
  CONSTRAINT chk_registrations_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED'))
) ENGINE=InnoDB;

-- Buổi học cụ thể sinh từ lịch lớp; teacher_id là ảnh chụp phân công tại thời điểm tạo.
CREATE TABLE IF NOT EXISTS class_sessions (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  class_id BIGINT UNSIGNED NOT NULL,
  teacher_id BIGINT UNSIGNED NOT NULL COMMENT 'Snapshot giảng viên phụ trách tại thời điểm tạo buổi',
  starts_at DATETIME NOT NULL,
  ends_at DATETIME NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
  note VARCHAR(255) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_class_session_start (class_id, starts_at),
  KEY idx_sessions_teacher_time (teacher_id, starts_at, ends_at, status),
  CONSTRAINT fk_sessions_class FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE RESTRICT,
  CONSTRAINT fk_sessions_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT,
  CONSTRAINT chk_sessions_time CHECK (ends_at > starts_at),
  CONSTRAINT chk_sessions_status CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB;

-- Điểm danh theo cặp đăng ký-buổi học; khóa duy nhất ngăn một học viên bị ghi hai lần.
CREATE TABLE IF NOT EXISTS attendances (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  registration_id BIGINT UNSIGNED NOT NULL,
  session_id BIGINT UNSIGNED NOT NULL,
  status VARCHAR(20) NOT NULL,
  note VARCHAR(255) NULL,
  marked_by BIGINT UNSIGNED NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_attendance_registration_session (registration_id, session_id),
  KEY idx_attendance_session_status (session_id, status),
  CONSTRAINT fk_attendance_registration FOREIGN KEY (registration_id) REFERENCES registrations(id) ON DELETE RESTRICT,
  CONSTRAINT fk_attendance_session FOREIGN KEY (session_id) REFERENCES class_sessions(id) ON DELETE RESTRICT,
  CONSTRAINT fk_attendance_user FOREIGN KEY (marked_by) REFERENCES users(id) ON DELETE RESTRICT,
  CONSTRAINT chk_attendance_status CHECK (status IN ('PRESENT', 'ABSENT', 'LATE', 'EXCUSED'))
) ENGINE=InnoDB;

-- Đánh giá lớp; mỗi học viên chỉ được tạo một đánh giá cho mỗi lớp.
CREATE TABLE IF NOT EXISTS class_reviews (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  customer_id BIGINT UNSIGNED NOT NULL,
  class_id BIGINT UNSIGNED NOT NULL,
  rating TINYINT UNSIGNED NOT NULL,
  comment TEXT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_reviews_customer_class (customer_id, class_id),
  KEY idx_reviews_class_rating (class_id, rating),
  CONSTRAINT fk_reviews_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
  CONSTRAINT fk_reviews_class FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE RESTRICT,
  CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB;

-- Bảng lương theo kỳ của giảng viên, tổng hợp từ các bản ghi công đã duyệt và chưa gắn kỳ khác.
CREATE TABLE IF NOT EXISTS teacher_payrolls (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  teacher_id BIGINT UNSIGNED NOT NULL,
  period_start DATE NOT NULL,
  period_end DATE NOT NULL,
  approved_minutes INT UNSIGNED NOT NULL DEFAULT 0,
  total_amount DECIMAL(14,2) NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_payroll_teacher_period (teacher_id, period_start, period_end),
  KEY idx_payroll_period (period_start, period_end, status),
  CONSTRAINT fk_payroll_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT,
  CONSTRAINT chk_payroll_period CHECK (period_end >= period_start),
  CONSTRAINT chk_payroll_amount CHECK (total_amount >= 0),
  CONSTRAINT chk_payroll_status CHECK (status IN ('DRAFT', 'APPROVED', 'PAID'))
) ENGINE=InnoDB;

-- Bản ghi công CN05: lưu giờ thực tế, đơn giá snapshot, người duyệt và liên kết kỳ lương.
CREATE TABLE IF NOT EXISTS teacher_work_logs (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  teacher_id BIGINT UNSIGNED NOT NULL,
  session_id BIGINT UNSIGNED NOT NULL,
  payroll_id BIGINT UNSIGNED NULL,
  actual_start DATETIME NOT NULL,
  actual_end DATETIME NOT NULL,
  approved_minutes INT UNSIGNED NOT NULL DEFAULT 0,
  hourly_rate_snapshot DECIMAL(12,2) NOT NULL,
  amount DECIMAL(14,2) NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  approved_by BIGINT UNSIGNED NULL,
  approved_at DATETIME NULL,
  note VARCHAR(255) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_work_log_session (session_id),
  KEY idx_work_logs_teacher_status (teacher_id, status, actual_start),
  KEY idx_work_logs_payroll (payroll_id),
  CONSTRAINT fk_work_log_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT,
  CONSTRAINT fk_work_log_session FOREIGN KEY (session_id) REFERENCES class_sessions(id) ON DELETE RESTRICT,
  CONSTRAINT fk_work_log_payroll FOREIGN KEY (payroll_id) REFERENCES teacher_payrolls(id) ON DELETE RESTRICT,
  CONSTRAINT fk_work_log_approver FOREIGN KEY (approved_by) REFERENCES users(id) ON DELETE RESTRICT,
  CONSTRAINT chk_work_log_time CHECK (actual_end > actual_start),
  CONSTRAINT chk_work_log_rate CHECK (hourly_rate_snapshot >= 0),
  CONSTRAINT chk_work_log_amount CHECK (amount >= 0),
  CONSTRAINT chk_work_log_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'PAID'))
) ENGINE=InnoDB;
