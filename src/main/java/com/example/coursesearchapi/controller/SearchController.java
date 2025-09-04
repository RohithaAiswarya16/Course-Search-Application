package com.example.coursesearchapi.controller;

import com.example.coursesearchapi.document.CourseDocument;
import com.example.coursesearchapi.dto.ApiResponse;
import com.example.coursesearchapi.dto.SearchParams;
import com.example.coursesearchapi.dto.SearchResult;
import com.example.coursesearchapi.repository.CourseRepository;
import com.example.coursesearchapi.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Search REST Controller
 * Handles all search-related HTTP endpoints
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @Autowired
    private CourseRepository courseRepository;

    /**
     * Main search endpoint with filters, pagination, and sorting
     * GET /api/search
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<SearchResult>> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startDate,
            @RequestParam(defaultValue = "upcoming") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        try {
            // Create search parameters
            SearchParams params = new SearchParams();
            params.setQ(q);
            params.setMinAge(minAge);
            params.setMaxAge(maxAge);
            params.setCategory(category);
            params.setType(type);
            params.setMinPrice(minPrice);
            params.setMaxPrice(maxPrice);
            params.setStartDate(startDate);
            params.setSort(sort);
            params.setPage(page);
            params.setSize(size);

            // Execute search
            SearchResult result = searchService.searchCourses(params);
            
            return ResponseEntity.ok(ApiResponse.success(result));

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Internal server error", e.getMessage()));
        }
    }

    /**
     * Autocomplete suggestions endpoint
     * GET /api/search/suggest
     */
    @GetMapping("/search/suggest")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> suggest(
            @RequestParam String q) {

        try {
            if (q == null || q.trim().isEmpty()) {
                Map<String, List<String>> emptyResult = new HashMap<>();
                emptyResult.put("suggestions", List.of());
                return ResponseEntity.ok(ApiResponse.success(emptyResult));
            }

            List<String> suggestions = searchService.getSuggestions(q, 10);
            
            Map<String, List<String>> result = new HashMap<>();
            result.put("suggestions", suggestions);
            
            return ResponseEntity.ok(ApiResponse.success(result));

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Internal server error", e.getMessage()));
        }
    }

    /**
     * Get available filter options
     * GET /api/search/filters
     */
    @GetMapping("/search/filters")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFilters() {
        try {
            Map<String, Object> filters = new HashMap<>();
            filters.put("categories", searchService.getCategories());
            filters.put("types", searchService.getTypes());
            
            return ResponseEntity.ok(ApiResponse.success(filters));

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Internal server error", e.getMessage()));
        }
    }

    /**
     * Get course by ID
     * GET /api/search/{id}
     */
    @GetMapping("/search/{id}")
    public ResponseEntity<ApiResponse<CourseDocument>> getCourse(@PathVariable String id) {
        try {
            Optional<CourseDocument> course = searchService.getCourseById(id);
            
            if (course.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(course.get()));
            } else {
                return ResponseEntity.status(404)
                        .body(ApiResponse.error("Course not found", "No course found with ID: " + id));
            }

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Internal server error", e.getMessage()));
        }
    }
}
