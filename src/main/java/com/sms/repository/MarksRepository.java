package com.sms.repository;

import com.sms.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MarksRepository extends JpaRepository<Marks, Long> {

    List<Marks> findByStudentIdOrderBySemesterAscSubjectAsc(Long studentId);

    void deleteByStudentId(Long studentId);

    boolean existsByStudentIdAndSubjectIgnoreCaseAndSemester(Long studentId, String subject, int semester);

    boolean existsByStudentIdAndSubjectIgnoreCaseAndSemesterAndIdNot(Long studentId, String subject, int semester, Long id);

    @Query("select avg(m.score) from Marks m where m.student.id = :studentId")
    Double findAverageScoreByStudentId(@Param("studentId") Long studentId);
}
