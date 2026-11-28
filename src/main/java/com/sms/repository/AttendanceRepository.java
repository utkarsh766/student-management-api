package com.sms.repository;

import com.sms.entity.Attendance;
import com.sms.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    boolean existsByStudentIdAndAttendanceDate(Long studentId, LocalDate date);

    boolean existsByStudentIdAndAttendanceDateAndIdNot(Long studentId, LocalDate date, Long id);

    List<Attendance> findByStudentIdOrderByAttendanceDateDesc(Long studentId);

    long countByStudentId(Long studentId);

    void deleteByStudentId(Long studentId);

    long countByStudentIdAndStatus(Long studentId, AttendanceStatus status);
}
