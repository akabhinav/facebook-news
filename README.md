# Facebook News Feed System

A high-performance, scalable news feed system built with Java 21 and Clean Architecture principles, designed to handle massive traffic similar to Facebook.

## 📚 Documentation

- **[ARCHITECTURE.md](ARCHITECTURE.md)** - Detailed architecture diagrams and data flow
- **[DIAGRAMS.md](DIAGRAMS.md)** - Visual Mermaid diagrams (renders in GitHub/IDEs)

## Architecture Overview

This project follows **Clean Architecture** with clear separation of concerns:

```
src/main/java/com/facebook/newsfeed/
├── domain/              # Enterprise Business Rules
│   ├── entity/          # Domain entities (User, Post, Comment, Like)
│   └── repository/      # Repository interfaces (ports)
├── application/         # Application Business Rules
│   └── usecase/         # Use cases (CreatePost, GetNewsFeed, etc.)
├── infrastructure/      # Frameworks & Drivers
│   ├── persistence/     # Database implementation (JPA, adapters)
│   ├── cache/           # Redis caching implementation
│   └── config/          # Configuration classes
└── presentation/        # Interface Adapters
    └── api/             # REST API controllers and DTOs
```

### Layer Responsibilities

1. **Domain Layer** - Pure business logic, no framework dependencies
   - Entities with business rules
   - Repository interfaces (dependency inversion)

2. **Application Layer** - Use cases orchestrating business logic
   - CreatePostUseCase, GetNewsFeedUseCase, LikePostUseCase, etc.

3. **Infrastructure Layer** - External concerns
   - JPA entities and repositories
   - Redis caching
   - Database configurations

4. **Presentation Layer** - API endpoints
   - REST controllers
   - DTOs for request/response
   - Rate limiting

## Key Features

### High-Performance Design

- **Caching Strategy**: Redis-based caching with 5-minute TTL for feeds
- **Rate Limiting**: 100 requests per minute per user using Bucket4j
- **Connection Pooling**: HikariCP with optimized pool sizes
- **Batch Processing**: Hibernate batch insert/update optimization
- **Async Processing**: Configurable thread pool for async operations
- **Database Indexing**: Strategic indexes on frequently queried columns

### Scalability Features

1. **Horizontal Scaling**: Stateless API design
2. **Cache Layer**: Reduces database load significantly
3. **Pagination**: Efficient feed pagination to handle large datasets
4. **Optimized Queries**: Fetch friends' posts in single query
5. **Virtual Threads**: Java 21 ready for virtual threads (can be enabled)

## Technology Stack

- **Java 21** - Latest LTS with modern features (records, pattern matching)
- **Spring Boot 3.2** - Framework
- **PostgreSQL** - Primary database
- **Redis** - Caching layer
- **Hibernate/JPA** - ORM
- **Bucket4j** - Rate limiting
- **Maven** - Build tool

## Database Schema

### Tables

- **users**: User information
- **posts**: User posts with like/comment counts
- **comments**: Comments on posts
- **likes**: Post likes (unique constraint on post+user)
- **friendships**: Bidirectional friend relationships

### Key Indexes

```sql
-- Posts: Critical for feed generation
CREATE INDEX idx_user_created ON posts(userId, createdAt);
CREATE INDEX idx_created_at ON posts(createdAt);

-- Friendships: For friend lookups
CREATE INDEX idx_user_friend ON friendships(userId, friendId);

-- Likes: For like checks
CREATE INDEX idx_post_user ON likes(postId, userId);
```

## API Endpoints

### Posts

```bash
# Create a post
POST /api/posts
{
  "userId": 1,
  "content": "Hello World!",
  "mediaUrl": "https://example.com/image.jpg"
}

# Like a post
POST /api/posts/{postId}/likes?userId={userId}

# Unlike a post
DELETE /api/posts/{postId}/likes?userId={userId}

# Add comment
POST /api/posts/{postId}/comments
{
  "userId": 1,
  "content": "Great post!"
}
```

### News Feed

```bash
# Get user's news feed (paginated)
GET /api/feed/{userId}?page=0&size=20

Response:
{
  "posts": [...],
  "page": 0,
  "size": 20,
  "hasMore": true
}
```

### Friendships

```bash
# Add friend
POST /api/friendships?userId={userId}&friendId={friendId}
```

## Setup and Installation

### Prerequisites

- Java 21
- Docker and Docker Compose
- Maven 3.8+

### Quick Start

1. **Start Database and Redis**

```bash
docker-compose up -d
```

2. **Build the Project**

```bash
mvn clean install
```

3. **Run the Application**

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Configuration

Edit `src/main/resources/application.properties` for:
- Database connection
- Redis connection
- Thread pool sizes
- Connection pool settings

### Profiles

- **dev**: Development profile with debug logging
- **prod**: Production profile with optimized settings

```bash
# Run with production profile
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## Performance Tuning

### For High Traffic

1. **Increase Thread Pool**
```properties
server.tomcat.threads.max=500
```

2. **Increase Connection Pool**
```properties
spring.datasource.hikari.maximum-pool-size=50
```

3. **Adjust Cache TTL**
```java
private static final Duration CACHE_TTL = Duration.ofMinutes(5);
```

4. **Enable Virtual Threads (Java 21)**
```properties
spring.threads.virtual.enabled=true
```

### Monitoring

- Monitor Redis hit/miss ratio
- Track database connection pool usage
- Monitor API latency per endpoint
- Watch rate limit rejections

## Clean Code Principles

1. **Single Responsibility**: Each class has one reason to change
2. **Dependency Inversion**: Domain depends on abstractions
3. **Open/Closed**: Use cases open for extension
4. **Interface Segregation**: Focused repository interfaces
5. **Java 21 Features**: Records for DTOs, modern syntax

## Testing Strategy

### Unit Tests
```bash
mvn test
```

Test coverage includes:
- Use case logic
- Domain entity behavior
- Repository adapters

### Integration Tests
- API endpoint tests
- Database integration tests
- Cache integration tests

## Deployment

### Docker Build

```bash
docker build -t newsfeed:latest .
```

### Kubernetes

The application is designed to be stateless and can be deployed to Kubernetes with:
- Multiple replicas for horizontal scaling
- Redis cluster for distributed caching
- PostgreSQL with replication

## Performance Characteristics

### Expected Throughput

- **Feed Generation**: ~1000 req/sec per instance
- **Post Creation**: ~2000 req/sec per instance
- **Like/Unlike**: ~3000 req/sec per instance

### Latency (p95)

- **Feed Retrieval** (cached): <50ms
- **Feed Retrieval** (uncached): <200ms
- **Post Creation**: <100ms
- **Like/Unlike**: <50ms

## Future Enhancements

1. **Fanout on Write**: Pre-compute feeds for active users
2. **Message Queue**: Async post processing with Kafka
3. **CDN Integration**: Media content delivery
4. **ElasticSearch**: Full-text search on posts
5. **Graph Database**: Friend relationships (Neo4j)
6. **Microservices**: Split into separate services

## Contributing

Follow clean code principles and maintain test coverage above 80%.

## License

MIT License
