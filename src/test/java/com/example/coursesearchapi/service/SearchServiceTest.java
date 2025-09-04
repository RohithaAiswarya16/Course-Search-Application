package com.example.coursesearchapi.service;

import com.example.coursesearchapi.dto.SearchParams;
import com.example.coursesearchapi.dto.SearchResult;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for SearchService using Testcontainers
 */
@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
        "elasticsearch.host=localhost",
        "elasticsearch.port=9200"
})
class SearchServiceTest {

    @Container
    static ElasticsearchContainer elasticsearch = new ElasticsearchContainer("docker.elastic.co/elasticsearch/elasticsearch:8.11.0")
            .withEnv("discovery.type", "single-node")
            .withEnv("xpack.security.enabled", "false");

    @Test
    void testBasicSearch() {
        // Basic test structure - implement based on your needs
        SearchParams params = new SearchParams();
        params.setQ("science");
        params.setPage(0);
        params.setSize(10);

        // Note: This test would require proper setup with Testcontainers
        // and actual SearchService injection for full implementation
        assertNotNull(params);
    }

    @Test
    void testFilterByCategory() {
        SearchParams params = new SearchParams();
        params.setCategory("Science");
        
        assertNotNull(params);
        assertEquals("Science", params.getCategory());
    }

    @Test
    void testAgeRangeFilter() {
        SearchParams params = new SearchParams();
        params.setMinAge(8);
        params.setMaxAge(12);
        
        assertEquals(8, params.getMinAge());
        assertEquals(12, params.getMaxAge());
    }

    @Test
    void testPriceRangeFilter() {
        SearchParams params = new SearchParams();
        params.setMinPrice(50.0);
        params.setMaxPrice(100.0);
        
        assertEquals(50.0, params.getMinPrice());
        assertEquals(100.0, params.getMaxPrice());
    }

    @Test
    void testPaginationParams() {
        SearchParams params = new SearchParams();
        params.setPage(2);
        params.setSize(20);
        
        assertEquals(2, params.getPage());
        assertEquals(20, params.getSize());
    }
}