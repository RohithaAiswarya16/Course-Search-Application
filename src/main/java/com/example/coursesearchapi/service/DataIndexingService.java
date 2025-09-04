package com.example.coursesearchapi.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import com.example.coursesearchapi.document.CourseDocument;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Arrays;

/**
 * Data Indexing Service
 * Handles bulk indexing of sample course data into Elasticsearch
 */
@Service
public class DataIndexingService {

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    private static final String COURSES_INDEX = "courses";
    private final ObjectMapper objectMapper;

    public DataIndexingService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Initialize data when application starts
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initializeData() {
        try {
            createIndexIfNotExists();
            indexSampleData();
        } catch (Exception e) {
            System.err.println("Failed to initialize data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Create Elasticsearch index if it doesn't exist
     */
    private void createIndexIfNotExists() throws IOException {
        ExistsRequest existsRequest = ExistsRequest.of(e -> e.index(COURSES_INDEX));
        
        if (!elasticsearchClient.indices().exists(existsRequest).value()) {
            System.out.println("Creating courses index...");
            
            CreateIndexRequest createRequest = CreateIndexRequest.of(c -> c
                    .index(COURSES_INDEX)
                    .mappings(m -> m
                            .properties("id", p -> p.keyword(k -> k))
                            .properties("title", p -> p
                                    .text(t -> t
                                            .analyzer("standard")
                                            .fields("keyword", f -> f.keyword(k -> k))
                                    )
                            )
                            .properties("suggest", p -> p.completion(cmp -> cmp))
                            .properties("description", p -> p.text(t -> t.analyzer("standard")))
                            .properties("category", p -> p.keyword(k -> k))
                            .properties("type", p -> p.keyword(k -> k))
                            .properties("gradeRange", p -> p.keyword(k -> k))
                            .properties("minAge", p -> p.integer(i -> i))
                            .properties("maxAge", p -> p.integer(i -> i))
                            .properties("price", p -> p.double_(d -> d))
                            .properties("nextSessionDate", p -> p.date(d -> d))
                    )
            );
            
            elasticsearchClient.indices().create(createRequest);
            System.out.println("Courses index created successfully");
        }
    }

    /**
     * Bulk index sample course data from JSON file
     */
    private void indexSampleData() throws IOException {
        System.out.println("Loading sample course data...");
        
        // Load JSON data from resources
        ClassPathResource resource = new ClassPathResource("sample-courses.json");
        List<Map<String, Object>> coursesData = objectMapper.readValue(
                resource.getInputStream(), 
                new TypeReference<List<Map<String, Object>>>() {}
        );

        // Build bulk request
        BulkRequest.Builder bulkBuilder = new BulkRequest.Builder();
        
        for (Map<String, Object> courseData : coursesData) {
            // Convert nextSessionDate string to OffsetDateTime
            String dateString = (String) courseData.get("nextSessionDate");
            // Handle 'Z' suffix (Zulu time) by replacing with '+00:00' for OffsetDateTime parsing
            if (dateString.endsWith("Z")) {
                dateString = dateString.substring(0, dateString.length() - 1) + "+00:00";
            }
            OffsetDateTime nextSessionDate = OffsetDateTime.parse(dateString, DateTimeFormatter.ISO_OFFSET_DATE_TIME);

            // Create suggest field for autocomplete
            String title = (String) courseData.get("title");
            List<String> suggest = Arrays.asList(title);

            CourseDocument course = new CourseDocument(
                    (String) courseData.get("id"),
                    title,
                    suggest,
                    (String) courseData.get("description"),
                    (String) courseData.get("category"),
                    (String) courseData.get("type"),
                    (String) courseData.get("gradeRange"),
                    (Integer) courseData.get("minAge"),
                    (Integer) courseData.get("maxAge"),
                    ((Number) courseData.get("price")).doubleValue(),
                    nextSessionDate
            );

            bulkBuilder.operations(op -> op
                    .index(idx -> idx
                            .index(COURSES_INDEX)
                            .id(course.getId())
                            .document(course)
                    )
            );
        }

        // Execute bulk indexing
        BulkResponse bulkResponse = elasticsearchClient.bulk(bulkBuilder.build());
        
        if (bulkResponse.errors()) {
            System.err.println("Bulk indexing completed with errors:");
            for (BulkResponseItem item : bulkResponse.items()) {
                if (item.error() != null) {
                    System.err.println("Error indexing document " + item.id() + ": " + item.error().reason());
                }
            }
        } else {
            System.out.println("Successfully indexed " + coursesData.size() + " courses");
        }
    }
}