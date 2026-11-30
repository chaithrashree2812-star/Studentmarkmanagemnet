package com.example.studentmarks;

import com.example.studentmarks.dto.StudentMarkDTO;
import com.example.studentmarks.exception.ResourceNotFoundException;
import com.example.studentmarks.repository.MarkRepository;
import com.example.studentmarks.service.MarkServiceImpl;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MarkServiceImplTest {

    private final MarkRepository repo = mock(MarkRepository.class);
    private final MarkServiceImpl service = new MarkServiceImpl(repo);

    @Test
    void rejectsMarksAboveHundred() {
        StudentMarkDTO dto = new StudentMarkDTO(null, "A", "Maths", 101, LocalDate.now());
        assertThrows(IllegalArgumentException.class, () -> service.addMark(dto));
    }

    @Test
    void rejectsBlankSubject() {
        StudentMarkDTO dto = new StudentMarkDTO(null, "A", "  ", 50, LocalDate.now());
        assertThrows(IllegalArgumentException.class, () -> service.addMark(dto));
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(repo.findById(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getMarkById(99));
    }

    @Test
    void topScorersRejectsZeroLimit() {
        assertThrows(IllegalArgumentException.class, () -> service.getTopScorers(0));
    }
}
