package com.sms.service;

import com.sms.dto.AttendanceRequest;
import com.sms.dto.AttendanceResponse;
import com.sms.dto.AttendanceSummary;
import com.sms.dto.PageResponse;
import com.sms.entity.Attendance;
import com.sms.entity.AttendanceStatus;
import com.sms.entity.Student;
import com.sms.exception.ConflictException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.repository.AttendanceRepository;
import com.sms.repository.StudentRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;

    public AttendanceService(AttendanceRepository attendanceRepository, StudentRepository studentRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AttendanceResponse> findAll(Pageable pageable) {
        return PageResponse.from(attendanceRepository.findAll(pageable).map(AttendanceService::toResponse));
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> findByStudent(Long studentId) {
        requireStudent(studentId);
        return attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId)
                .stream().map(AttendanceService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AttendanceSummary summary(Long studentId) {
        requireStudent(studentId);
        long total = attendanceRepository.countByStudentId(studentId);
        long present = attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.PRESENT);
        long late = attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.LATE);
        long absent = attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.ABSENT);
        double percentage = total == 0 ? 0.0 : Math.round(((present + late) * 10000.0) / total) / 100.0;
        return new AttendanceSummary(studentId, total, present, late, absent, percentage);
    }

    @Transactional
    public AttendanceResponse create(AttendanceRequest request) {
        Student student = requireStudent(request.studentId());
        if (attendanceRepository.existsByStudentIdAndAttendanceDate(student.getId(), request.attendanceDate())) {
            throw new ConflictException("Attendance for this student on this date is already recorded");
        }
        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setAttendanceDate(request.attendanceDate());
        attendance.setStatus(request.status());
        return toResponse(attendanceRepository.save(attendance));
    }

    @Transactional
    public AttendanceResponse update(Long id, AttendanceRequest request) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record", id));
        Student student = requireStudent(request.studentId());
        if (attendanceRepository.existsByStudentIdAndAttendanceDateAndIdNot(
                student.getId(), request.attendanceDate(), id)) {
            throw new ConflictException("Attendance for this student on this date is already recorded");
        }
        attendance.setStudent(student);
        attendance.setAttendanceDate(request.attendanceDate());
        attendance.setStatus(request.status());
        return toResponse(attendanceRepository.save(attendance));
    }

    @Transactional
    public void delete(Long id) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record", id));
        attendanceRepository.delete(attendance);
    }

    private Student requireStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
    }

    private static AttendanceResponse toResponse(Attendance a) {
        return new AttendanceResponse(a.getId(), a.getStudent().getId(), a.getStudent().getName(),
                a.getAttendanceDate(), a.getStatus());
    }
}
