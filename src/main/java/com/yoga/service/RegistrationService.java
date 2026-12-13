package com.yoga.service;

import com.yoga.entity.Registration;
import com.yoga.dto.RegistrationSummary;

import java.util.List;

/** Hợp đồng đăng ký, duyệt và hủy lớp học. */
public interface RegistrationService {
    /**
     * Truy vấn dữ liệu RegistrationService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<Registration> listForCurrentCustomer(String username);

    /**
     * Truy vấn dữ liệu RegistrationService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<Registration> listAll();

    /**
     * Tổng hợp số liệu RegistrationService phục vụ báo cáo và kiểm tra nghiệp vụ.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<RegistrationSummary> summariesForCurrentCustomer(String username);

    /**
     * Tổng hợp số liệu RegistrationService phục vụ báo cáo và kiểm tra nghiệp vụ.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<RegistrationSummary> summariesAll();

    /**
     * Tạo mới dữ liệu RegistrationService sau khi kiểm tra các điều kiện đầu vào.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @param packageMonths giá trị packageMonths phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long register(String username, long classId, int packageMonths);

    /**
     * Duyệt bản ghi công đang chờ, tính số phút và số tiền theo đơn giá tại thời điểm chấm công.
     * @param registrationId mã đăng ký lớp
     */
    void approve(long registrationId);

    /**
     * Từ chối bản ghi công đang chờ và đưa giá trị công, tiền về không.
     * @param registrationId mã đăng ký lớp
     */
    void reject(long registrationId);

    /**
     * Kiểm tra ràng buộc RegistrationService tương ứng với điều kiện được cung cấp.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param registrationId mã đăng ký lớp
     */
    void cancel(String username, long registrationId);
}
