package com.yoga.service.impl;

import com.yoga.dao.ClassSessionDao;
import com.yoga.dao.TeacherDao;
import com.yoga.dao.YogaClassDao;
import com.yoga.dto.ClassForm;
import com.yoga.entity.ClassSession;
import com.yoga.entity.Teacher;
import com.yoga.entity.YogaClass;
import com.yoga.enums.SessionStatus;
import com.yoga.enums.TeacherStatus;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.ClassService;
import com.yoga.util.ScheduleRules;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Tạo lớp, kiểm tra trùng lịch và sinh lịch buổi học trong một transaction. */
@Service
public class ClassServiceImpl implements ClassService {
    private final YogaClassDao classDao;
    private final ClassSessionDao sessionDao;
    private final TeacherDao teacherDao;

    /**
     * Khởi tạo ClassServiceImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param classDao giá trị classDao phục vụ thao tác
     * @param sessionDao giá trị sessionDao phục vụ thao tác
     * @param teacherDao giá trị teacherDao phục vụ thao tác
     */
    public ClassServiceImpl(YogaClassDao classDao, ClassSessionDao sessionDao, TeacherDao teacherDao) {
        this.classDao = classDao;
        this.sessionDao = sessionDao;
        this.teacherDao = teacherDao;
    }

    /**
     * Truy vấn dữ liệu ClassServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    public List<YogaClass> listPublic() {
        return classDao.findAll(null, false);
    }

    /**
     * Truy vấn dữ liệu ClassServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<YogaClass> listAdmin() {
        return classDao.findAll(null, true);
    }

    /**
     * Truy vấn dữ liệu ClassServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('TEACHER')")
    public List<YogaClass> listForTeacher(long teacherId) {
        return classDao.findAll(teacherId, true);
    }

    /**
     * Truy vấn dữ liệu ClassServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Override
    @Transactional(readOnly = true)
    public YogaClass findById(long id) {
        return classDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học."));
    }

    /**
     * Tạo mới dữ liệu ClassServiceImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @return mã định danh hoặc giá trị số đã tính được
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public long create(ClassForm form) {
        YogaClass draft = toEntity(null, form);
        validateSchedule(draft);
        if (!teacherDao.lockActiveTeacher(draft.getTeacherId())) {
            throw new BusinessRuleException("Giảng viên không tồn tại hoặc đã ngừng hoạt động.");
        }
        ensureNoConflict(draft, null);
        long classId = classDao.insert(draft);
        YogaClass saved = new YogaClass(classId, draft.getTeacherId(), draft.getName(), draft.getWeekdays(),
                draft.getStartTime(), draft.getEndTime(), draft.getStartDate(), draft.getEndDate(),
                draft.getCapacity(), draft.getMonthlyPrice(), draft.getLocation(), draft.getDescription(), 0);
        sessionDao.insertBatch(generateSessions(saved));
        return classId;
    }

    /**
     * Cập nhật dữ liệu ClassServiceImpl và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void update(long id, ClassForm form) {
        YogaClass current = classDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học."));
        YogaClass updated = toEntity(id, form);
        validateSchedule(updated);
        if (updated.getCapacity() < current.getConfirmedCount()) {
            throw new BusinessRuleException("Sức chứa mới nhỏ hơn số học viên đã xác nhận.");
        }
        if (!teacherDao.lockActiveTeacher(updated.getTeacherId())) {
            throw new BusinessRuleException("Giảng viên không tồn tại hoặc đã ngừng hoạt động.");
        }
        if (classDao.hasSessions(id) && scheduleChanged(current, updated)) {
            throw new BusinessRuleException("Lớp đã có buổi học; không thể thay đổi giảng viên hoặc lịch lặp.");
        }
        ensureNoConflict(updated, id);
        classDao.update(updated);
        if (!classDao.hasSessions(id)) {
            sessionDao.insertBatch(generateSessions(updated));
        }
    }

    /**
     * Loại bỏ dữ liệu ClassServiceImpl theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) {
        if (classDao.findById(id).isEmpty()) throw new ResourceNotFoundException("Không tìm thấy lớp học.");
        classDao.softDelete(id);
    }

    /**
     * Thực hiện thao tác ensureNoConflict trong phạm vi trách nhiệm của ClassServiceImpl.
     * @param candidate giá trị candidate phục vụ thao tác
     * @param excludedClassId giá trị excludedClassId phục vụ thao tác
     */
    private void ensureNoConflict(YogaClass candidate, Long excludedClassId) {
        for (YogaClass existing : classDao.findAll(candidate.getTeacherId(), true)) {
            if ((excludedClassId == null || !excludedClassId.equals(existing.getId()))
                    && ScheduleRules.overlaps(candidate.getWeekdays(), candidate.getStartTime(),
                    candidate.getEndTime(), candidate.getStartDate(), candidate.getEndDate(), existing)) {
                throw new BusinessRuleException("Lịch dạy bị trùng với lớp \"" + existing.getName() + "\".");
            }
        }
    }

    /**
     * Thực hiện thao tác validateSchedule trong phạm vi trách nhiệm của ClassServiceImpl.
     * @param yogaClass giá trị yogaClass phục vụ thao tác
     */
    private static void validateSchedule(YogaClass yogaClass) {
        if (yogaClass.getName() == null || yogaClass.getName().isBlank()
                || yogaClass.getName().length() > 100 || yogaClass.getCapacity() < 1
                || yogaClass.getMonthlyPrice() == null || yogaClass.getMonthlyPrice().signum() < 0
                || yogaClass.getMonthlyPrice().scale() > 2
                || yogaClass.getLocation() == null || yogaClass.getLocation().isBlank()
                || yogaClass.getLocation().length() > 100
                || yogaClass.getDescription() == null || yogaClass.getDescription().length() > 500) {
            throw new BusinessRuleException("Thông tin lớp học không hợp lệ.");
        }
        try {
            ScheduleRules.validate(yogaClass.getWeekdays(), yogaClass.getStartTime(), yogaClass.getEndTime(),
                    yogaClass.getStartDate(), yogaClass.getEndDate());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleException(exception.getMessage());
        }
        if (yogaClass.getStartDate().isBefore(LocalDate.now().minusMonths(12))) {
            throw new BusinessRuleException("Ngày bắt đầu lớp không thể cũ hơn 12 tháng.");
        }
    }

    /**
     * Thực hiện thao tác generateSessions trong phạm vi trách nhiệm của ClassServiceImpl.
     * @param yogaClass giá trị yogaClass phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    private static List<ClassSession> generateSessions(YogaClass yogaClass) {
        List<ClassSession> sessions = new ArrayList<>();
        LocalDate firstDate = yogaClass.getStartDate().isBefore(LocalDate.now())
                ? LocalDate.now() : yogaClass.getStartDate();
        for (LocalDate day = firstDate; !day.isAfter(yogaClass.getEndDate()); day = day.plusDays(1)) {
            if (yogaClass.getWeekdays().contains(day.getDayOfWeek().getValue())) {
                sessions.add(new ClassSession(null, yogaClass.getId(), yogaClass.getTeacherId(),
                        LocalDateTime.of(day, yogaClass.getStartTime()),
                        LocalDateTime.of(day, yogaClass.getEndTime()), SessionStatus.SCHEDULED));
            }
        }
        return sessions;
    }

    /**
     * Thực hiện thao tác scheduleChanged trong phạm vi trách nhiệm của ClassServiceImpl.
     * @param original giá trị original phục vụ thao tác
     * @param updated giá trị updated phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    private static boolean scheduleChanged(YogaClass original, YogaClass updated) {
        return !original.getTeacherId().equals(updated.getTeacherId())
                || !original.getWeekdays().equals(updated.getWeekdays())
                || !original.getStartTime().equals(updated.getStartTime())
                || !original.getEndTime().equals(updated.getEndTime())
                || !original.getStartDate().equals(updated.getStartDate())
                || !original.getEndDate().equals(updated.getEndDate());
    }

    /**
     * Chuyển dữ liệu biểu mẫu đã chuẩn hóa thành đối tượng nghiệp vụ để lưu trữ.
     * @param id mã định danh của đối tượng
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private static YogaClass toEntity(Long id, ClassForm form) {
        Set<Integer> days = form.getWeekdays() == null ? Set.of() : new HashSet<>(form.getWeekdays());
        if (days.stream().anyMatch(day -> day < 1 || day > 7)) {
            throw new BusinessRuleException("Ngày học trong tuần không hợp lệ.");
        }
        return new YogaClass(id, form.getTeacherId(), form.getName().trim(), days,
                form.getStartTime(), form.getEndTime(), form.getStartDate(), form.getEndDate(),
                form.getCapacity(), form.getMonthlyPrice(), form.getLocation().trim(),
                form.getDescription() == null ? "" : form.getDescription().trim(), 0);
    }
}
