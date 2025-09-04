package com.example.coursesearchapi.controller;

import com.example.coursesearchapi.dto.ApiResponse;
import com.example.coursesearchapi.dto.SearchResult;
import com.example.coursesearchapi.document.CourseDocument;
import com.example.coursesearchapi.service.SearchService;
import com.example.coursesearchapi.repository.CourseRepository;
import com.example.coursesearchapi.controller.SearchController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Arrays;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SearchController.class)
public class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SearchService searchService;

    @MockBean
    private CourseRepository courseRepository;

    private CourseDocument sampleCourse;

    @BeforeEach
    public void setup() {
        sampleCourse = new CourseDocument(
                "course-001",
                "Dinosaurs and Fossils Adventure",
                Arrays.asList("Dinosaurs and Fossils Adventure"),
                "Explore the world of dinosaurs through hands-on fossil examination and interactive activities",
                "Science",
                "COURSE",
                "1st-3rd",
                6,
                9,
                75.00,
                OffsetDateTime.parse("2025-02-15T10:00:00Z")
        );
    }

    @Test
    public void testSearchEndpoint() throws Exception {
        SearchResult searchResult = new SearchResult(1, List.of(sampleCourse), 0, 10, 1);
        Mockito.when(searchService.searchCourses(any())).thenReturn(searchResult);

        MvcResult result = mockMvc.perform(get("/api/search")
                .param("q", "dinosaur")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Dinosaurs and Fossils Adventure"));
    }

    @Test
    public void testSuggestEndpoint() throws Exception {
        Mockito.when(searchService.getSuggestions(anyString(), anyInt())).thenReturn(List.of("Dinosaurs and Fossils Adventure"));

        MvcResult result = mockMvc.perform(get("/api/search/suggest")
                .param("q", "dino")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Dinosaurs and Fossils Adventure"));
    }

    @Test
    public void testFiltersEndpoint() throws Exception {
        Mockito.when(searchService.getCategories()).thenReturn(List.of("Science", "Art"));
        Mockito.when(searchService.getTypes()).thenReturn(List.of("COURSE", "CLUB"));

        MvcResult result = mockMvc.perform(get("/api/search/filters")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Science"));
        assertTrue(content.contains("COURSE"));
    }

    @Test
    public void testGetCourseByIdFound() throws Exception {
        Mockito.when(searchService.getCourseById("course-001")).thenReturn(Optional.of(sampleCourse));

        MvcResult result = mockMvc.perform(get("/api/search/course-001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Dinosaurs and Fossils Adventure"));
    }

    @Test
    public void testGetCourseByIdNotFound() throws Exception {
        Mockito.when(searchService.getCourseById("course-999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/search/course-999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
