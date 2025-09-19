
# Singleton Pattern

## Overview
The Singleton pattern ensures that a class has only one instance and provides a global point of access to that instance. It's one of the most fundamental creational patterns.

## Intent
- Ensure a class has only one instance
- Provide a global point of access to that instance
- Control object creation and lifecycle

## Object Creation Mechanism
The Singleton pattern uses a **controlled instantiation** mechanism:
- **Private Constructor**: Prevents external instantiation
- **Static Instance**: Holds the single instance
- **Static Access Method**: Provides controlled access to the instance
- **Lazy Initialization**: Creates instance only when first needed

## Structure

```java
public class Singleton {
    // Private static instance
    private static Singleton instance;
    
    // Private constructor prevents external instantiation
    private Singleton() {}
    
    // Public static method to access the instance
    public static Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```

## Implementation Examples

### Basic Singleton
```java
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private String connectionString;
    
    private DatabaseConnection() {
        this.connectionString = "jdbc:mysql://localhost:3306/mydb";
    }
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    public void connect() {
        System.out.println("Connecting to: " + connectionString);
    }
}
```

### Thread-Safe Singleton (Double-Checked Locking)
```java
public class ThreadSafeSingleton {
    private static volatile ThreadSafeSingleton instance;
    
    private ThreadSafeSingleton() {}
    
    public static ThreadSafeSingleton getInstance() {
        if (instance == null) {
            synchronized (ThreadSafeSingleton.class) {
                if (instance == null) {
                    instance = new ThreadSafeSingleton();
                }
            }
        }
        return instance;
    }
}
```

### Enum-Based Singleton (Recommended)
```java
public enum ConfigurationManager {
    INSTANCE;
    
    private String config;
    
    public void setConfig(String config) {
        this.config = config;
    }
    
    public String getConfig() {
        return config;
    }
}
```

## Usage Examples

### Configuration Management
```java
// Using the singleton
ConfigurationManager config = ConfigurationManager.INSTANCE;
config.setConfig("production");
System.out.println("Current config: " + config.getConfig());
```

### Database Connection Pool
```java
DatabaseConnection db = DatabaseConnection.getInstance();
db.connect();
```

## When to Use

### ✅ Use Singleton When:
- You need exactly one instance of a class
- The instance must be accessible from anywhere in the application
- You want to control object creation and lifecycle
- You need a global state or configuration
- You want to ensure thread-safe access to shared resources

### ❌ Don't Use Singleton When:
- You need multiple instances of the class
- The class has no state or behavior
- You want to test the class easily (singletons can make testing harder)
- You need to subclass the class
- You want to avoid global state

## Benefits
- **Controlled Access**: Ensures only one instance exists
- **Global Access**: Provides easy access from anywhere
- **Lazy Initialization**: Creates instance only when needed
- **Thread Safety**: Can be implemented with thread-safe mechanisms
- **Memory Efficiency**: Saves memory by avoiding multiple instances

## Drawbacks
- **Global State**: Can lead to hidden dependencies
- **Testing Difficulty**: Hard to mock or replace in tests
- **Thread Safety Complexity**: Requires careful implementation for thread safety
- **Violates Single Responsibility**: Can become a "god object"
- **Tight Coupling**: Creates dependencies on the singleton

## Best Practices

### 1. Thread Safety
```java
// Use double-checked locking or enum-based approach
public class SafeSingleton {
    private static volatile SafeSingleton instance;
    
    public static SafeSingleton getInstance() {
        if (instance == null) {
            synchronized (SafeSingleton.class) {
                if (instance == null) {
                    instance = new SafeSingleton();
                }
            }
        }
        return instance;
    }
}
```

### 2. Lazy Initialization
```java
// Use static inner class for lazy initialization
public class LazySingleton {
    private LazySingleton() {}
    
    private static class SingletonHolder {
        private static final LazySingleton INSTANCE = new LazySingleton();
    }
    
    public static LazySingleton getInstance() {
        return SingletonHolder.INSTANCE;
    }
}
```

### 3. Enum-Based (Recommended)
```java
// Most recommended approach - thread-safe by default
public enum BestSingleton {
    INSTANCE;
    
    public void doSomething() {
        // Implementation
    }
}
```

## Testing Considerations

### Mocking Singletons
```java
// Use dependency injection or factory methods for testing
public class TestableSingleton {
    private static TestableSingleton instance;
    
    public static void setInstance(TestableSingleton mockInstance) {
        instance = mockInstance;
    }
    
    public static TestableSingleton getInstance() {
        if (instance == null) {
            instance = new TestableSingleton();
        }
        return instance;
    }
}
```

## Related Patterns
- **Factory Method**: Can be used to create singleton instances
- **Abstract Factory**: Can manage multiple singleton instances
- **Prototype**: Alternative to singleton for object creation
- **Dependency Injection**: Modern alternative to singleton pattern

## Real-World Examples
- **Configuration Managers**: Application settings and configuration
- **Database Connections**: Connection pools and database access
- **Logging Systems**: Centralized logging functionality
- **Cache Managers**: Application-level caching
- **Service Locators**: Service discovery and access

## Performance Considerations
- **Memory Usage**: Minimal memory footprint (single instance)
- **Access Speed**: Fast access through static method
- **Initialization Cost**: One-time cost during first access
- **Thread Safety Overhead**: Minimal with proper implementation

## Anti-Patterns to Avoid

### 1. Eager Initialization Without Need
```java
// Don't do this unless you always need the instance
public class EagerSingleton {
    private static final EagerSingleton instance = new EagerSingleton();
    // Always created, even if never used
}
```

### 2. Non-Thread-Safe Implementation
```java
// Don't do this in multi-threaded environments
public class UnsafeSingleton {
    private static UnsafeSingleton instance;
    
    public static UnsafeSingleton getInstance() {
        if (instance == null) {
            instance = new UnsafeSingleton(); // Race condition!
        }
        return instance;
    }
}
```

### 3. Breaking Encapsulation
```java
// Don't expose internal state
public class BadSingleton {
    public static BadSingleton instance; // Public field!
    // This breaks encapsulation and control
}
```

## Summary
The Singleton pattern is essential for managing global state and ensuring single instances. While powerful, it should be used judiciously to avoid creating tight coupling and testing difficulties. The enum-based approach is generally recommended for its simplicity and thread safety.
