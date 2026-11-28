package com.sms.service;

import com.sms.dto.MarksRequest;
import com.sms.dto.MarksResponse;
import com.sms.dto.MarksSummary;
import com.sms.dto.PageResponse;
import com.sms.entity.Marks;
import com.sms.entity.Student;
import com.sms.exception.ConflictException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.repository.MarksRepository;
import com.sms.repository.StudentRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MarksService {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;

    public MarksService(MarksRepository marksRepository, StudentRepository studentRepository) {
        this.marksRepository = marksRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<MarksResponse> findAll(Pageable pageable) {
        return PageResponse.from(marksRepository.findAll(pageable).map(MarksService::toResponse));
    }

    @Transactional(readOnly = true)
    public List<MarksResponse> findByStudent(Long studentId) {
        requireStudent(studentId);
        return marksRepository.findByStudentIdOrderBySemesterAscSubjectAsc(studentId)
                .stream().map(MarksService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MarksSummary summary(Long studentId) {
        requireStudent(studentId);
        int entries = marksRepository.findByStudentIdOrderBySemesterAscSubjectAsc(studentId).size();
        Double avg = marksRepository.findAverageScoreByStudentId(studentId);
        double average = avg == null ? 0.0 : Math.round(avg * 100.0) / 100.0;
        return new MarksSummary(studentId, entries, average);
    }

    @Transactional
    public MarksResponse create(MarksRequest request) {
        Student student = requireStudent(request.studentId());
        String subject = request.subject().trim();
        if (marksRepository.existsByStudentIdAndSubjectIgnoreCaseAndSemester(
                student.getId(), subject, request.semester())) {
            throw new ConflictException("Marks for this student, subject and semester already exist");
        }
        Marks marks = new Marks();
        apply(marks, student, subject, request);
        return toResponse(marksRepository.save(marks));
    }

    @Transactional
    public MarksResponse update(Long id, MarksRequest request) {
        Marks marks = marksRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marks record", id));
        Student student = requireStudent(request.studentId());
        String subject = request.subject().trim();
        if (marksRepository.existsByStudentIdAndSubjectIgnoreCaseAndSemesterAndIdNot(
                student.getId(), subject, request.semester(), id)) {
            throw new ConflictException("Marks for this student, subject and semester already exist");
        }
        apply(marks, student, subject, request);
        return toResponse(marksRepository.save(marks));
    }

    @Transactional
    public void delete(Long id) {
        Marks marks = marksRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marks record", id));
        marksRepository.delete(marks);
    }

    private Student requireStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
    }

    private static void apply(Marks marks, Student student, String subject, MarksRequest request) {
        marks.setStudent(student);
        marks.setSubject(subject);
        marks.setScore(request.score());
        marks.setSemester(request.semester());
    }

    private static MarksResponse toResponse(Marks m) {
        return new MarksResponse(m.getId(), m.getStudent().getId(), m.getStudent().getName(),
                m.getSubject(), m.getScore(), m.getSemester());
    }
}
