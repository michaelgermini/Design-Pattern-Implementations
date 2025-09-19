# Creational Design Patterns

This document provides comprehensive documentation for all creational design patterns implemented in this project.

## Overview

Creational patterns deal with object creation mechanisms, trying to create objects in a manner suitable to the situation. The basic form of object creation could result in design problems or added complexity to the design. Creational design patterns solve this problem by somehow controlling this object creation.

## 1. Singleton Pattern

### Purpose
Ensure a class has only one instance and provide a global point of access to it.

### Motivation
- Control access to shared resources (database connections, configuration settings)
- Ensure only one instance exists throughout the application lifecycle
- Provide a global access point to that instance

### Implementation
```java
public class Singleton {
    private static Singleton instance;
    private Singleton() {}
    
    public static Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```

### Usage Examples
- Database connection managers
- Configuration managers
- Logging systems
- Cache managers

### Benefits
- ✅ Guarantees single instance
- ✅ Global access point
- ✅ Lazy initialization
- ✅ Thread-safe implementations available

### Drawbacks
- ❌ Can make unit testing difficult
- ❌ Violates Single Responsibility Principle
- ❌ Can mask bad design

---

## 2. Factory Method Pattern

### Purpose
Define an interface for creating an object, but let subclasses decide which class to instantiate.

### Motivation
- Defer instantiation to subclasses
- Allow for different types of objects to be created
- Encapsulate object creation logic

### Implementation
```java
interface Creator {
    Product createProduct();
    void useProduct();
}

class ConcreteCreatorA implements Creator {
    @Override
    public Product createProduct() {
        return new ConcreteProductA();
    }
}
```

### Usage Examples
- UI component creation
- Document creation in word processors
- Game object spawning
- Plugin systems

### Benefits
- ✅ Encapsulates object creation
- ✅ Supports open/closed principle
- ✅ Allows for easy extension
- ✅ Promotes loose coupling

### Drawbacks
- ❌ Can lead to many small classes
- ❌ Increases complexity for simple cases

---

## 3. Abstract Factory Pattern

### Purpose
Create families of related objects without specifying their concrete classes.

### Motivation
- Ensure created objects are compatible with each other
- Support multiple product families
- Provide a unified interface for creating related objects

### Implementation
```java
interface GUIFactory {
    Button createButton();
    Checkbox createCheckbox();
}

class WindowsFactory implements GUIFactory {
    @Override
    public Button createButton() {
        return new WindowsButton();
    }
}
```

### Usage Examples
- Cross-platform UI frameworks
- Database access layers
- Theme systems
- Operating system abstractions

### Benefits
- ✅ Ensures product compatibility
- ✅ Easy to add new product families
- ✅ Client code is independent of concrete classes
- ✅ Supports multiple platforms

### Drawbacks
- ❌ Complex to implement
- ❌ Can be overkill for simple scenarios
- ❌ Difficult to extend with new product types

---

## 4. Builder Pattern

### Purpose
Construct complex objects step by step, allowing the same construction process to create different representations.

### Motivation
- Simplify construction of complex objects
- Allow for different object configurations
- Provide a fluent interface for object creation

### Implementation
```java
class ComputerBuilder {
    private Computer computer = new Computer();
    
    public ComputerBuilder setCPU(String cpu) {
        computer.setCPU(cpu);
        return this;
    }
    
    public Computer build() {
        return computer;
    }
}
```

### Usage Examples
- Configuration objects
- Complex data structures
- API request builders
- Database query builders

### Benefits
- ✅ Encapsulates complex construction logic
- ✅ Provides fluent interface
- ✅ Allows for immutable objects
- ✅ Supports different object configurations

### Drawbacks
- ❌ Requires many builder classes
- ❌ Can be verbose for simple objects
- ❌ Objects must be mutable during construction

---

## 5. Prototype Pattern

### Purpose
Create new objects by cloning existing ones, avoiding the cost of creating objects from scratch.

### Motivation
- Avoid expensive object creation
- Create objects without knowing their exact classes
- Reduce subclassing for object creation

### Implementation
```java
interface Prototype extends Cloneable {
    Prototype clone();
    void configure(String name, String content);
}

class Document implements Prototype {
    @Override
    public Prototype clone() {
        Document copy = new Document(this.type);
        copy.name = this.name;
        copy.content = this.content;
        return copy;
    }
}
```

### Usage Examples
- Document cloning (Word, Excel)
- Game object spawning
- Database record duplication
- Template systems

### Benefits
- ✅ Avoids expensive object creation
- ✅ Reduces subclassing
- ✅ Hides complexity of object creation
- ✅ Supports object registry

### Drawbacks
- ❌ Can be complex for deep copying
- ❌ Requires careful implementation of clone method
- ❌ May not work well with circular references

---

## 6. Improved Singleton Patterns

### Purpose
Provide thread-safe and efficient implementations of the Singleton pattern for different use cases.

### Motivation
- Handle concurrent access safely
- Provide lazy initialization for better performance
- Support different initialization strategies

### Implementation Variants

#### 1. Double-Checked Locking
```java
class DatabaseConnection {
    private static volatile DatabaseConnection instance;
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
}
```

#### 2. Enum-Based Singleton
```java
enum ConfigurationManager {
    INSTANCE;
    
    private String appName;
    private String version;
    
    ConfigurationManager() {
        this.appName = "Design Patterns App";
        this.version = "1.0.0";
    }
}
```

#### 3. Static Inner Class (Bill Pugh)
```java
class Logger {
    private static class LoggerHolder {
        private static final Logger INSTANCE = new Logger();
    }
    
    public static Logger getInstance() {
        return LoggerHolder.INSTANCE;
    }
}
```

### Usage Examples
- Database connections
- Configuration managers
- Logging systems
- Cache managers

### Benefits
- ✅ Thread-safe implementations
- ✅ Lazy initialization
- ✅ Multiple implementation approaches
- ✅ Serialization-safe (Enum-based)
- ✅ Reflection-safe (Enum-based)

### Drawbacks
- ❌ Still has Singleton pattern drawbacks
- ❌ Can be complex to implement correctly
- ❌ May not be suitable for all use cases

---

## Comparison Table

| Pattern | Complexity | Flexibility | Performance | Use Case |
|---------|------------|-------------|-------------|----------|
| Singleton | Low | Low | High | Global state |
| Factory Method | Medium | High | Medium | Object creation |
| Abstract Factory | High | High | Medium | Product families |
| Builder | Medium | High | Medium | Complex objects |
| Prototype | Medium | Medium | High | Object cloning |
| Improved Singleton | Medium | Low | High | Thread-safe global state |

## Best Practices

1. **Choose the Right Pattern**: Don't over-engineer. Use the simplest pattern that solves your problem.

2. **Consider Thread Safety**: Always consider concurrent access when implementing singletons.

3. **Favor Composition**: Use patterns that promote composition over inheritance.

4. **Document Your Choices**: Always document why you chose a particular pattern.

5. **Test Thoroughly**: Patterns can make testing more complex, so ensure good test coverage.

## Common Anti-Patterns

1. **Singleton Abuse**: Using singleton for everything, even when not needed.
2. **Factory Overkill**: Creating factories for simple object creation.
3. **Builder Complexity**: Using builder pattern for simple objects.
4. **Prototype Misuse**: Using prototype when simple copying would suffice.

## References

- Design Patterns: Elements of Reusable Object-Oriented Software (GoF)
- Head First Design Patterns
- Clean Code by Robert C. Martin
