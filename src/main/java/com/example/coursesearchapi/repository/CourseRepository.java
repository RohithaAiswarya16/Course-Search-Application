package com.example.coursesearchapi.repository;

import com.example.coursesearchapi.document.CourseDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Course Repository Interface
 * Extends ElasticsearchRepository for basic CRUD operations
 */
@Repository
public interface CourseRepository extends ElasticsearchRepository<CourseDocument, String> {
    
    /**
     * Find courses by category
     */
    List<CourseDocument> findByCategory(String category);
    
    /**
     * Find courses by type
     */
    List<CourseDocument> findByType(String type);
    
    /**
     * Find courses within age range
     */
    List<CourseDocument> findByMinAgeLessThanEqualAndMaxAgeGreaterThanEqual(Integer maxAge, Integer minAge);
    
    /**
     * Find courses within price range
     */
    List<CourseDocument> findByPriceBetween(Double minPrice, Double maxPrice);
}