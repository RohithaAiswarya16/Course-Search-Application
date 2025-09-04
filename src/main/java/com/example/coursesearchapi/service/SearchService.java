package com.example.coursesearchapi.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.GetRequest;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.example.coursesearchapi.document.CourseDocument;
import com.example.coursesearchapi.dto.SearchParams;
import com.example.coursesearchapi.dto.SearchResult;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Search Service
 * Handles Elasticsearch search operations for courses
 */
@Service
public class SearchService {

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    private static final String COURSES_INDEX = "courses";

    /**
     * Main search method with filters, pagination, and sorting
     */
    public SearchResult searchCourses(SearchParams params) {
        try {
            // Build the search request
            SearchRequest.Builder searchBuilder = new SearchRequest.Builder()
                    .index(COURSES_INDEX)
                    .from(params.getPage() * params.getSize())
                    .size(params.getSize());

            // Build query with filters
            Query query = buildSearchQuery(params);
            searchBuilder.query(query);

            // Apply sorting
            applySorting(searchBuilder, params.getSort());

            // Execute search
            SearchResponse<CourseDocument> response = elasticsearchClient.search(
                    searchBuilder.build(), CourseDocument.class
            );

            // Extract results
            List<CourseDocument> courses = response.hits().hits().stream()
                    .map(Hit::source)
                    .collect(Collectors.toList());

            long total = response.hits().total().value();
            int totalPages = (int) Math.ceil((double) total / params.getSize());

            return new SearchResult(total, courses, params.getPage(), params.getSize(), totalPages);

        } catch (Exception e) {
            throw new RuntimeException("Search failed: " + e.getMessage(), e);
        }
    }

    /**
     * Build Elasticsearch query with filters
     */
    private Query buildSearchQuery(SearchParams params) {
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();

        // Full-text search on title and description
        if (params.getQ() != null && !params.getQ().trim().isEmpty()) {
            Query multiMatchQuery = Query.of(q -> q
                    .multiMatch(m -> m
                            .query(params.getQ())
                            .fields("title^2", "description")
                    )
            );
            boolQuery.must(multiMatchQuery);
        }

        // Category filter
        if (params.getCategory() != null) {
            Query categoryQuery = Query.of(q -> q
                    .term(t -> t
                            .field("category")
                            .value(params.getCategory())
                    )
            );
            boolQuery.filter(categoryQuery);
        }

        // Type filter
        if (params.getType() != null) {
            Query typeQuery = Query.of(q -> q
                    .term(t -> t
                            .field("type")
                            .value(params.getType().toUpperCase())
                    )
            );
            boolQuery.filter(typeQuery);
        }

        // Age range filter
        if (params.getMinAge() != null) {
            Query minAgeQuery = Query.of(q -> q
                    .range(r -> r
                            .field("maxAge")
                            .gte(co.elastic.clients.json.JsonData.of(params.getMinAge()))
                    )
            );
            boolQuery.filter(minAgeQuery);
        }

        if (params.getMaxAge() != null) {
            Query maxAgeQuery = Query.of(q -> q
                    .range(r -> r
                            .field("minAge")
                            .lte(co.elastic.clients.json.JsonData.of(params.getMaxAge()))
                    )
            );
            boolQuery.filter(maxAgeQuery);
        }

        // Price range filter
        if (params.getMinPrice() != null) {
            Query minPriceQuery = Query.of(q -> q
                    .range(r -> r
                            .field("price")
                            .gte(co.elastic.clients.json.JsonData.of(params.getMinPrice()))
                    )
            );
            boolQuery.filter(minPriceQuery);
        }

        if (params.getMaxPrice() != null) {
            Query maxPriceQuery = Query.of(q -> q
                    .range(r -> r
                            .field("price")
                            .lte(co.elastic.clients.json.JsonData.of(params.getMaxPrice()))
                    )
            );
            boolQuery.filter(maxPriceQuery);
        }

        // Date filter
        if (params.getStartDate() != null) {
            Query dateQuery = Query.of(q -> q
                    .range(r -> r
                            .field("nextSessionDate")
                            .gte(co.elastic.clients.json.JsonData.of(params.getStartDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                    )
            );
            boolQuery.filter(dateQuery);
        }

        return Query.of(q -> q.bool(boolQuery.build()));
    }

    /**
     * Apply sorting to search request
     */
    private void applySorting(SearchRequest.Builder searchBuilder, String sort) {
        switch (sort != null ? sort : "upcoming") {
            case "upcoming":
            case "dateAsc":
                searchBuilder.sort(s -> s
                        .field(f -> f
                                .field("nextSessionDate")
                                .order(SortOrder.Asc)
                        )
                );
                break;
            case "priceAsc":
                searchBuilder.sort(s -> s
                        .field(f -> f
                                .field("price")
                                .order(SortOrder.Asc)
                        )
                );
                break;
            case "priceDesc":
                searchBuilder.sort(s -> s
                        .field(f -> f
                                .field("price")
                                .order(SortOrder.Desc)
                        )
                );
                break;

                default:
                // Default to upcoming sort
                searchBuilder.sort(s -> s
                        .field(f -> f
                                .field("nextSessionDate")
                                .order(SortOrder.Asc)
                        )
                );
        }
    }

    /**
     * Autocomplete suggestions using prefix query and Jaro-Winkler similarity for typos
     */
    public List<String> getSuggestions(String partialTitle, int maxSuggestions) {
        try {
            List<String> suggestions = new ArrayList<>();

            // First try prefix query on title field
            SearchRequest.Builder searchBuilder = new SearchRequest.Builder()
                    .index(COURSES_INDEX)
                    .size(maxSuggestions * 2); // Get more results for similarity matching

            Query prefixQuery = Query.of(q -> q
                    .prefix(p -> p
                            .field("title")
                            .value(partialTitle.toLowerCase())
                    )
            );

            searchBuilder.query(prefixQuery);

            SearchResponse<CourseDocument> response = elasticsearchClient.search(
                    searchBuilder.build(), CourseDocument.class
            );

            List<String> prefixResults = response.hits().hits().stream()
                    .map(hit -> hit.source().getTitle())
                    .distinct()
                    .collect(Collectors.toList());

            suggestions.addAll(prefixResults);

            // If we don't have enough suggestions, use Jaro-Winkler similarity
            if (suggestions.size() < maxSuggestions) {
                // Get all course titles for similarity matching
                SearchRequest.Builder allTitlesBuilder = new SearchRequest.Builder()
                        .index(COURSES_INDEX)
                        .size(1000); // Get all courses

                SearchResponse<CourseDocument> allResponse = elasticsearchClient.search(
                        allTitlesBuilder.build(), CourseDocument.class
                );

                List<String> allTitles = allResponse.hits().hits().stream()
                        .map(hit -> hit.source().getTitle())
                        .distinct()
                        .collect(Collectors.toList());

                // Calculate Jaro-Winkler similarity for each title
                JaroWinklerSimilarity similarity = new JaroWinklerSimilarity();
                List<Map.Entry<String, Double>> similarityScores = allTitles.stream()
                        .filter(title -> !suggestions.contains(title)) // Exclude already found suggestions
                        .map(title -> {
                            double score = similarity.apply(partialTitle.toLowerCase(), title.toLowerCase());
                            return Map.entry(title, score);
                        })
                        .filter(entry -> entry.getValue() > 0.6) // Lower threshold to 0.6
                        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                        .limit(maxSuggestions - suggestions.size())
                        .collect(Collectors.toList());

                // Add similarity-based suggestions
                similarityScores.forEach(entry -> suggestions.add(entry.getKey()));
            }

            return suggestions.stream()
                    .limit(maxSuggestions)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Suggestion search failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get all unique categories
     */
    public List<String> getCategories() {
        try {
            SearchRequest.Builder searchBuilder = new SearchRequest.Builder()
                    .index(COURSES_INDEX)
                    .size(0);

            // Add aggregation for categories
            searchBuilder.aggregations("categories", a -> a
                    .terms(t -> t
                            .field("category")
                            .size(50)
                    )
            );

            SearchResponse<CourseDocument> response = elasticsearchClient.search(
                    searchBuilder.build(), CourseDocument.class
            );

            return response.aggregations()
                    .get("categories")
                    .sterms()
                    .buckets()
                    .array()
                    .stream()
                    .map(bucket -> bucket.key().stringValue())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            // Fallback to hardcoded categories if aggregation fails
            return List.of("Science", "Math", "Art", "Technology", "History", "Strategy");
        }
    }

    /**
     * Get all course types
     */
    public List<String> getTypes() {
        return List.of("ONE_TIME", "COURSE", "CLUB");
    }

    /**
     * Get course by ID
     */
    public Optional<CourseDocument> getCourseById(String id) {
        try {
            GetRequest getRequest = GetRequest.of(g -> g.index(COURSES_INDEX).id(id));
            GetResponse<CourseDocument> response = elasticsearchClient.get(getRequest, CourseDocument.class);

            if (response.found()) {
                return Optional.of(response.source());
            } else {
                return Optional.empty();
            }
        } catch (Exception e) {
            throw new RuntimeException("Get course failed: " + e.getMessage(), e);
        }
    }
}
