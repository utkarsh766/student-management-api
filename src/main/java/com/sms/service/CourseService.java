package com.sms.service;

import com.sms.dto.CourseRequest;
import com.sms.dto.CourseResponse;
import com.sms.entity.Course;
import com.sms.exception.ConflictException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.repository.CourseRepository;
import com.sms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public CourseService(CourseRepository courseRepository, StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return courseRepository.findAll().stream().map(CourseService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        return toResponse(getCourse(id));
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        if (courseRepository.existsByCourseNameIgnoreCase(request.courseName().trim())) {
            throw new ConflictException("Course already exists: " + request.courseName());
        }
        Course course = new Course();
        apply(course, request);
        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = getCourse(id);
        if (courseRepository.existsByCourseNameIgnoreCaseAndIdNot(request.courseName().trim(), id)) {
            throw new ConflictException("Another course already uses the name: " + request.courseName());
        }
        apply(course, request);
        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public void delete(Long id) {
        Course course = getCourse(id);
        if (studentRepository.existsByCourseId(id)) {
            throw new ConflictException("Cannot delete a course that still has students enrolled");
        }
        courseRepository.delete(course);
    }

    private Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));
    }

    private static void apply(Course course, CourseRequest request) {
        course.setCourseName(request.courseName().trim());
        course.setDuration(request.duration());
        course.setFees(request.fees());
    }

    private static CourseResponse toResponse(Course c) {
        return new CourseResponse(c.getId(), c.getCourseName(), c.getDuration(), c.getFees());
    }
}
