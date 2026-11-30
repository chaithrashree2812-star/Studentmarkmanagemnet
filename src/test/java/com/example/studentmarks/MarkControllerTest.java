package com.example.studentmarks;

import com.example.studentmarks.controller.MarkController;
import com.example.studentmarks.dto.StudentMarkDTO;
import com.example.studentmarks.dto.SummaryDTO;
import com.example.studentmarks.exception.ResourceNotFoundException;
import com.example.studentmarks.service.MarkService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MarkController.class)
class MarkControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private MarkService service;

    private static final String VALID_BODY =
            "{\"studentName\":\"Ananya\",\"subject\":\"Maths\",\"marks\":92,\"examDate\":\"2026-10-12\"}";

    @Test
    void postValidReturns201() throws Exception {
        when(service.addMark(any())).thenReturn(
                new StudentMarkDTO(1, "Ananya", "Maths", 92, LocalDate.of(2026, 10, 12)));

        mvc.perform(post("/api/v1/marks").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.marks").value(92));
    }

    @Test
    void postMarksAboveHundredReturns400() throws Exception {
        String bad = "{\"studentName\":\"A\",\"subject\":\"Maths\",\"marks\":101,\"examDate\":\"2026-10-12\"}";
        mvc.perform(post("/api/v1/marks").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.marks").exists());
    }

    @Test
    void postBlankSubjectReturns400() throws Exception {
        String bad = "{\"studentName\":\"A\",\"subject\":\"\",\"marks\":50,\"examDate\":\"2026-10-12\"}";
        mvc.perform(post("/api/v1/marks").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.subject").exists());
    }

    @Test
    void getAllReturns200() throws Exception {
        when(service.getAllMarks()).thenReturn(List.of(
                new StudentMarkDTO(1, "Ananya", "Maths", 92, LocalDate.of(2026, 10, 12))));
        mvc.perform(get("/api/v1/marks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Ananya"));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(service.getMarkById(99)).thenThrow(new ResourceNotFoundException("Student record not found with id 99"));
        mvc.perform(get("/api/v1/marks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student record not found with id 99"));
    }

    @Test
    void putValidReturns200() throws Exception {
        when(service.updateMark(eq(1), any())).thenReturn(
                new StudentMarkDTO(1, "Ananya", "Maths", 92, LocalDate.of(2026, 10, 12)));
        mvc.perform(put("/api/v1/marks/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk());
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/v1/marks/1")).andExpect(status().isNoContent());
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        doThrow(new ResourceNotFoundException("not found")).when(service).deleteMark(99);
        mvc.perform(delete("/api/v1/marks/99")).andExpect(status().isNotFound());
    }

    @Test
    void thresholdWithoutParamReturns400() throws Exception {
        mvc.perform(get("/api/v1/marks/reports/threshold")).andExpect(status().isBadRequest());
    }

    @Test
    void thresholdWithTextReturns400() throws Exception {
        mvc.perform(get("/api/v1/marks/reports/threshold").param("minMarks", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void summaryReturns200() throws Exception {
        when(service.getSummary()).thenReturn(new SummaryDTO(3, 70.5, 92, 38, 66.7));
        mvc.perform(get("/api/v1/marks/reports/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(3))
                .andExpect(jsonPath("$.highestMarks").value(92));
    }
}
