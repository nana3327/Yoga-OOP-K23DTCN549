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

    public RegistrationServiceImpl(RegistrationDao registrationDao, YogaClassDao classDao,
                                    UserDao userDao, PriceCalculator priceCalculator) {
        this.registrationDao = registrationDao;
        this.classDao = classDao;
        this.userDao = userDao;
        this.priceCalculator = priceCalculator;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<Registration> listForCurrentCustomer(String username) {
        User user = requireCustomer(username);
        return registrationDao.findAll(user.getCustomerId());
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<Registration> listAll() {
        return registrationDao.findAll(null);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<RegistrationSummary> summariesForCurrentCustomer(String username) {
        User user = requireCustomer(username);
        return registrationDao.findSummaries(user.getCustomerId());
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<RegistrationSummary> summariesAll() {
        return registrationDao.findSummaries(null);
    }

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

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void reject(long registrationId) {
        pendingRegistration(registrationId);
        registrationDao.updateStatus(registrationId, RegistrationStatus.CANCELLED);
    }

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

    private Registration pendingRegistration(long id) {
        Registration registration = registrationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn đăng ký."));
        if (registration.getStatus() != RegistrationStatus.PENDING) {
            throw new BusinessRuleException("Chỉ đơn đang chờ mới được xử lý.");
        }
        return registration;
    }

    private User requireCustomer(String identifier) {
        User user = userDao.findActiveByIdentifier(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản học viên."));
        if (user.getRole() != Role.CUSTOMER || user.getCustomerId() == null) {
            throw new BusinessRuleException("Tài khoản này không liên kết hồ sơ học viên.");
        }
        return user;
    }
}
