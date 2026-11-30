package com.example.studentmarks.service;

import com.example.studentmarks.dto.StudentMarkDTO;
import com.example.studentmarks.dto.SubjectAverageDTO;
import com.example.studentmarks.dto.SummaryDTO;

import java.util.List;

public interface MarkService {

    StudentMarkDTO addMark(StudentMarkDTO dto);

    List<StudentMarkDTO> getAllMarks();

    StudentMarkDTO getMarkById(Integer studentId);

    StudentMarkDTO updateMark(Integer studentId, StudentMarkDTO dto);

    void deleteMark(Integer studentId);

    List<StudentMarkDTO> getByMinMarks(Integer minMarks);

    List<StudentMarkDTO> getBySubject(String subject);

    List<StudentMarkDTO> getTopScorers(Integer limit);

    List<SubjectAverageDTO> getSubjectAverages();

    SummaryDTO getSummary();
}
