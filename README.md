# Course Search API with Elasticsearch - Spring Boot

A Spring Boot application demonstrating Elasticsearch concepts for course search functionality.

## Overview

This project implements a comprehensive course search API using Spring Boot and Elasticsearch, featuring full-text search, advanced filtering, pagination, sorting, and autocomplete suggestions.

## Features

### Assignment A (Required)
- ✅ Full-text search on course titles and descriptions
- ✅ Multi-filter support (age range, category, type, price range, date)
- ✅ Flexible sorting (upcoming sessions, price ascending/descending)
- ✅ Pagination support
- ✅ RESTful API design

### Assignment B (Bonus)
- ✅ Autocomplete suggestions
- ✅ Fuzzy search with typo tolerance
- ✅ Completion suggester implementation

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- Git

## Quick Start

### 1. Start Elasticsearch

```bash
# Start Elasticsearch using Docker Compose
docker-compose up -d

# Verify Elasticsearch is running
curl http://localhost:9200

# Check cluster health
curl http://localhost:9200/_cluster/health
```

### 2. Build and Run the Application

```bash
# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

### 3. Verify Data Indexing

The application automatically indexes sample course data on startup. Check the logs for:
```
Successfully indexed 55 courses
```

## API Endpoints

### Main Search Endpoint
```
GET /api/search
```

**Parameters:**
- `q` - Search query (searches title and description)
- `minAge` - Minimum age filter
- `maxAge` - Maximum age filter  
- `category` - Course category (exact match)
- `type` - Course type: ONE_TIME, COURSE, or CLUB
- `minPrice` - Minimum price filter
- `maxPrice` - Maximum price filter
- `startDate` - Show courses on or after this date (ISO-8601)
- `sort` - Sort order: upcoming, priceAsc, priceDesc
- `page` - Page number (default: 0)
- `size` - Page size (default: 10, max: 100)

### Autocomplete Suggestions
```
GET /api/search/suggest?q={partial_title}
```

### Filter Options
```
GET /api/search/filters
```

### Get Course by ID
```
GET /api/search/{course_id}
```

### Health Check
```
GET /health
```

## Example API Calls

### Basic Search
```bash
# Search for science courses
curl "http://localhost:8080/api/search?q=science"

# Search with filters
curl "http://localhost:8080/api/search?category=Science&minAge=8&maxAge=12&sort=priceAsc"

# Pagination
curl "http://localhost:8080/api/search?page=1&size=5"
```

### Advanced Filtering
```bash
# Price range filter
curl "http://localhost:8080/api/search?minPrice=50&maxPrice=100"

# Date filter (courses after Feb 20, 2025)
curl "http://localhost:8080/api/search?startDate=2025-02-20T00:00:00"

# Multiple filters combined
curl "http://localhost:8080/api/search?q=art&type=COURSE&minAge=6&maxAge=10&sort=upcoming&page=0&size=10"
```

### Autocomplete & Fuzzy Search
```bash
# Autocomplete suggestions
curl "http://localhost:8080/api/search/suggest?q=din"
curl "http://localhost:8080/api/search/suggest?q=phy"

# Fuzzy search (typos work!)
curl "http://localhost:8080/api/search?q=dinors"  # matches "Dinosaurs"
curl "http://localhost:8080/api/search?q=creativ"  # matches "Creative"
```

### Utility Endpoints
```bash
# Health check
curl "http://localhost:8080/health"

# Get filter options
curl "http://localhost:8080/api/search/filters"

# Get specific course
curl "http://localhost:8080/api/search/course-001"
```

## Expected Response Format

### Search Response
```json
{
  "success": true,
  "data": {
    "total": 25,
    "courses": [
      {
        "id": "course-001",
        "title": "Dinosaurs and Fossils Adventure",
        "description": "Explore the world of dinosaurs...",
        "category": "Science",
        "type": "COURSE",
        "gradeRange": "1st-3rd",
        "minAge": 6,
        "maxAge": 9,
        "price": 75.00,
        "nextSessionDate": "2025-02-15T10:00:00"
      }
    ],
    "page": 0,
    "size": 10,
    "totalPages": 3
  },
  "timestamp": "2025-01-15T12:00:00"
}
```

### Autocomplete Response
```json
{
  "success": true,
  "data": {
    "suggestions": [
      "Dinosaurs and Fossils Adventure",
      "Digital Art Creation",
      "Detective Mathematics"
    ]
  },
  "timestamp": "2025-01-15T12:00:00"
}
```

## Project Structure

```
src/
├── main/
│   ├── java/com/example/coursesearchapi/
│   │   ├── config/
│   │   │   └── ElasticsearchConfig.java     # Elasticsearch client configuration
│   │   ├── controller/
│   │   │   ├── SearchController.java        # REST endpoints
│   │   │   └── HealthController.java        # Health check endpoint
│   │   ├── document/
│   │   │   └── CourseDocument.java          # Elasticsearch document entity
│   │   ├── dto/
│   │   │   ├── SearchParams.java            # Search parameters DTO
│   │   │   ├── SearchResult.java            # Search result DTO
│   │   │   └── ApiResponse.java             # Generic API response wrapper
│   │   ├── repository/
│   │   │   └── CourseRepository.java        # Spring Data Elasticsearch repository
│   │   ├── service/
│   │   │   ├── SearchService.java           # Search business logic
│   │   │   └── DataIndexingService.java     # Data indexing service
│   │   └── CourseSearchApiApplication.java  # Main application class
│   └── resources/
│       ├── sample-courses.json              # Sample course data (55 courses)
│       └── application.yml                  # Application configuration
└── test/
    └── java/com/example/coursesearchapi/
        ├── CourseSearchApiApplicationTests.java
        └── service/
            └── SearchServiceTest.java       # Integration tests
```

## Configuration

### Application Properties (application.yml)
```yaml
elasticsearch:
  host: localhost
  port: 9200

server:
  port: 8080
```

### Maven Dependencies (pom.xml)
Key dependencies include:
- `spring-boot-starter-web` - REST API support
- `spring-data-elasticsearch` - Elasticsearch integration
- `elasticsearch-java` - Official Elasticsearch Java client
- `testcontainers` - Integration testing with Elasticsearch

## Data Model

Each course document contains:
- `id` - Unique identifier
- `title` - Course title (searchable text)
- `description` - Detailed description (searchable text)
- `category` - Course category (keyword)
- `type` - Course type: ONE_TIME, COURSE, or CLUB (keyword)
- `gradeRange` - Target grade range (keyword)
- `minAge`, `maxAge` - Age range (integers)
- `price` - Course price (double)
- `nextSessionDate` - Next session date (date)

## Elasticsearch Mapping

The application automatically creates an index with proper field mappings:
- Text fields use standard analyzer for full-text search
- Keyword fields for exact matching and aggregations
- Numeric fields for range queries
- Date fields for temporal filtering

## Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests with Testcontainers
```bash
mvn verify
```

The integration tests use Testcontainers to spin up a real Elasticsearch instance for testing.

## Development

### Adding New Courses
1. Add course data to `src/main/resources/sample-courses.json`
2. Restart the application to re-index data

### Modifying Search Logic
- Update `SearchService.java` for query modifications
- Modify `SearchParams.java` for new filter parameters
- Update `SearchController.java` for new endpoints

### Custom Analyzers
Modify the index creation in `DataIndexingService.java` to add custom analyzers:

```java
.settings(s -> s
    .analysis(a -> a
        .analyzer("course_analyzer", an -> an
            .custom(c -> c
                .tokenizer("standard")
                .filter("lowercase", "stop")
            )
        )
    )
)
```

## Troubleshooting

### Elasticsearch Connection Issues
1. Verify Elasticsearch is running: `curl http://localhost:9200`
2. Check Docker containers: `docker-compose ps`
3. Review application logs for connection errors

### Data Indexing Issues
1. Check application startup logs
2. Verify JSON file format in `sample-courses.json`
3. Ensure Elasticsearch index exists: `curl http://localhost:9200/courses`

### Search Not Working
1. Verify data was indexed: `curl http://localhost:9200/courses/_count`
2. Test direct Elasticsearch queries: `curl -X GET "http://localhost:9200/courses/_search"`
3. Check application logs for query errors

## Performance Considerations

- Index refresh interval is set to default (1s)
- Bulk indexing is used for initial data load
- Queries use filters instead of queries where possible for better performance
- Pagination limits are enforced (max 100 results per page)

## Security Notes

- This is a development setup with no authentication
- In production, enable Elasticsearch security features
- Add proper input validation and sanitization
- Implement rate limiting for public APIs

## Next Steps

1. Add more sophisticated search features (highlighting, faceted search)
2. Implement caching for frequently accessed data
3. Add monitoring and metrics collection
4. Enhance error handling and logging
5. Add comprehensive integration tests