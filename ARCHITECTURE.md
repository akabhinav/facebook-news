# Architecture & Data Flow Documentation

## 1. Clean Architecture Layers

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          PRESENTATION LAYER                              │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  REST Controllers          │  DTOs        │  Rate Limiter       │    │
│  │  - PostController          │  - Request   │  - Bucket4j         │    │
│  │  - FeedController          │  - Response  │  100 req/min        │    │
│  │  - LikeController          │              │                     │    │
│  │  - CommentController       │              │                     │    │
│  │  - FriendshipController    │              │                     │    │
│  └────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                         APPLICATION LAYER                                │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │                         Use Cases                               │    │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐         │    │
│  │  │ CreatePost   │  │ GetNewsFeed  │  │  LikePost    │         │    │
│  │  │   UseCase    │  │   UseCase    │  │   UseCase    │         │    │
│  │  └──────────────┘  └──────────────┘  └──────────────┘         │    │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐         │    │
│  │  │ UnlikePost   │  │CreateComment │  │  AddFriend   │         │    │
│  │  │   UseCase    │  │   UseCase    │  │   UseCase    │         │    │
│  │  └──────────────┘  └──────────────┘  └──────────────┘         │    │
│  └────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                           DOMAIN LAYER                                   │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  Domain Entities (Pure Business Logic)                         │    │
│  │  ┌──────┐  ┌──────┐  ┌─────────┐  ┌─────────┐  ┌──────────┐  │    │
│  │  │ User │  │ Post │  │ Comment │  │  Like   │  │Friendship│  │    │
│  │  └──────┘  └──────┘  └─────────┘  └─────────┘  └──────────┘  │    │
│  └────────────────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  Repository Interfaces (Ports - Dependency Inversion)          │    │
│  │  - UserRepository      - PostRepository                        │    │
│  │  - CommentRepository   - LikeRepository                        │    │
│  │  - FriendshipRepository - CacheRepository                      │    │
│  └────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
                                    ▲
                                    │ (implements)
                                    │
┌─────────────────────────────────────────────────────────────────────────┐
│                       INFRASTRUCTURE LAYER                               │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  Persistence                                                    │    │
│  │  ┌──────────────────┐  ┌────────────────────────────────┐     │    │
│  │  │  JPA Entities    │  │  Repository Adapters           │     │    │
│  │  │  - UserEntity    │  │  - UserRepositoryAdapter       │     │    │
│  │  │  - PostEntity    │  │  - PostRepositoryAdapter       │     │    │
│  │  │  - CommentEntity │  │  - CommentRepositoryAdapter    │     │    │
│  │  │  - LikeEntity    │  │  - LikeRepositoryAdapter       │     │    │
│  │  │  - FriendEntity  │  │  - FriendshipRepositoryAdapter │     │    │
│  │  └──────────────────┘  └────────────────────────────────┘     │    │
│  │  ┌──────────────────┐                                          │    │
│  │  │ JPA Repositories │  (Spring Data JPA)                       │    │
│  │  └──────────────────┘                                          │    │
│  └────────────────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  Caching                                                        │    │
│  │  ┌────────────────────────────────────────────────────┐        │    │
│  │  │  RedisCacheRepository (implements CacheRepository) │        │    │
│  │  │  - Redis Template                                  │        │    │
│  │  │  - ObjectMapper (JSON serialization)               │        │    │
│  │  └────────────────────────────────────────────────────┘        │    │
│  └────────────────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  Configuration                                                  │    │
│  │  - RedisConfig  - AsyncConfig  - WebConfig                     │    │
│  └────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                      EXTERNAL SYSTEMS                                    │
│  ┌──────────────────┐              ┌──────────────────┐                │
│  │   PostgreSQL     │              │      Redis       │                │
│  │   (Database)     │              │     (Cache)      │                │
│  │                  │              │                  │                │
│  │  - Users         │              │  Feed Cache      │                │
│  │  - Posts         │              │  TTL: 5 min      │                │
│  │  - Comments      │              │                  │                │
│  │  │  - Likes         │              │                  │                │
│  │  - Friendships   │              │                  │                │
│  └──────────────────┘              └──────────────────┘                │
└─────────────────────────────────────────────────────────────────────────┘
```

## 2. Component Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT                                   │
│                   (Mobile App / Web Browser)                     │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ HTTP/REST
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     API GATEWAY LAYER                            │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  Rate Limiter (Bucket4j)                                  │  │
│  │  - 100 requests/min per user                              │  │
│  │  - Concurrent hash map for user buckets                   │  │
│  │  - Token bucket algorithm                                 │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    REST CONTROLLERS                              │
│  ┌───────────┐  ┌───────────┐  ┌──────────┐  ┌──────────┐     │
│  │   Post    │  │   Feed    │  │   Like   │  │ Comment  │     │
│  │Controller │  │Controller │  │Controller│  │Controller│     │
│  └───────────┘  └───────────┘  └──────────┘  └──────────┘     │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                       USE CASE LAYER                             │
│                                                                   │
│  Business Logic Orchestration                                    │
│  - Coordinate between repositories                               │
│  - Cache invalidation                                            │
│  - Business rules enforcement                                    │
└─────────────────────────────────────────────────────────────────┘
                              │
                 ┌────────────┴────────────┐
                 ▼                         ▼
┌──────────────────────────┐  ┌──────────────────────────┐
│  DATABASE REPOSITORY     │  │   CACHE REPOSITORY       │
│                          │  │                          │
│  ┌────────────────────┐  │  │  ┌────────────────────┐  │
│  │ Repository Adapter │  │  │  │  Redis Cache Repo  │  │
│  │ (Domain → JPA)     │  │  │  │                    │  │
│  └────────────────────┘  │  │  └────────────────────┘  │
│           │              │  │           │              │
│           ▼              │  │           ▼              │
│  ┌────────────────────┐  │  │  ┌────────────────────┐  │
│  │ Spring Data JPA    │  │  │  │  RedisTemplate     │  │
│  └────────────────────┘  │  │  └────────────────────┘  │
└──────────────────────────┘  └──────────────────────────┘
           │                              │
           ▼                              ▼
┌──────────────────────┐      ┌──────────────────────┐
│    PostgreSQL        │      │       Redis          │
│                      │      │                      │
│  Connection Pool:    │      │  Connection Pool:    │
│  - Max: 20           │      │  - Max: 20           │
│  - Min: 5            │      │  - Idle: 10          │
│  - Timeout: 20s      │      │  - Timeout: 60s      │
└──────────────────────┘      └──────────────────────┘
```

## 3. Data Flow: Create Post

```
┌────────┐
│ Client │
└────┬───┘
     │ POST /api/posts
     │ {userId: 1, content: "Hello", mediaUrl: "..."}
     │
     ▼
┌─────────────────┐
│ Rate Limiter    │ Check: User has tokens? (100/min)
└────┬────────────┘
     │ ✓ Allowed
     ▼
┌─────────────────┐
│ PostController  │ Validate request (Jakarta Validation)
└────┬────────────┘
     │ Valid
     ▼
┌──────────────────────┐
│ CreatePostUseCase    │
└────┬─────────────────┘
     │ 1. Create Post domain entity
     │
     ▼
┌──────────────────────┐
│ PostRepository       │ Save post
│ (Adapter)            │
└────┬─────────────────┘
     │ 2. Convert to PostEntity
     ▼
┌──────────────────────┐
│ JpaPostRepository    │ INSERT INTO posts
└────┬─────────────────┘
     │
     ▼
┌──────────────────────┐
│   PostgreSQL         │ Post stored with ID
└────┬─────────────────┘
     │ 3. Return saved post
     ▼
┌──────────────────────┐
│ CreatePostUseCase    │ Invalidate cache
└────┬─────────────────┘
     │ 4. Delete cache key "feed:{userId}"
     ▼
┌──────────────────────┐
│ CacheRepository      │ DELETE feed:1
└────┬─────────────────┘
     │
     ▼
┌──────────────────────┐
│      Redis           │ Cache invalidated
└────┬─────────────────┘
     │ 5. Return PostResponse
     ▼
┌─────────────────┐
│ Client          │ 201 Created + PostResponse
└─────────────────┘
```

## 4. Data Flow: Get News Feed (Most Complex)

```
┌────────┐
│ Client │
└────┬───┘
     │ GET /api/feed/1?page=0&size=20
     │
     ▼
┌─────────────────┐
│ Rate Limiter    │ Check rate limit
└────┬────────────┘
     │ ✓ Allowed
     ▼
┌─────────────────┐
│ FeedController  │ Validate params (page, size)
└────┬────────────┘
     │
     ▼
┌───────────────────────┐
│ GetNewsFeedUseCase    │
└────┬──────────────────┘
     │ 1. Check cache first
     │    Key: "feed:1:0:20"
     ▼
┌──────────────────────┐
│ CacheRepository      │ GET feed:1:0:20
└────┬─────────────────┘
     │
     ▼
┌──────────────────────┐
│      Redis           │
└────┬─────────────────┘
     │
     ├─── CACHE HIT ────────────────────────┐
     │                                        │
     │                                        ▼
     │                              ┌──────────────────┐
     │                              │ Return cached    │
     │                              │ feed (fast!)     │
     │                              └──────────────────┘
     │
     └─── CACHE MISS ──────────────┐
                                    │
                                    ▼
                          ┌──────────────────────┐
                          │ GetNewsFeedUseCase   │
                          └────┬─────────────────┘
                               │ 2. Get friend IDs
                               ▼
                          ┌──────────────────────┐
                          │ FriendshipRepository │
                          └────┬─────────────────┘
                               │ SELECT friend_id FROM friendships
                               │ WHERE user_id = 1
                               ▼
                          ┌──────────────────────┐
                          │   PostgreSQL         │
                          └────┬─────────────────┘
                               │ Returns: [2, 3, 5, 8, 13, ...]
                               │
                               ▼
                          ┌──────────────────────┐
                          │ GetNewsFeedUseCase   │
                          └────┬─────────────────┘
                               │ 3. Add user's own ID
                               │    userIds = [1, 2, 3, 5, 8, 13, ...]
                               │
                               ▼
                          ┌──────────────────────┐
                          │ PostRepository       │
                          └────┬─────────────────┘
                               │ 4. Fetch posts from all friends + self
                               │
                               ▼
                          ┌──────────────────────┐
                          │ JpaPostRepository    │
                          └────┬─────────────────┘
                               │ SELECT * FROM posts
                               │ WHERE user_id IN (1,2,3,5,8,13,...)
                               │ ORDER BY created_at DESC
                               │ LIMIT 20 OFFSET 0
                               │
                               ▼
                          ┌──────────────────────┐
                          │   PostgreSQL         │ Uses INDEX:
                          └────┬─────────────────┘ idx_user_created
                               │ Returns 20 posts  idx_created_at
                               │
                               ▼
                          ┌──────────────────────┐
                          │ GetNewsFeedUseCase   │
                          └────┬─────────────────┘
                               │ 5. Cache the result
                               │    TTL = 5 minutes
                               ▼
                          ┌──────────────────────┐
                          │ CacheRepository      │
                          └────┬─────────────────┘
                               │ SET feed:1:0:20 = posts
                               │ EXPIRE 300
                               ▼
                          ┌──────────────────────┐
                          │      Redis           │
                          └────┬─────────────────┘
                               │ Cached for next request
                               │
                               ▼
                          ┌──────────────────────┐
                          │ GetNewsFeedUseCase   │
                          └────┬─────────────────┘
                               │ 6. Return posts
                               ▼
                          ┌─────────────────┐
                          │ FeedController  │
                          └────┬────────────┘
                               │ 7. Convert to DTOs
                               │    Map to PostResponse
                               │    Create FeedResponse
                               ▼
                          ┌─────────────────┐
                          │ Client          │ 200 OK + FeedResponse
                          └─────────────────┘
                               {
                                 posts: [...],
                                 page: 0,
                                 size: 20,
                                 hasMore: true
                               }
```

## 5. Data Flow: Like Post

```
┌────────┐
│ Client │
└────┬───┘
     │ POST /api/posts/42/likes?userId=1
     │
     ▼
┌─────────────────┐
│ Rate Limiter    │
└────┬────────────┘
     │ ✓ Allowed
     ▼
┌─────────────────┐
│ LikeController  │
└────┬────────────┘
     │
     ▼
┌──────────────────────┐
│ LikePostUseCase      │
└────┬─────────────────┘
     │ 1. Check if already liked
     ▼
┌──────────────────────┐
│ LikeRepository       │ Check existence
└────┬─────────────────┘
     │
     ▼
┌──────────────────────┐
│ JpaLikeRepository    │ SELECT * FROM likes
└────┬─────────────────┘ WHERE post_id=42 AND user_id=1
     │
     ▼
┌──────────────────────┐
│   PostgreSQL         │
└────┬─────────────────┘
     │
     ├─── ALREADY LIKED ───────────────┐
     │                                  │
     │                                  ▼
     │                        ┌──────────────────┐
     │                        │ Return early     │
     │                        │ (idempotent)     │
     │                        └──────────────────┘
     │
     └─── NOT LIKED ─────────┐
                             │
                             ▼
                    ┌──────────────────────┐
                    │ LikePostUseCase      │
                    └────┬─────────────────┘
                         │ 2. Create Like
                         ▼
                    ┌──────────────────────┐
                    │ LikeRepository       │
                    └────┬─────────────────┘
                         │ INSERT INTO likes
                         ▼
                    ┌──────────────────────┐
                    │   PostgreSQL         │
                    └────┬─────────────────┘
                         │ Like created
                         │
                         ▼
                    ┌──────────────────────┐
                    │ LikePostUseCase      │
                    └────┬─────────────────┘
                         │ 3. Increment post like count
                         ▼
                    ┌──────────────────────┐
                    │ PostRepository       │ Find post
                    └────┬─────────────────┘
                         │
                         ▼
                    ┌──────────────────────┐
                    │   PostgreSQL         │ SELECT * FROM posts WHERE id=42
                    └────┬─────────────────┘
                         │ Post found
                         ▼
                    ┌──────────────────────┐
                    │ Post Entity          │ post.incrementLikeCount()
                    └────┬─────────────────┘
                         │ like_count = 156 → 157
                         ▼
                    ┌──────────────────────┐
                    │ PostRepository       │ Save post
                    └────┬─────────────────┘
                         │ UPDATE posts SET like_count=157
                         ▼
                    ┌──────────────────────┐
                    │   PostgreSQL         │
                    └────┬─────────────────┘
                         │
                         ▼
                    ┌──────────────────────┐
                    │ LikePostUseCase      │
                    └────┬─────────────────┘
                         │ 4. Invalidate all feed caches
                         ▼
                    ┌──────────────────────┐
                    │ CacheRepository      │ DELETE feed:*
                    └────┬─────────────────┘
                         │
                         ▼
                    ┌──────────────────────┐
                    │      Redis           │ All feed caches cleared
                    └────┬─────────────────┘
                         │
                         ▼
                    ┌─────────────────┐
                    │ Client          │ 200 OK
                    └─────────────────┘
```

## 6. Database Schema & Relationships

```
┌─────────────────────────────────────────────────────────────────┐
│                      DATABASE SCHEMA                             │
└─────────────────────────────────────────────────────────────────┘

┌──────────────────┐
│      USERS       │
├──────────────────┤
│ id (PK)          │────┐
│ username (UNIQUE)│    │
│ email (UNIQUE)   │    │
│ created_at       │    │
└──────────────────┘    │
                        │
         ┌──────────────┴───────────────┬──────────────────┐
         │                              │                  │
         │                              │                  │
         ▼                              ▼                  ▼
┌──────────────────┐         ┌──────────────────┐  ┌─────────────────┐
│      POSTS       │         │    FRIENDSHIPS   │  │    COMMENTS     │
├──────────────────┤         ├──────────────────┤  ├─────────────────┤
│ id (PK)          │────┐    │ id (PK)          │  │ id (PK)         │
│ user_id (FK)     │    │    │ user_id (FK)     │  │ post_id (FK)────┼──┐
│ content          │    │    │ friend_id (FK)   │  │ user_id (FK)    │  │
│ media_url        │    │    │ created_at       │  │ content         │  │
│ created_at       │    │    └──────────────────┘  │ created_at      │  │
│ updated_at       │    │    UNIQUE(user_id,       └─────────────────┘  │
│ like_count       │    │           friend_id)                           │
│ comment_count    │    │                                                │
└──────────────────┘    │    Indexes:                                    │
                        │    - idx_user_friend(user_id, friend_id)       │
Indexes:                │                                                │
- idx_user_created      │                                                │
  (user_id, created_at) │                                                │
- idx_created_at        │                                                │
  (created_at)          │                                                │
                        │                                                │
                        │                                                │
                        ▼                                                │
                 ┌──────────────────┐                                   │
                 │      LIKES       │◄──────────────────────────────────┘
                 ├──────────────────┤
                 │ id (PK)          │
                 │ post_id (FK)     │
                 │ user_id (FK)     │
                 │ created_at       │
                 └──────────────────┘
                 UNIQUE(post_id, user_id)

                 Indexes:
                 - idx_post_user(post_id, user_id)
                 - idx_post(post_id)


RELATIONSHIPS:
- Users 1→N Posts         (One user has many posts)
- Users N→N Users         (Friendships - bidirectional)
- Posts 1→N Comments      (One post has many comments)
- Posts 1→N Likes         (One post has many likes)
- Users 1→N Comments      (One user makes many comments)
- Users 1→N Likes         (One user gives many likes)
```

## 7. Caching Strategy

```
┌─────────────────────────────────────────────────────────────────┐
│                      CACHING STRATEGY                            │
└─────────────────────────────────────────────────────────────────┘

CACHE KEYS:
-----------
feed:{userId}:{page}:{size}     → List of Post objects
TTL: 5 minutes

CACHE OPERATIONS:
-----------------

1. READ (Cache-Aside Pattern)
   ┌────────────────┐
   │ Check Cache    │
   └────┬───────────┘
        │
   ┌────▼──────────┐
   │ Hit? │
   └────┬─────┬────┘
        │ YES │ NO
        ▼     ▼
   ┌────────┐ ┌──────────────┐
   │ Return │ │ Query DB     │
   │ Cached │ │ Cache Result │
   │ Data   │ │ Return Data  │
   └────────┘ └──────────────┘

2. WRITE (Cache Invalidation)

   When POST created:
   DELETE feed:{post.userId}

   When LIKE added:
   DELETE feed:*  (invalidate all feeds)

   When COMMENT added:
   DELETE feed:*  (invalidate all feeds)

   When FRIEND added:
   DELETE feed:{userId}*
   DELETE feed:{friendId}*

CACHE PERFORMANCE:
------------------
Hit Ratio Target: > 80%
Cache Miss Latency: ~200ms (DB query)
Cache Hit Latency: ~10ms (Redis)

CACHE SIZE ESTIMATION:
----------------------
Average Feed: 20 posts × 1KB = 20KB
Users with cached feeds: 1M
Total cache size: 20GB (manageable)

EVICTION POLICY:
----------------
TTL-based: 5 minutes
LRU for memory overflow
```

## 8. Rate Limiting Strategy

```
┌─────────────────────────────────────────────────────────────────┐
│                    RATE LIMITING (Bucket4j)                      │
└─────────────────────────────────────────────────────────────────┘

ALGORITHM: Token Bucket
-----------------------

Each User Bucket:
┌──────────────────────────┐
│  Capacity: 100 tokens    │
│  Refill: 100/minute      │
│  Refill interval: 1 min  │
└──────────────────────────┘

TOKEN CONSUMPTION:
------------------
API Request → Consume 1 token

If tokens available:
  ✓ Process request
  Remaining tokens decremented

If no tokens:
  ✗ Return HTTP 429 Too Many Requests
  { "error": "Too many requests" }

STORAGE:
--------
ConcurrentHashMap<String, Bucket>
Key: User ID or IP address

Example:
  User 1 → Bucket[100 tokens, refills at 100/min]
  User 2 → Bucket[100 tokens, refills at 100/min]

FLOW:
-----
Request → Rate Limit Filter
              │
              ▼
         Get/Create Bucket for user
              │
              ▼
         bucket.tryConsume(1)?
              │
         ┌────┴────┐
         │ YES │ NO │
         ▼         ▼
    Continue   Return 429
    Request    (Too Many)
```

## 9. High Traffic Handling

```
┌─────────────────────────────────────────────────────────────────┐
│              HIGH TRAFFIC OPTIMIZATION STRATEGIES                │
└─────────────────────────────────────────────────────────────────┘

1. CONNECTION POOLING (HikariCP)
   ┌────────────────────────────────┐
   │ Database Connection Pool       │
   │ ┌────┐┌────┐┌────┐┌────┐      │
   │ │Conn││Conn││Conn││Conn│ ...  │
   │ └────┘└────┘└────┘└────┘      │
   │ Max: 20, Min: 5                │
   │ Timeout: 20s                   │
   └────────────────────────────────┘

   Benefits:
   - Reuse connections
   - Avoid connection overhead
   - Handle 1000s req/sec

2. BATCH PROCESSING
   Instead of:
     INSERT INTO posts VALUES (...)  -- 100 times

   Use:
     BEGIN;
     INSERT INTO posts VALUES (...), (...), (...), ...;
     COMMIT;

   Hibernate batch_size = 20

3. ASYNC PROCESSING
   ┌────────────────────────────────┐
   │ Thread Pool (50 max threads)   │
   │ ┌──────┐┌──────┐┌──────┐      │
   │ │Thread││Thread││Thread│ ...   │
   │ └──────┘└──────┘└──────┘      │
   └────────────────────────────────┘

   Non-blocking operations:
   - Cache warming
   - Analytics
   - Notifications

4. DATABASE INDEXES
   Without Index:
   SELECT * FROM posts WHERE user_id = 1
   → Full table scan: O(n)

   With Index (idx_user_created):
   SELECT * FROM posts WHERE user_id = 1
   → Index seek: O(log n)

   10M posts: 10,000x faster!

5. HORIZONTAL SCALING
   ┌─────────┐  ┌─────────┐  ┌─────────┐
   │ App     │  │ App     │  │ App     │
   │ Server 1│  │ Server 2│  │ Server 3│
   └────┬────┘  └────┬────┘  └────┬────┘
        │            │            │
        └────────────┼────────────┘
                     │
              ┌──────▼──────┐
              │Load Balancer│
              └─────────────┘

   Stateless design allows infinite scaling

6. READ REPLICAS
   ┌──────────────┐
   │ Master DB    │ (Writes)
   │ (PostgreSQL) │
   └──────┬───────┘
          │ Replication
    ┌─────┼─────┬────────┐
    ▼     ▼     ▼        ▼
   [R1]  [R2]  [R3]    [R4]  (Reads)

   Distribute feed queries across replicas
```

## 10. Request Flow Summary

```
┌─────────────────────────────────────────────────────────────────┐
│               COMPLETE REQUEST FLOW                              │
└─────────────────────────────────────────────────────────────────┘

User Action: Get News Feed
═══════════════════════════

1. HTTP Request
   GET /api/feed/123?page=0&size=20
   Header: X-User-Id: 123

2. Servlet Filter (Rate Limit)
   ├─ Get bucket for user 123
   ├─ Try consume 1 token
   └─ Tokens available? → Continue

3. Controller Layer
   ├─ FeedController.getNewsFeed()
   ├─ Validate: userId, page, size
   └─ Call use case

4. Use Case Layer
   ├─ GetNewsFeedUseCase.execute(123, 0, 20)
   ├─ Check cache: feed:123:0:20
   │
   ├─ Cache Miss:
   │  ├─ Get friends: [5, 8, 13, 21, 34]
   │  ├─ Add self: [123, 5, 8, 13, 21, 34]
   │  ├─ Query posts from all
   │  ├─ Cache result (TTL: 5min)
   │  └─ Return posts
   │
   └─ Cache Hit:
      └─ Return cached posts

5. Repository Layer
   ├─ FriendshipRepository → PostgreSQL
   ├─ PostRepository → PostgreSQL (with indexes)
   └─ CacheRepository → Redis

6. Database Query (if cache miss)
   SELECT p.* FROM posts p
   WHERE p.user_id IN (123, 5, 8, 13, 21, 34)
   ORDER BY p.created_at DESC
   LIMIT 20 OFFSET 0

   Uses Index: idx_user_created (user_id, created_at)

7. Response Mapping
   ├─ Post → PostResponse (DTO)
   ├─ Create FeedResponse
   └─ JSON serialization

8. HTTP Response
   200 OK
   {
     "posts": [...],
     "page": 0,
     "size": 20,
     "hasMore": true
   }

═══════════════════════════
Total Latency:
- Cache Hit: 10-50ms
- Cache Miss: 100-200ms
═══════════════════════════
```

This architecture supports:
- **10,000+ requests/second** per instance
- **Sub-100ms latency** for cached requests
- **Horizontal scaling** to handle millions of users
- **Clean separation** of concerns
- **Easy testing** and maintenance
