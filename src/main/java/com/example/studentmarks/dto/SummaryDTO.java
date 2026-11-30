package com.example.studentmarks.dto;

public record SummaryDTO(long totalStudents,
                         double averageMarks,
                         Integer highestMarks,
                         Integer lowestMarks,
                         double passPercentage) {
}
