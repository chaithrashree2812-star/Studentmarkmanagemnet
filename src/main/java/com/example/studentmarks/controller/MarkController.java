package com.example.studentmarks.controller;

import com.example.studentmarks.dto.StudentMarkDTO;
import com.example.studentmarks.dto.SubjectAverageDTO;
import com.example.studentmarks.dto.SummaryDTO;
import com.example.studentmarks.service.MarkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Student Marks", description = "CRUD and reports for student exam marks")
@RestController
@RequestMapping("/api/v1/marks")
public class MarkController {

    private final MarkService service;

    public MarkController(MarkService service) {
        this.service = service;
    }

    // ---------- CRUD ----------

    @Operation(summary = "Add a student mark record")
    @PostMapping
    public ResponseEntity<StudentMarkDTO> add(@Valid @RequestBody StudentMarkDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addMark(dto));
    }

    @Operation(summary = "List all mark records")
    @GetMapping
    public ResponseEntity<List<StudentMarkDTO>> display() {
        return ResponseEntity.ok(service.getAllMarks());
    }

    @Operation(summary = "Get one record by StudentID")
    @GetMapping("/{studentId}")
    public ResponseEntity<StudentMarkDTO> getById(@PathVariable Integer studentId) {
        return ResponseEntity.ok(service.getMarkById(studentId));
    }

    @Operation(summary = "Update a record")
    @PutMapping("/{studentId}")
    public ResponseEntity<StudentMarkDTO> update(@PathVariable Integer studentId,
                                                 @Valid @RequestBody StudentMarkDTO dto) {
        return ResponseEntity.ok(service.updateMark(studentId, dto));
    }

    @Operation(summary = "Delete a record")
    @DeleteMapping("/{studentId}")
    public ResponseEntity<Void> delete(@PathVariable Integer studentId) {
        service.deleteMark(studentId);
        return ResponseEntity.noContent().build();
    }

    // ---------- Reports ----------

    @Operation(summary = "Report: records with marks >= minMarks")
    @GetMapping("/reports/threshold")
    public ResponseEntity<List<StudentMarkDTO>> threshold(@RequestParam Integer minMarks) {
        return ResponseEntity.ok(service.getByMinMarks(minMarks));
    }

    @Operation(summary = "Report: records for one subject (case-insensitive)")
    @GetMapping("/reports/subject")
    public ResponseEntity<List<StudentMarkDTO>> subject(@RequestParam String subject) {
        return ResponseEntity.ok(service.getBySubject(subject));
    }

    @Operation(summary = "Report: top N scorers")
    @GetMapping("/reports/top")
    public ResponseEntity<List<StudentMarkDTO>> top(@RequestParam Integer limit) {
        return ResponseEntity.ok(service.getTopScorers(limit));
    }

    @Operation(summary = "Report: average marks and student count per subject")
    @GetMapping("/reports/average")
    public ResponseEntity<List<SubjectAverageDTO>> average() {
        return ResponseEntity.ok(service.getSubjectAverages());
    }

    @Operation(summary = "Report: class summary (total, average, highest, lowest, pass %)")
    @GetMapping("/reports/summary")
    public ResponseEntity<SummaryDTO> summary() {
        return ResponseEntity.ok(service.getSummary());
    }
}
