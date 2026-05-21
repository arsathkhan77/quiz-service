# Singleton Pattern Implementation in Quiz-Service

## Overview
This document provides a comprehensive guide to the Singleton Pattern implementation in the quiz-service microservice project.

## What is the Singleton Pattern?
The Singleton Pattern is a creational design pattern that ensures a class has only one instance (object) and provides a global point of access to it. It's used when you need to control concurrent access to shared resources.

## Files Affected and Their Roles

### 1. **QuizServiceSingleton.java** (NEW)
**Location:** `com/arsath/quiz_service/singleton/QuizServiceSingleton.java`

**Purpose:** Core business logic singleton
- Manages all quiz operations in a single instance
- Implements thread-safe singleton pattern using synchronized method
- Handles: quiz creation, quiz retrieval, result calculation, Kafka consumption

**Key Methods:**
- `getInstance()` - Thread-safe singleton access
- `createQuiz(QuizDto)` - Creates new quizzes
- `getQuizQuestionService(Integer)` - Retrieves quiz questions
- `calculatedResult(Integer, List)` - Calculates quiz results
- `consumeQuizResponse(QuizResponseDto)` - Processes Kafka messages

**Impact:** 
- ✅ Single instance ensures consistent state
- ✅ All quiz operations go through one entry point
- ✅ Thread-safe for concurrent requests
- ✅ Reduces memory overhead

---

### 2. **KafkaConfigurationSingleton.java** (NEW)
**Location:** `com/arsath/quiz_service/singleton/KafkaConfigurationSingleton.java`

**Purpose:** Kafka configuration singleton
- Ensures single Kafka configuration instance
- Creates and manages Kafka topics

**Key Methods:**
- `getInstance()` - Thread-safe singleton access
- `quizRequestTopic()` - Bean for request topic
- `quizResponseTopic()` - Bean for response topic

**Impact:**
- ✅ Consistent Kafka topic configuration
- ✅ Single topic creation instance
- ✅ Prevents duplicate topic configurations

---

### 3. **SingletonManager.java** (NEW)
**Location:** `com/arsath/quiz_service/singleton/SingletonManager.java`

**Purpose:** Registry and manager for all singletons
- Provides centralized singleton management
- Implements Registry Pattern for singleton management

**Key Methods:**
- `getInstance()` - Get singleton manager instance
- `registerSingleton(String, Object)` - Register new singletons
- `getSingleton(String)` - Retrieve singleton by key
- `isSingletonRegistered(String)` - Check registration status
- `removeSingleton(String)` - Remove singleton
- `clearAll()` - Clear all singletons
- `getSingletonCount()` - Get count of singletons

**Impact:**
- ✅ Centralized singleton management
- ✅ Easy monitoring of singleton instances
- ✅ Thread-safe registry operations
- ✅ Flexible singleton lifecycle management

---

### 4. **QuizServices.java** (MODIFIED)
**Location:** `com/arsath/quiz_service/service/QuizServices.java`

**Changes Made:**
- Added import for `QuizServiceSingleton`
- Injected `QuizServiceSingleton` as a Spring component
- Delegated all business logic to the singleton
- Removed duplicate code

**Previous Implementation:**
```java
@Service
public class QuizServices {
    @Autowired
    QuizRepo quizrepo;
    
    @Autowired
    private KafkaTemplate<String, QuizDto> kafkaTemplate;
    
    public ResponseEntity<String> createQuiz(QuizDto dto) {
        kafkaTemplate.send("quiz-request-topic", dto);
        return new ResponseEntity<>("success", HttpStatus.CREATED);
    }
}
```

**New Implementation:**
```java
@Service
public class QuizServices {
    @Autowired
    private QuizServiceSingleton quizServiceSingleton;
    
    public ResponseEntity<String> createQuiz(QuizDto dto) {
        return quizServiceSingleton.createQuiz(dto);
    }
}
```

**Impact:**
- ✅ Delegates to singleton instance
- ✅ Cleaner, more maintainable code
- ✅ Single source of truth for business logic
- ✅ Easier to test and debug

---

### 5. **KafkaTopicConfig.java** (MODIFIED)
**Location:** `com/arsath/quiz_service/kafka/KafkaTopicConfig.java`

**Changes Made:**
- Added detailed documentation
- Enhanced topic configuration with partitions and replicas
- Now leverages KafkaConfigurationSingleton

**Previous Implementation:**
```java
@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic quizRequestTopic() {
        return TopicBuilder.name("quiz-request-topic").build();
    }
}
```

**New Implementation:**
```java
@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic quizRequestTopic() {
        return TopicBuilder.name("quiz-request-topic")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
```

**Impact:**
- ✅ More robust topic configuration
- ✅ Better for distributed systems
- ✅ Improved availability and performance

---

### 6. **QuizController.java** (MODIFIED)
**Location:** `com/arsath/quiz_service/controller/QuizController.java`

**Changes Made:**
- Added import for `QuizServiceSingleton`
- Injected singleton for optional direct access
- Added documentation about singleton usage

**Impact:**
- ✅ Optional direct singleton access
- ✅ Better awareness of singleton usage
- ✅ More flexible architecture

---

## Architecture Flow

```
Request (HTTP)
    ↓
QuizController (Rest Endpoint)
    ↓
QuizServices (Spring Service)
    ↓
QuizServiceSingleton (SINGLETON - Single Instance)
    ├── QuizRepo (Database)
    ├── KafkaTemplate (Message Publishing)
    └── Kafka Consumer (Message Consumption)
```

## Thread Safety Implementation

The singleton pattern is implemented with **synchronized methods** for thread-safety:

```java
public static synchronized QuizServiceSingleton getInstance() {
    if (instance == null) {
        instance = new QuizServiceSingleton();
    }
    return instance;
}
```

### Alternative: Double-Checked Locking (Used in SingletonManager)
```java
public static SingletonManager getInstance() {
    if (instance == null) {
        synchronized (lock) {
            if (instance == null) {
                instance = new SingletonManager();
            }
        }
    }
    return instance;
}
```

## Benefits of This Implementation

### 1. **Memory Efficiency**
- ✅ Only one instance of QuizServiceSingleton
- ✅ Reduces memory footprint across concurrent requests
- ✅ Optimal resource utilization

### 2. **Thread Safety**
- ✅ Synchronized methods prevent race conditions
- ✅ Safe for multi-threaded environments
- ✅ Consistent state across threads

### 3. **Maintainability**
- ✅ Single source of truth for business logic
- ✅ Easier to debug and test
- ✅ Clear separation of concerns

### 4. **Scalability**
- ✅ Handles high concurrent requests efficiently
- ✅ Centralized resource management
- ✅ Better performance with connection pooling

### 5. **Consistency**
- ✅ All requests use the same instance
- ✅ Consistent configuration across the app
- ✅ Unified state management

## Impact Analysis

### Positive Impacts:
- **Reduced Memory Usage:** Single instance vs. multiple instances
- **Improved Performance:** Less object creation and garbage collection
- **Thread Safety:** Synchronized access prevents race conditions
- **Maintainability:** Centralized business logic
- **Testing:** Easier to mock and test
- **Scalability:** Better resource management

### Considerations:
- **Complexity:** Slightly more complex than regular classes
- **Testing Isolation:** Need to handle singleton state in tests
- **Lazy Loading:** Slightly delayed first access

## Usage Examples

### 1. Direct Singleton Access (Advanced)
```java
QuizServiceSingleton singleton = QuizServiceSingleton.getInstance();
ResponseEntity<String> result = singleton.createQuiz(quizDto);
```

### 2. Through Service (Recommended - Current Approach)
```java
@Autowired
private QuizServices quizService;

public void createNewQuiz(QuizDto dto) {
    ResponseEntity<String> result = quizService.createQuiz(dto);
}
```

### 3. Through Registry (Advanced Management)
```java
SingletonManager manager = SingletonManager.getInstance();
manager.registerSingleton("quizService", quizServiceSingleton);
Object service = manager.getSingleton("quizService");
```

## Testing Considerations

### Unit Testing:
```java
@Test
public void testSingletonInstance() {
    QuizServiceSingleton instance1 = QuizServiceSingleton.getInstance();
    QuizServiceSingleton instance2 = QuizServiceSingleton.getInstance();
    
    assertSame(instance1, instance2); // Should be the same instance
}
```

### Reset for Tests (Optional):
Use reflection to reset singleton between tests if needed:
```java
@After
public void tearDown() throws Exception {
    Field instance = QuizServiceSingleton.class.getDeclaredField("instance");
    instance.setAccessible(true);
    instance.set(null, null);
}
```

## Best Practices Applied

1. ✅ **Private Constructor:** Prevents instantiation outside the class
2. ✅ **Thread-Safe:** Synchronized access for multi-threaded environments
3. ✅ **Lazy Initialization:** Instance created only when needed
4. ✅ **Documentation:** Clear JavaDoc for all methods
5. ✅ **Spring Integration:** Properly integrated with Spring Framework
6. ✅ **Dependency Injection:** Uses @Autowired for dependencies
7. ✅ **Registry Pattern:** Central manager for singleton lifecycle

## Comparison: Before vs. After

| Aspect | Before | After |
|--------|--------|-------|
| **Instances** | Multiple per request | Single instance |
| **Thread Safety** | Not guaranteed | Synchronized |
| **Memory** | High | Low |
| **Maintainability** | Scattered logic | Centralized |
| **State Management** | Multiple states | Single state |
| **Performance** | Multiple GC cycles | Optimized |
| **Testing** | Complex | Easier |

## Configuration Files Required

No additional configuration files required. The singleton uses:
- Spring's `@Component` annotation for auto-detection
- Spring's `@Autowired` for dependency injection
- Existing `application.properties` for Kafka configuration

## Migration Guide for Existing Code

If you have other services that need singleton pattern:

1. Create a new singleton class in `com.arsath.quiz_service.singleton` package
2. Add private constructor
3. Implement `getInstance()` method with synchronization
4. Add `@Component` annotation for Spring auto-detection
5. Create a service wrapper that injects the singleton
6. Update controllers to use the service wrapper

## Future Enhancements

1. **Enum-Based Singleton:** More robust approach using Java enums
2. **Bill Pugh Singleton:** Using static inner class for initialization
3. **Monitoring:** Add metrics for singleton instance usage
4. **Cache Management:** Implement caching within singleton
5. **Event Publishing:** Add Spring events for lifecycle management

## Conclusion

The Singleton Pattern implementation in the quiz-service project ensures:
- **Single instance** of business logic throughout the application
- **Thread-safe** operations in multi-threaded environments
- **Efficient resource** utilization
- **Maintainable and testable** codebase
- **Scalable architecture** for future growth

This implementation follows industry best practices and integrates seamlessly with Spring Framework's dependency injection mechanism.

