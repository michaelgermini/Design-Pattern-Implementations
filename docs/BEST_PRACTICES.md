# Design Patterns Best Practices

## Overview

This guide outlines the best practices for implementing and using design patterns effectively. Following these guidelines will help you create maintainable, scalable, and robust code.

## Table of Contents

1. [General Principles](#general-principles)
2. [Pattern Selection](#pattern-selection)
3. [Implementation Guidelines](#implementation-guidelines)
4. [Performance Considerations](#performance-considerations)
5. [Testing Strategies](#testing-strategies)
6. [Code Quality](#code-quality)
7. [Anti-patterns to Avoid](#anti-patterns-to-avoid)

## General Principles

### 1. SOLID Principles

Always follow SOLID principles when implementing design patterns:

- **S**ingle Responsibility Principle
- **O**pen/Closed Principle
- **L**iskov Substitution Principle
- **I**nterface Segregation Principle
- **D**ependency Inversion Principle

### 2. DRY (Don't Repeat Yourself)

Avoid code duplication by:
- Extracting common functionality into base classes
- Using composition over inheritance
- Creating reusable utility classes

### 3. KISS (Keep It Simple, Stupid)

- Choose the simplest solution that works
- Don't over-engineer with unnecessary patterns
- Prefer composition over complex inheritance hierarchies

## Pattern Selection

### When to Use Each Pattern

#### Creational Patterns

| Pattern | When to Use | When NOT to Use |
|---------|-------------|-----------------|
| **Singleton** | Global state, logging, configuration | When you need multiple instances |
| **Factory Method** | Object creation varies by subclass | Simple object creation |
| **Abstract Factory** | Creating families of related objects | Single object creation |
| **Builder** | Complex object construction | Simple object creation |
| **Prototype** | Expensive object creation, cloning | Simple object creation |

#### Structural Patterns

| Pattern | When to Use | When NOT to Use |
|---------|-------------|-----------------|
| **Adapter** | Integrating incompatible interfaces | When you can modify the source |
| **Decorator** | Adding functionality dynamically | When inheritance is simpler |
| **Bridge** | Separating abstraction from implementation | When abstraction is stable |
| **Composite** | Tree-like structures | Simple object hierarchies |
| **Facade** | Simplifying complex subsystems | When you need fine-grained control |

#### Behavioral Patterns

| Pattern | When to Use | When NOT to Use |
|---------|-------------|-----------------|
| **Observer** | One-to-many dependencies | When coupling is acceptable |
| **Strategy** | Multiple algorithms, runtime selection | When algorithm is fixed |
| **Command** | Undo/redo, queuing operations | Simple method calls |
| **State** | Object behavior changes with state | When state is simple |
| **Template Method** | Algorithm structure is fixed | When algorithm varies completely |

### Decision Matrix

```java
// Use this decision tree for pattern selection

if (needGlobalAccess && singleInstance) {
    use Singleton();
} else if (objectCreationVariesByType) {
    if (creatingFamilies) {
        use AbstractFactory();
    } else {
        use FactoryMethod();
    }
} else if (complexObjectConstruction) {
    use Builder();
} else if (expensiveObjectCreation) {
    use Prototype();
} else {
    use new Operator();
}
```

## Implementation Guidelines

### 1. Singleton Pattern

#### ✅ Good Implementation

```java
public class Singleton {
    private static volatile Singleton instance;
    
    private Singleton() {
        // Prevent instantiation
        if (instance != null) {
            throw new RuntimeException("Use getInstance()");
        }
    }
    
    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
    
    // For testing
    public static void resetInstance() {
        instance = null;
    }
}
```

#### ❌ Bad Implementation

```java
public class Singleton {
    public static Singleton instance = new Singleton(); // Eager loading
    
    public Singleton() {} // Public constructor
    
    public static Singleton getInstance() {
        return instance;
    }
}
```

### 2. Factory Method Pattern

#### ✅ Good Implementation

```java
// Abstract creator
abstract class Creator {
    abstract Product createProduct();
    
    public void useProduct() {
        Product product = createProduct();
        product.operation();
    }
}

// Concrete creator
class ConcreteCreator extends Creator {
    @Override
    Product createProduct() {
        return new ConcreteProduct();
    }
}
```

#### ❌ Bad Implementation

```java
class Creator {
    public Product createProduct(String type) {
        if ("A".equals(type)) {
            return new ProductA();
        } else if ("B".equals(type)) {
            return new ProductB();
        }
        return null; // Violates Open/Closed Principle
    }
}
```

### 3. Observer Pattern

#### ✅ Good Implementation

```java
interface Observer {
    void update(String message);
}

interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers(String message);
}

class ConcreteSubject implements Subject {
    private List<Observer> observers = new CopyOnWriteArrayList<>();
    
    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }
}
```

#### ❌ Bad Implementation

```java
class Subject {
    private List<Observer> observers = new ArrayList<>();
    
    public void addObserver(Observer observer) {
        observers.add(observer); // No duplicate check
    }
    
    public void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message); // Concurrent modification risk
        }
    }
}
```

### 4. Strategy Pattern

#### ✅ Good Implementation

```java
interface Strategy {
    void execute();
}

class Context {
    private Strategy strategy;
    
    public void setStrategy(Strategy strategy) {
        this.strategy = strategy;
    }
    
    public void executeStrategy() {
        if (strategy != null) {
            strategy.execute();
        }
    }
}
```

#### ❌ Bad Implementation

```java
class Context {
    public void executeStrategy(String type) {
        if ("A".equals(type)) {
            // Strategy A implementation
        } else if ("B".equals(type)) {
            // Strategy B implementation
        }
    }
}
```

## Performance Considerations

### 1. Memory Management

#### Singleton
- **Pros**: Minimal memory footprint
- **Cons**: Global state can cause memory leaks
- **Best Practice**: Use lazy initialization for expensive singletons

#### Factory
- **Pros**: Controlled object creation
- **Cons**: Slight overhead for factory method calls
- **Best Practice**: Cache frequently created objects

#### Observer
- **Pros**: Loose coupling
- **Cons**: Potential memory leaks if observers not removed
- **Best Practice**: Use WeakReference for observers

### 2. Thread Safety

#### Singleton
```java
// Thread-safe singleton
public class ThreadSafeSingleton {
    private static volatile ThreadSafeSingleton instance;
    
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

#### Observer
```java
// Thread-safe observer list
class ThreadSafeSubject {
    private List<Observer> observers = new CopyOnWriteArrayList<>();
    
    public void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }
}
```

### 3. Performance Optimization

#### Lazy Initialization
```java
class LazySingleton {
    private static volatile LazySingleton instance;
    
    public static LazySingleton getInstance() {
        if (instance == null) {
            synchronized (LazySingleton.class) {
                if (instance == null) {
                    instance = new LazySingleton();
                }
            }
        }
        return instance;
    }
}
```

#### Object Pooling
```java
class ObjectPool<T> {
    private Queue<T> pool = new ConcurrentLinkedQueue<>();
    private Supplier<T> factory;
    
    public T borrow() {
        T obj = pool.poll();
        return obj != null ? obj : factory.get();
    }
    
    public void release(T obj) {
        pool.offer(obj);
    }
}
```

## Testing Strategies

### 1. Unit Testing

#### Singleton Testing
```java
@Test
public void testSingleton() {
    Singleton instance1 = Singleton.getInstance();
    Singleton instance2 = Singleton.getInstance();
    
    assertSame(instance1, instance2);
    assertEquals(instance1.hashCode(), instance2.hashCode());
}

@After
public void cleanup() {
    Singleton.resetInstance(); // For testing
}
```

#### Factory Testing
```java
@Test
public void testFactoryMethod() {
    Creator creator = new ConcreteCreator();
    Product product = creator.createProduct();
    
    assertNotNull(product);
    assertTrue(product instanceof ConcreteProduct);
}
```

#### Observer Testing
```java
@Test
public void testObserver() {
    Subject subject = new ConcreteSubject();
    TestObserver observer = new TestObserver();
    
    subject.attach(observer);
    subject.notifyObservers("test message");
    
    assertEquals("test message", observer.getLastMessage());
}
```

### 2. Integration Testing

```java
@Test
public void testPatternIntegration() {
    // Test how patterns work together
    Creator creator = new ConcreteCreator();
    Product product = creator.createProduct();
    
    Observer observer = new ProductObserver();
    Subject subject = new ProductSubject();
    subject.attach(observer);
    
    subject.notifyObservers("Product created: " + product.getName());
    
    // Verify integration works correctly
}
```

### 3. Performance Testing

```java
@Test
public void testPerformance() {
    long startTime = System.currentTimeMillis();
    
    for (int i = 0; i < 10000; i++) {
        Singleton.getInstance();
    }
    
    long endTime = System.currentTimeMillis();
    assertTrue((endTime - startTime) < 100); // Should be fast
}
```

## Code Quality

### 1. Documentation

#### JavaDoc Standards
```java
/**
 * Thread-safe singleton implementation using double-checked locking.
 * 
 * <p>This singleton ensures that only one instance exists throughout
 * the application lifecycle and provides thread-safe access to it.</p>
 * 
 * <p>Usage example:</p>
 * <pre>{@code
 * Singleton instance = Singleton.getInstance();
 * instance.doSomething();
 * }</pre>
 * 
 * @author Your Name
 * @version 1.0
 * @since 1.0
 */
public class Singleton {
    // Implementation
}
```

#### Pattern Documentation
```java
/**
 * Factory Method Pattern Implementation
 * 
 * <p>This pattern defines an interface for creating objects but lets
 * subclasses decide which class to instantiate.</p>
 * 
 * <p>Participants:</p>
 * <ul>
 *   <li>Product: Interface for the objects being created</li>
 *   <li>ConcreteProduct: Implementation of the Product interface</li>
 *   <li>Creator: Abstract class that declares the factory method</li>
 *   <li>ConcreteCreator: Implementation of the Creator class</li>
 * </ul>
 */
```

### 2. Error Handling

#### Graceful Degradation
```java
class RobustSingleton {
    private static volatile RobustSingleton instance;
    
    public static RobustSingleton getInstance() {
        try {
            if (instance == null) {
                synchronized (RobustSingleton.class) {
                    if (instance == null) {
                        instance = new RobustSingleton();
                    }
                }
            }
            return instance;
        } catch (Exception e) {
            // Log error and return fallback
            logger.error("Failed to create singleton instance", e);
            return getFallbackInstance();
        }
    }
}
```

#### Validation
```java
class ValidatedFactory {
    public Product createProduct(String type) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Product type cannot be null or empty");
        }
        
        switch (type.toLowerCase()) {
            case "a":
                return new ProductA();
            case "b":
                return new ProductB();
            default:
                throw new IllegalArgumentException("Unknown product type: " + type);
        }
    }
}
```

### 3. Logging

```java
class LoggedSingleton {
    private static final Logger logger = LoggerFactory.getLogger(LoggedSingleton.class);
    private static volatile LoggedSingleton instance;
    
    public static LoggedSingleton getInstance() {
        if (instance == null) {
            synchronized (LoggedSingleton.class) {
                if (instance == null) {
                    logger.info("Creating new singleton instance");
                    instance = new LoggedSingleton();
                }
            }
        }
        return instance;
    }
}
```

## Anti-patterns to Avoid

### 1. Singleton Anti-patterns

#### ❌ Global State Abuse
```java
// Don't use singleton for everything
class GlobalState {
    private static GlobalState instance;
    private String userData;
    private String configData;
    private String cacheData;
    // Too many responsibilities
}
```

#### ❌ Hidden Dependencies
```java
// Don't hide singleton dependencies
class Service {
    public void doSomething() {
        // Hidden dependency on singleton
        Database.getInstance().query("SELECT * FROM users");
    }
}
```

### 2. Factory Anti-patterns

#### ❌ God Factory
```java
// Don't create one factory for everything
class GodFactory {
    public static Object create(String type) {
        switch (type) {
            case "user": return new User();
            case "product": return new Product();
            case "order": return new Order();
            case "payment": return new Payment();
            // Too many responsibilities
        }
    }
}
```

#### ❌ String-based Factory
```java
// Don't use strings for type selection
class StringFactory {
    public Product createProduct(String type) {
        if ("A".equals(type)) return new ProductA();
        if ("B".equals(type)) return new ProductB();
        return null; // Error-prone
    }
}
```

### 3. Observer Anti-patterns

#### ❌ Memory Leaks
```java
// Don't forget to remove observers
class LeakySubject {
    private List<Observer> observers = new ArrayList<>();
    
    public void addObserver(Observer observer) {
        observers.add(observer);
    }
    // Missing removeObserver method
}
```

#### ❌ Tight Coupling
```java
// Don't create tight coupling in observers
class TightlyCoupledObserver implements Observer {
    public void update(String message) {
        // Direct dependency on concrete implementation
        Database.getInstance().save(message);
        EmailService.getInstance().send(message);
    }
}
```

## Conclusion

Following these best practices will help you:

1. **Create maintainable code** that's easy to understand and modify
2. **Avoid common pitfalls** that lead to bugs and performance issues
3. **Write testable code** that can be thoroughly validated
4. **Build scalable systems** that can grow with your requirements
5. **Collaborate effectively** with other developers

Remember that design patterns are tools, not rules. Use them when they solve a real problem, not just because they're available. Always consider the trade-offs and choose the simplest solution that meets your requirements.

For more specific guidance on individual patterns, refer to the pattern-specific documentation in the `docs/` directory.
