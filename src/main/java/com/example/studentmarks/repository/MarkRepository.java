package com.example.studentmarks.repository;

import com.example.studentmarks.dto.SubjectAverageDTO;
import com.example.studentmarks.entity.StudentMark;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarkRepository extends JpaRepository<StudentMark, Integer> {

    List<StudentMark> findByMarksGreaterThanEqual(Integer minMarks);

    List<StudentMark> findBySubjectIgnoreCase(String subject);

    /**
     * Top-N scorers. The explicit @Query stops Spring Data from reading "TopN"
     * in the method name as a "Top 1" limit; the Pageable controls N.
     */
    @Query("SELECT s FROM StudentMark s ORDER BY s.marks DESC, s.studentId ASC")
    List<StudentMark> findTopNByOrderByMarksDesc(Pageable pageable);

    /** Average marks and head-count per subject (GROUP BY aggregate). */
    @Query("SELECT new com.example.studentmarks.dto.SubjectAverageDTO(s.subject, AVG(s.marks), COUNT(s)) "
            + "FROM StudentMark s GROUP BY s.subject ORDER BY s.subject")
    List<SubjectAverageDTO> findSubjectAverages();
}
