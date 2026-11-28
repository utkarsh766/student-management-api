package com.sms.service;

import com.sms.dto.DashboardStats;
import com.sms.repository.AttendanceRepository;
import com.sms.repository.CourseRepository;
import com.sms.repository.MarksRepository;
import com.sms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final AttendanceRepository attendanceRepository;
    private final MarksRepository marksRepository;

    public DashboardService(StudentRepository studentRepository, CourseRepository courseRepository,
                            AttendanceRepository attendanceRepository, MarksRepository marksRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.attendanceRepository = attendanceRepository;
        this.marksRepository = marksRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        return new DashboardStats(studentRepository.count(), courseRepository.count(),
                attendanceRepository.count(), marksRepository.count());
    }
}
