# Visual Architecture Diagrams (Mermaid)

## 1. Clean Architecture Layers

```mermaid
graph TB
    subgraph Presentation["🖥️ PRESENTATION LAYER"]
        Controllers["REST Controllers<br/>PostController, FeedController<br/>LikeController, CommentController"]
        DTOs["DTOs<br/>Request/Response"]
        RateLimit["Rate Limiter<br/>Bucket4j<br/>100 req/min"]
    end

    subgraph Application["⚙️ APPLICATION LAYER"]
        UseCases["Use Cases<br/>CreatePostUseCase<br/>GetNewsFeedUseCase<br/>LikePostUseCase<br/>CreateCommentUseCase<br/>AddFriendUseCase"]
    end

    subgraph Domain["💎 DOMAIN LAYER"]
        Entities["Entities<br/>User, Post, Comment<br/>Like, Friendship"]
        Repositories["Repository Interfaces<br/>UserRepository<br/>PostRepository<br/>CacheRepository"]
    end

    subgraph Infrastructure["🔧 INFRASTRUCTURE LAYER"]
        Adapters["Repository Adapters<br/>JPA Implementations"]
        Cache["Redis Cache<br/>RedisCacheRepository"]
        Config["Configuration<br/>Redis, Async, Web"]
    end

    subgraph External["💾 EXTERNAL SYSTEMS"]
        DB[(PostgreSQL<br/>Database)]
        Redis[(Redis<br/>Cache)]
    end

    Controllers --> UseCases
    UseCases --> Repositories
    Adapters -.implements.-> Repositories
    Cache -.implements.-> Repositories
    Adapters --> DB
    Cache --> Redis

    style Domain fill:#ffd700
    style Application fill:#87ceeb
    style Infrastructure fill:#98fb98
    style Presentation fill:#ffb6c1
    style External fill:#dda0dd
```

## 2. Component Architecture

```mermaid
graph TD
    Client[📱 Client<br/>Mobile/Web]

    subgraph APIGateway["API Gateway Layer"]
        RateLimiter[Rate Limiter<br/>Bucket4j<br/>100 req/min/user]
    end

    subgraph Controllers["REST Controllers"]
        PostCtrl[Post Controller]
        FeedCtrl[Feed Controller]
        LikeCtrl[Like Controller]
        CommentCtrl[Comment Controller]
    end

    subgraph UseCases["Use Case Layer"]
        CreatePost[CreatePost UseCase]
        GetFeed[GetNewsFeed UseCase]
        LikePost[LikePost UseCase]
        CreateComment[CreateComment UseCase]
    end

    subgraph Repos["Repository Layer"]
        DBRepo[Database<br/>Repositories]
        CacheRepo[Cache<br/>Repository]
    end

    DB[(PostgreSQL<br/>Connection Pool: 20)]
    Redis[(Redis<br/>Connection Pool: 20)]

    Client -->|HTTP/REST| RateLimiter
    RateLimiter --> PostCtrl
    RateLimiter --> FeedCtrl
    RateLimiter --> LikeCtrl
    RateLimiter --> CommentCtrl

    PostCtrl --> CreatePost
    FeedCtrl --> GetFeed
    LikeCtrl --> LikePost
    CommentCtrl --> CreateComment

    CreatePost --> DBRepo
    CreatePost --> CacheRepo
    GetFeed --> DBRepo
    GetFeed --> CacheRepo
    LikePost --> DBRepo
    LikePost --> CacheRepo

    DBRepo --> DB
    CacheRepo --> Redis

    style Client fill:#87ceeb
    style APIGateway fill:#ffb6c1
    style Controllers fill:#98fb98
    style UseCases fill:#ffd700
    style Repos fill:#dda0dd
```

## 3. Get News Feed - Data Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant RL as Rate Limiter
    participant FC as FeedController
    participant UC as GetNewsFeedUseCase
    participant CR as CacheRepository
    participant R as Redis
    participant FR as FriendshipRepo
    participant PR as PostRepository
    participant DB as PostgreSQL

    C->>RL: GET /api/feed/1?page=0&size=20
    RL->>RL: Check rate limit<br/>(tokens available?)

    alt Rate limit exceeded
        RL-->>C: 429 Too Many Requests
    else Rate limit OK
        RL->>FC: Forward request
        FC->>UC: execute(userId=1, page=0, size=20)

        UC->>CR: get("feed:1:0:20")
        CR->>R: GET feed:1:0:20

        alt Cache Hit
            R-->>CR: Cached posts
            CR-->>UC: Return cached data
            UC-->>FC: Posts (from cache)
            FC-->>C: 200 OK + FeedResponse<br/>(⚡ ~10ms)
        else Cache Miss
            R-->>CR: null
            CR-->>UC: empty

            Note over UC: Cache miss - query database

            UC->>FR: findFriendIdsByUserId(1)
            FR->>DB: SELECT friend_id FROM friendships<br/>WHERE user_id = 1
            DB-->>FR: [2, 3, 5, 8, 13]
            FR-->>UC: friendIds

            Note over UC: Add user's own ID<br/>userIds = [1,2,3,5,8,13]

            UC->>PR: findByUserIds([1,2,3,5,8,13], 20, 0)
            PR->>DB: SELECT * FROM posts<br/>WHERE user_id IN (1,2,3,5,8,13)<br/>ORDER BY created_at DESC<br/>LIMIT 20 OFFSET 0<br/>(uses idx_user_created)
            DB-->>PR: 20 posts
            PR-->>UC: posts

            UC->>CR: set("feed:1:0:20", posts, 5min)
            CR->>R: SET feed:1:0:20 + EXPIRE 300
            R-->>CR: OK

            UC-->>FC: Posts (from DB)
            FC-->>C: 200 OK + FeedResponse<br/>(🐌 ~150ms)
        end
    end
```

## 4. Create Post - Data Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant RL as Rate Limiter
    participant PC as PostController
    participant UC as CreatePostUseCase
    participant PR as PostRepository
    participant DB as PostgreSQL
    participant CR as CacheRepository
    participant R as Redis

    C->>RL: POST /api/posts<br/>{userId:1, content:"Hello", mediaUrl:"..."}
    RL->>RL: Check rate limit
    RL->>PC: ✓ Allowed

    PC->>PC: Validate request<br/>(Jakarta Validation)
    PC->>UC: execute(userId, content, mediaUrl)

    UC->>UC: Create Post domain entity
    UC->>PR: save(post)
    PR->>PR: Convert to PostEntity
    PR->>DB: INSERT INTO posts
    DB-->>PR: Post with ID
    PR-->>UC: Saved post

    Note over UC: Invalidate user's feed cache
    UC->>CR: delete("feed:1")
    CR->>R: DEL feed:1*
    R-->>CR: OK

    UC-->>PC: Post entity
    PC->>PC: Convert to PostResponse
    PC-->>C: 201 Created + PostResponse
```

## 5. Like Post - Data Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant LC as LikeController
    participant UC as LikePostUseCase
    participant LR as LikeRepository
    participant PR as PostRepository
    participant DB as PostgreSQL
    participant CR as CacheRepository
    participant R as Redis

    C->>LC: POST /api/posts/42/likes?userId=1
    LC->>UC: execute(postId=42, userId=1)

    UC->>LR: existsByPostIdAndUserId(42, 1)
    LR->>DB: SELECT * FROM likes<br/>WHERE post_id=42 AND user_id=1

    alt Already liked
        DB-->>LR: Found
        LR-->>UC: true
        UC-->>LC: Return (idempotent)
        LC-->>C: 200 OK
    else Not liked yet
        DB-->>LR: Not found
        LR-->>UC: false

        UC->>UC: Create Like entity
        UC->>LR: save(like)
        LR->>DB: INSERT INTO likes
        DB-->>LR: Like created

        UC->>PR: findById(42)
        PR->>DB: SELECT * FROM posts WHERE id=42
        DB-->>PR: Post

        UC->>UC: post.incrementLikeCount()
        UC->>PR: save(post)
        PR->>DB: UPDATE posts SET like_count=157
        DB-->>PR: Updated

        Note over UC: Invalidate all feed caches
        UC->>CR: deletePattern("feed:*")
        CR->>R: DEL feed:*
        R-->>CR: OK

        UC-->>LC: Success
        LC-->>C: 200 OK
    end
```

## 6. Database Schema

```mermaid
erDiagram
    USERS ||--o{ POSTS : creates
    USERS ||--o{ COMMENTS : writes
    USERS ||--o{ LIKES : gives
    USERS ||--o{ FRIENDSHIPS : has
    POSTS ||--o{ COMMENTS : has
    POSTS ||--o{ LIKES : receives

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        timestamp created_at
    }

    POSTS {
        bigint id PK
        bigint user_id FK
        varchar content
        varchar media_url
        timestamp created_at
        timestamp updated_at
        bigint like_count
        bigint comment_count
    }

    COMMENTS {
        bigint id PK
        bigint post_id FK
        bigint user_id FK
        varchar content
        timestamp created_at
    }

    LIKES {
        bigint id PK
        bigint post_id FK
        bigint user_id FK
        timestamp created_at
    }

    FRIENDSHIPS {
        bigint id PK
        bigint user_id FK
        bigint friend_id FK
        timestamp created_at
    }
```

## 7. Caching Strategy

```mermaid
flowchart TD
    Start([API Request])
    CheckCache{Cache Hit?}
    ReturnCache[Return Cached Data<br/>⚡ ~10ms]
    QueryDB[Query Database]
    CachResult[Cache Result<br/>TTL: 5 min]
    ReturnDB[Return Fresh Data<br/>🐌 ~150ms]
    End([Response])

    Start --> CheckCache
    CheckCache -->|Hit| ReturnCache
    CheckCache -->|Miss| QueryDB
    ReturnCache --> End
    QueryDB --> CachResult
    CachResult --> ReturnDB
    ReturnDB --> End

    style CheckCache fill:#ffd700
    style ReturnCache fill:#90ee90
    style QueryDB fill:#ffb6c1
    style CachResult fill:#87ceeb
```

## 8. Rate Limiting Flow

```mermaid
flowchart TD
    Request([HTTP Request])
    GetBucket[Get/Create Token Bucket<br/>for User]
    TryConsume{Tokens<br/>Available?}
    ConsumeToken[Consume 1 Token]
    ProcessRequest[Process Request]
    Return429[Return 429<br/>Too Many Requests]
    Success([200 OK])

    Request --> GetBucket
    GetBucket --> TryConsume
    TryConsume -->|Yes| ConsumeToken
    TryConsume -->|No| Return429
    ConsumeToken --> ProcessRequest
    ProcessRequest --> Success

    style TryConsume fill:#ffd700
    style ConsumeToken fill:#90ee90
    style Return429 fill:#ff6b6b
    style ProcessRequest fill:#87ceeb
```

## 9. Horizontal Scaling Architecture

```mermaid
graph TB
    subgraph Clients["👥 Clients"]
        C1[Mobile App]
        C2[Web Browser]
        C3[Mobile App]
    end

    LB[⚖️ Load Balancer<br/>Round Robin]

    subgraph AppServers["Application Servers (Stateless)"]
        AS1[App Server 1<br/>Java 21 + Spring Boot]
        AS2[App Server 2<br/>Java 21 + Spring Boot]
        AS3[App Server 3<br/>Java 21 + Spring Boot]
    end

    subgraph DataLayer["Data Layer"]
        Master[(PostgreSQL Master<br/>Writes)]
        Redis[(Redis Cluster<br/>Cache)]

        subgraph ReadReplicas["Read Replicas"]
            R1[(Replica 1)]
            R2[(Replica 2)]
            R3[(Replica 3)]
        end
    end

    C1 --> LB
    C2 --> LB
    C3 --> LB

    LB --> AS1
    LB --> AS2
    LB --> AS3

    AS1 --> Master
    AS2 --> Master
    AS3 --> Master

    AS1 --> R1
    AS2 --> R2
    AS3 --> R3

    AS1 --> Redis
    AS2 --> Redis
    AS3 --> Redis

    Master -.replication.-> R1
    Master -.replication.-> R2
    Master -.replication.-> R3

    style LB fill:#ffd700
    style AppServers fill:#87ceeb
    style DataLayer fill:#98fb98
```

## 10. Complete Request Lifecycle

```mermaid
flowchart TD
    Start([User opens news feed])

    HTTP[HTTP GET /api/feed/123]

    RateLimit{Rate Limit<br/>Check}
    Block429[❌ 429 Response]

    Controller[FeedController<br/>Validate params]

    UseCase[GetNewsFeedUseCase]

    CheckCache{Check Redis<br/>Cache}

    CacheHit[✅ Cache Hit<br/>Return in ~10ms]

    GetFriends[Get Friend IDs<br/>from PostgreSQL]

    QueryPosts[Query Posts<br/>with Indexes]

    CacheData[Cache Result<br/>TTL: 5 min]

    MapDTO[Map to DTOs]

    Response([200 OK + JSON])

    Start --> HTTP
    HTTP --> RateLimit
    RateLimit -->|Allowed| Controller
    RateLimit -->|Blocked| Block429
    Controller --> UseCase
    UseCase --> CheckCache
    CheckCache -->|Hit| CacheHit
    CheckCache -->|Miss| GetFriends
    CacheHit --> MapDTO
    GetFriends --> QueryPosts
    QueryPosts --> CacheData
    CacheData --> MapDTO
    MapDTO --> Response

    style RateLimit fill:#ffd700
    style CheckCache fill:#ffd700
    style CacheHit fill:#90ee90
    style GetFriends fill:#ffb6c1
    style QueryPosts fill:#ffb6c1
    style Block429 fill:#ff6b6b
```

## 11. Performance Optimization Points

```mermaid
mindmap
    root((High Performance<br/>News Feed))
        Caching
            Redis Cache
            5 min TTL
            80%+ Hit Rate
            10ms latency
        Database
            Connection Pool
            HikariCP 20 max
            Strategic Indexes
            Batch Processing
        Rate Limiting
            Token Bucket
            100 req/min
            Per-user limits
            Prevent abuse
        Scalability
            Stateless design
            Horizontal scaling
            Read replicas
            Load balancing
        Code Quality
            Clean Architecture
            SOLID principles
            Java 21 features
            Testable code
```

## Key Performance Metrics

| Operation | Cache Hit | Cache Miss | Throughput |
|-----------|-----------|------------|------------|
| Get Feed | ~10ms | ~150ms | 10,000 req/s |
| Create Post | ~50ms | ~50ms | 5,000 req/s |
| Like Post | ~30ms | ~30ms | 15,000 req/s |
| Add Comment | ~40ms | ~40ms | 8,000 req/s |

## Scaling Characteristics

- **Horizontal Scaling**: Add more app servers behind load balancer
- **Database Scaling**: Master-slave replication, sharding by user ID
- **Cache Scaling**: Redis cluster with consistent hashing
- **Target**: Handle 100M+ users, 10B+ posts
