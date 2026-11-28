package com.sms.service;

import com.sms.dto.PageResponse;
import com.sms.dto.StudentRequest;
import com.sms.dto.StudentResponse;
import com.sms.entity.Course;
import com.sms.entity.Student;
import com.sms.exception.ConflictException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.repository.AttendanceRepository;
import com.sms.repository.CourseRepository;
import com.sms.repository.MarksRepository;
import com.sms.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final AttendanceRepository attendanceRepository;
    private final MarksRepository marksRepository;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository,
                          AttendanceRepository attendanceRepository, MarksRepository marksRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.attendanceRepository = attendanceRepository;
        this.marksRepository = marksRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> findAll(String search, Pageable pageable) {
        Page<Student> page = (search == null || search.isBlank())
                ? studentRepository.findAll(pageable)
                : studentRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
        return PageResponse.from(page.map(StudentService::toResponse));
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return toResponse(getStudent(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (studentRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new ConflictException("A student with this email already exists");
        }
        Student student = new Student();
        apply(student, request);
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = getStudent(id);
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new ConflictException("Another student already uses this email");
        }
        apply(student, request);
        return toResponse(studentRepository.save(student));
    }

    /** Deleting a student also removes that student's attendance and marks. */
    @Transactional
    public void delete(Long id) {
        Student student = getStudent(id);
        attendanceRepository.deleteByStudentId(id);
        marksRepository.deleteByStudentId(id);
        studentRepository.delete(student);
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }

    private void apply(Student student, StudentRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course", request.courseId()));
        student.setName(request.name().trim());
        student.setEmail(request.email().trim());
        student.setMobile(request.mobile());
        student.setGender(request.gender());
        student.setAddress(request.address());
        student.setCourse(course);
        student.setAdmissionDate(request.admissionDate());
    }

    private static StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getEmail(), s.getMobile(), s.getGender(),
                s.getAddress(), s.getCourse().getId(), s.getCourse().getCourseName(), s.getAdmissionDate());
    }
}
