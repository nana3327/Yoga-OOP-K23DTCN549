package com.yoga.service.impl;

import com.yoga.dao.RegistrationDao;
import com.yoga.dao.UserDao;
import com.yoga.dao.YogaClassDao;
import com.yoga.entity.Registration;
import com.yoga.dto.RegistrationSummary;
import com.yoga.entity.User;
import com.yoga.entity.YogaClass;
import com.yoga.enums.RegistrationStatus;
import com.yoga.enums.Role;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.RegistrationService;
import com.yoga.util.PriceCalculator;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Thực thi đăng ký lớp và chống đăng ký/duyệt vượt sức chứa bằng khóa transaction. */
@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final RegistrationDao registrationDao;
    private final YogaClassDao classDao;
    private final UserDao userDao;
    private final PriceCalculator priceCalculator;

    /**
     * Khởi tạo RegistrationServiceImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param registrationDao giá trị registrationDao phục vụ thao tác
     * @param classDao giá trị classDao phục vụ thao tác
     * @param userDao giá trị userDao phục vụ thao tác
     * @param priceCalculator giá trị priceCalculator phục vụ thao tác
     */
    public RegistrationServiceImpl(RegistrationDao registrationDao, YogaClassDao classDao,
                                    UserDao userDao, PriceCalculator priceCalculator) {
        this.registrationDao = registrationDao;
        this.classDao = classDao;
        this.userDao = userDao;
        this.priceCalculator = priceCalculator;
    }

    /**
     * Truy vấn dữ liệu RegistrationServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<Registration> listForCurrentCustomer(String username) {
        User user = requireCustomer(username);
        return registrationDao.findAll(user.getCustomerId());
    }

    /**
     * Truy vấn dữ liệu RegistrationServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<Registration> listAll() {
        return registrationDao.findAll(null);
    }

    /**
     * Tổng hợp số liệu RegistrationServiceImpl phục vụ báo cáo và kiểm tra nghiệp vụ.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<RegistrationSummary> summariesForCurrentCustomer(String username) {
        User user = requireCustomer(username);
        return registrationDao.findSummaries(user.getCustomerId());
    }

    /**
     * Tổng hợp số liệu RegistrationServiceImpl phục vụ báo cáo và kiểm tra nghiệp vụ.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<RegistrationSummary> summariesAll() {
        return registrationDao.findSummaries(null);
    }

    /**
     * Tạo mới dữ liệu RegistrationServiceImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @param packageMonths giá trị packageMonths phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER')")
    public long register(String username, long classId, int packageMonths) {
        User user = requireCustomer(username);
        YogaClass yogaClass = classDao.lockById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Lớp học không còn mở."));
        if (yogaClass.getAvailableSlots() < 1) {
            throw new BusinessRuleException("Lớp học đã đủ số lượng học viên.");
        }
        if (registrationDao.hasActiveRegistration(user.getCustomerId(), classId)) {
            throw new BusinessRuleException("Bạn đã đăng ký lớp này hoặc đang chờ duyệt.");
        }
        var discount = priceCalculator.discountPercent(packageMonths);
        var amount = priceCalculator.finalPrice(yogaClass.getMonthlyPrice(), packageMonths);
        return registrationDao.insert(new Registration(null, user.getCustomerId(), classId, packageMonths,
                discount, amount, RegistrationStatus.PENDING, LocalDateTime.now()));
    }

    /**
     * Duyệt bản ghi công đang chờ, tính số phút và số tiền theo đơn giá tại thời điểm chấm công.
     * @param registrationId mã đăng ký lớp
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void approve(long registrationId) {
        Registration registration = pendingRegistration(registrationId);
        YogaClass yogaClass = classDao.lockById(registration.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Lớp học không còn hoạt động."));
        if (yogaClass.getAvailableSlots() < 1) {
            throw new BusinessRuleException("Lớp đã đủ chỗ; không thể xác nhận thêm.");
        }
        registrationDao.updateStatus(registrationId, RegistrationStatus.CONFIRMED);
    }

    /**
     * Từ chối bản ghi công đang chờ và đưa giá trị công, tiền về không.
     * @param registrationId mã đăng ký lớp
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void reject(long registrationId) {
        pendingRegistration(registrationId);
        registrationDao.updateStatus(registrationId, RegistrationStatus.CANCELLED);
    }

    /**
     * Kiểm tra ràng buộc RegistrationServiceImpl tương ứng với điều kiện được cung cấp.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param registrationId mã đăng ký lớp
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER')")
    public void cancel(String username, long registrationId) {
        User user = requireCustomer(username);
        Registration registration = registrationDao.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn đăng ký."));
        if (!user.getCustomerId().equals(registration.getCustomerId())) {
            throw new BusinessRuleException("Bạn chỉ có thể hủy đơn đăng ký của chính mình.");
        }
        if (registration.getStatus() != RegistrationStatus.PENDING
                && registration.getStatus() != RegistrationStatus.CONFIRMED) {
            throw new BusinessRuleException("Đơn đăng ký đã được xử lý trước đó.");
        }
        registrationDao.updateStatus(registrationId, RegistrationStatus.CANCELLED);
    }

    /**
     * Thực hiện thao tác pendingRegistration trong phạm vi trách nhiệm của RegistrationServiceImpl.
     * @param id mã định danh của đối tượng
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private Registration pendingRegistration(long id) {
        Registration registration = registrationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn đăng ký."));
        if (registration.getStatus() != RegistrationStatus.PENDING) {
            throw new BusinessRuleException("Chỉ đơn đang chờ mới được xử lý.");
        }
        return registration;
    }

    /**
     * Thực hiện thao tác requireCustomer trong phạm vi trách nhiệm của RegistrationServiceImpl.
     * @param identifier giá trị identifier phục vụ thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private User requireCustomer(String identifier) {
        User user = userDao.findActiveByIdentifier(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản học viên."));
        if (user.getRole() != Role.CUSTOMER || user.getCustomerId() == null) {
            throw new BusinessRuleException("Tài khoản này không liên kết hồ sơ học viên.");
        }
        return user;
    }
}
