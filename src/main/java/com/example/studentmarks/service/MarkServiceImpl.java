package com.example.studentmarks.service;

import com.example.studentmarks.dto.StudentMarkDTO;
import com.example.studentmarks.dto.SubjectAverageDTO;
import com.example.studentmarks.dto.SummaryDTO;
import com.example.studentmarks.entity.StudentMark;
import com.example.studentmarks.exception.ResourceNotFoundException;
import com.example.studentmarks.repository.MarkRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MarkServiceImpl implements MarkService {

    private static final int MAX_TOP_LIMIT = 100;
    private static final int PASS_MARK = 40;

    private final MarkRepository repository;

    public MarkServiceImpl(MarkRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudentMarkDTO addMark(StudentMarkDTO dto) {
        validate(dto);
        StudentMark entity = new StudentMark();
        copy(dto, entity);
        return toDto(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getAllMarks() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentMarkDTO getMarkById(Integer studentId) {
        return toDto(find(studentId));
    }

    @Override
    public StudentMarkDTO updateMark(Integer studentId, StudentMarkDTO dto) {
        validate(dto);
        StudentMark entity = find(studentId);
        copy(dto, entity);
        return toDto(repository.save(entity));
    }

    @Override
    public void deleteMark(Integer studentId) {
        repository.delete(find(studentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getByMinMarks(Integer minMarks) {
        if (minMarks == null || minMarks < 0 || minMarks > 100) {
            throw new IllegalArgumentException("minMarks must be between 0 and 100");
        }
        return repository.findByMarksGreaterThanEqual(minMarks).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getBySubject(String subject) {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Subject must not be blank");
        }
        return repository.findBySubjectIgnoreCase(subject.trim()).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getTopScorers(Integer limit) {
        if (limit == null || limit < 1 || limit > MAX_TOP_LIMIT) {
            throw new IllegalArgumentException("limit must be between 1 and " + MAX_TOP_LIMIT);
        }
        return repository.findTopNByOrderByMarksDesc(PageRequest.of(0, limit)).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubjectAverageDTO> getSubjectAverages() {
        return repository.findSubjectAverages().stream()
                .map(a -> new SubjectAverageDTO(a.subject(), round(a.averageMarks(), 2), a.studentCount()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SummaryDTO getSummary() {
        List<StudentMark> all = repository.findAll();
        if (all.isEmpty()) {
            return new SummaryDTO(0, 0.0, null, null, 0.0);
        }
        int total = all.size();
        double avg = all.stream().mapToInt(StudentMark::getMarks).average().orElse(0);
        int high = all.stream().mapToInt(StudentMark::getMarks).max().orElse(0);
        int low = all.stream().mapToInt(StudentMark::getMarks).min().orElse(0);
        long passed = all.stream().filter(m -> m.getMarks() >= PASS_MARK).count();
        return new SummaryDTO(total, round(avg, 2), high, low, round(passed * 100.0 / total, 1));
    }

    // ---------- helpers ----------

    private static double round(Double value, int places) {
        if (value == null) return 0.0;
        double f = Math.pow(10, places);
        return Math.round(value * f) / f;
    }

    private StudentMark find(Integer studentId) {
        return repository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student record not found with id " + studentId));
    }

    private void validate(StudentMarkDTO dto) {
        if (dto.getSubject() == null || dto.getSubject().isBlank()) {
            throw new IllegalArgumentException("Subject must not be blank");
        }
        if (dto.getStudentName() == null || dto.getStudentName().isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (dto.getMarks() == null || dto.getMarks() < 0 || dto.getMarks() > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        if (dto.getExamDate() == null) {
            throw new IllegalArgumentException("Exam date is required");
        }
    }

    private void copy(StudentMarkDTO dto, StudentMark entity) {
        entity.setStudentName(dto.getStudentName().trim());
        entity.setSubject(dto.getSubject().trim());
        entity.setMarks(dto.getMarks());
        entity.setExamDate(dto.getExamDate());
    }

    private StudentMarkDTO toDto(StudentMark e) {
        return new StudentMarkDTO(e.getStudentId(), e.getStudentName(), e.getSubject(), e.getMarks(), e.getExamDate());
    }
}
