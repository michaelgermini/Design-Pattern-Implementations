# Design Patterns Reference Guide

## Overview

This document provides a comprehensive reference for all **23 GoF (Gang of Four) design patterns** implemented in this project. Each pattern includes its purpose, implementation details, file location, and usage examples.

---

## 🏗️ Creational Patterns (5)

Creational patterns deal with object creation mechanisms, trying to create objects in a manner suitable to the situation.

### 1. Singleton Pattern
**File:** `src/main/java/ch/hearc/patterns/creation/Singleton.java`

**Purpose:** Ensures a class has only one instance and provides a global point of access to it.

**Key Features:**
- Thread-safe implementation
- Lazy initialization
- Global access point

**Usage:**
```java
Singleton instance = Singleton.getInstance();
instance.doSomething();
```

**When to Use:**
- Database connections
- Configuration settings
- Logging systems
- Caching mechanisms

---

### 2. Factory Method Pattern
**File:** `src/main/java/ch/hearc/patterns/creation/FactoryMethod.java`

**Purpose:** Defines an interface for creating objects but lets subclasses decide which class to instantiate.

**Key Features:**
- Encapsulates object creation
- Promotes loose coupling
- Supports extensibility

**Usage:**
```java
Creator creator = new ConcreteCreatorA();
Product product = creator.createProduct();
creator.useProduct();
```

**When to Use:**
- When you don't know the exact types of objects your code will work with
- When you want to provide users of your library or framework with a way to extend its internal components
- When you want to reuse existing objects instead of rebuilding them each time

---

### 3. Builder Pattern
**File:** `src/main/java/ch/hearc/patterns/creation/Builder.java`

**Purpose:** Constructs complex objects step by step, allowing the same construction process to create different representations.

**Key Features:**
- Fluent interface
- Step-by-step construction
- Director class for common configurations

**Usage:**
```java
Computer computer = new GamingComputerBuilder()
    .cpu("Intel i7")
    .ram("16GB")
    .storage("1TB")
    .gpu("RTX 3060")
    .motherboard("ASUS")
    .build();
```

**When to Use:**
- When you need to create complex objects with many optional parameters
- When you want to create immutable objects
- When you need to create different representations of the same object

---

### 4. Abstract Factory Pattern
**File:** `src/main/java/ch/hearc/patterns/creation/AbstractFactory.java`

**Purpose:** Creates families of related objects without specifying their concrete classes.

**Key Features:**
- Creates families of related objects
- Ensures compatibility between products
- Supports multiple product variants

**Usage:**
```java
AbstractFactory factory = new ModernFurnitureFactory();
Chair chair = factory.createChair();
Table table = factory.createTable();
```

**When to Use:**
- When you need to create families of related objects
- When you want to ensure compatibility between products
- When you need to support multiple product variants

---

### 5. Prototype Pattern
**File:** `src/main/java/ch/hearc/patterns/creation/PrototypeDemo.java`

**Purpose:** Creates new objects by cloning an existing object, known as the prototype.

**Key Features:**
- Object cloning
- Reduces object creation overhead
- Supports dynamic object creation

**Usage:**
```java
Prototype original = new ConcretePrototype("Original");
Prototype clone = original.clone();
```

**When to Use:**
- When object creation is expensive
- When you want to avoid building a class hierarchy of factories
- When instances of a class can have only a few different combinations of state

---

## 🏛️ Structural Patterns (7)

Structural patterns deal with object composition and relationships between entities.

### 6. Adapter Pattern
**File:** `src/main/java/ch/hearc/patterns/structural/Adapter.java`

**Purpose:** Allows incompatible interfaces to work together by wrapping an existing class with a new interface.

**Key Features:**
- Interface compatibility
- Legacy system integration
- Minimal code changes

**Usage:**
```java
Target target = new Adapter(new Adaptee());
target.request();
```

**When to Use:**
- When you want to use an existing class but its interface isn't compatible with your code
- When you want to create a reusable class that cooperates with classes that don't have compatible interfaces

---

### 7. Bridge Pattern
**File:** `src/main/java/ch/hearc/patterns/structural/Bridge.java`

**Purpose:** Decouples an abstraction from its implementation so that both can vary independently.

**Key Features:**
- Separation of abstraction and implementation
- Runtime binding
- Extensibility

**Usage:**
```java
Abstraction abstraction = new RefinedAbstraction(new ConcreteImplementorA());
abstraction.operation();
```

**When to Use:**
- When you want to avoid a permanent binding between an abstraction and its implementation
- When both the abstraction and implementation should be extensible by subclassing
- When changes in the implementation should not affect client code

---

### 8. Composite Pattern
**File:** `src/main/java/ch/hearc/patterns/structural/Composite.java`

**Purpose:** Composes objects into tree structures to represent part-whole hierarchies.

**Key Features:**
- Uniform treatment of individual and composite objects
- Recursive composition
- Tree structure management

**Usage:**
```java
Component leaf = new Leaf("Leaf");
Component composite = new Composite("Composite");
composite.add(leaf);
composite.operation();
```

**When to Use:**
- When you want to represent part-whole hierarchies of objects
- When you want clients to be able to ignore the difference between compositions of objects and individual objects

---

### 9. Decorator Pattern
**File:** `src/main/java/ch/hearc/patterns/structural/Decorator.java`

**Purpose:** Attaches additional responsibilities to an object dynamically.

**Key Features:**
- Dynamic behavior extension
- Single responsibility principle
- Open/closed principle

**Usage:**
```java
Component component = new ConcreteComponent();
component = new ConcreteDecoratorA(component);
component = new ConcreteDecoratorB(component);
component.operation();
```

**When to Use:**
- When you want to add responsibilities to individual objects dynamically and transparently
- When you want to add responsibilities that can be withdrawn
- When extension by subclassing is impractical

---

### 10. Facade Pattern
**File:** `src/main/java/ch/hearc/patterns/structural/Facade.java`

**Purpose:** Provides a unified interface to a set of interfaces in a subsystem.

**Key Features:**
- Simplified interface
- Subsystem encapsulation
- Reduced coupling

**Usage:**
```java
Facade facade = new Facade();
facade.operation();
```

**When to Use:**
- When you want to provide a simple interface to a complex subsystem
- When you want to decouple subsystems from clients and other subsystems
- When you want to layer your subsystems

---

### 11. Flyweight Pattern
**File:** `src/main/java/ch/hearc/patterns/structural/Flyweight.java`

**Purpose:** Uses sharing to support large numbers of fine-grained objects efficiently.

**Key Features:**
- Memory optimization
- Shared state
- Intrinsic vs extrinsic state

**Usage:**
```java
FlyweightFactory factory = new FlyweightFactory();
Flyweight flyweight = factory.getFlyweight("key");
flyweight.operation(extrinsicState);
```

**When to Use:**
- When an application uses a large number of objects
- When storage costs are high because of the sheer quantity of objects
- When most object state can be made extrinsic

---

### 12. Proxy Pattern
**File:** `src/main/java/ch/hearc/patterns/structural/Proxy.java`

**Purpose:** Provides a surrogate or placeholder for another object to control access to it.

**Key Features:**
- Access control
- Lazy initialization
- Remote access

**Usage:**
```java
Subject proxy = new Proxy();
proxy.request();
```

**When to Use:**
- When you need a more sophisticated reference than a simple pointer
- When you want to control access to an object
- When you want to add a wrapper and delegation to protect the real component from undue complexity

---

## 🎭 Behavioral Patterns (11)

Behavioral patterns deal with communication between objects, how objects interact and distribute responsibility.

### 13. Chain of Responsibility Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/ChainOfResponsibility.java`

**Purpose:** Passes requests along a chain of handlers until one of them handles the request.

**Key Features:**
- Request handling chain
- Dynamic handler assignment
- Decoupled sender and receiver

**Usage:**
```java
Handler handler = new ConcreteHandlerA();
handler.setNext(new ConcreteHandlerB());
handler.handle(request);
```

**When to Use:**
- When you want to issue a request to one of several objects without specifying the receiver explicitly
- When the set of objects that can handle a request should be specified dynamically

---

### 14. Command Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/Command.java`

**Purpose:** Encapsulates a request as an object, allowing you to parameterize clients with different requests.

**Key Features:**
- Request encapsulation
- Undo/redo support
- Queue operations

**Usage:**
```java
Command command = new ConcreteCommand(receiver);
Invoker invoker = new Invoker();
invoker.setCommand(command);
invoker.executeCommand();
```

**When to Use:**
- When you want to parameterize objects with operations
- When you want to queue operations, schedule their execution, or execute them remotely
- When you want to support undo operations

---

### 15. Iterator Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/Iterator.java`

**Purpose:** Provides a way to access elements of a collection sequentially without exposing its underlying representation.

**Key Features:**
- Sequential access
- Multiple traversal methods
- Encapsulated traversal logic

**Usage:**
```java
Iterator iterator = collection.createIterator();
while (iterator.hasNext()) {
    Object element = iterator.next();
    // Process element
}
```

**When to Use:**
- When you want to access a collection's contents without exposing its internal structure
- When you want to support multiple traversal methods for a collection
- When you want to provide a uniform interface for traversing different collection structures

---

### 16. Mediator Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/Mediator.java`

**Purpose:** Defines an object that encapsulates how a set of objects interact.

**Key Features:**
- Centralized communication
- Reduced coupling
- Simplified interactions

**Usage:**
```java
Mediator mediator = new ConcreteMediator();
Colleague colleague = new ConcreteColleague(mediator);
colleague.send("message");
```

**When to Use:**
- When a set of objects communicate in well-defined but complex ways
- When you want to avoid tight coupling between objects
- When you want to reuse an object in a different context

---

### 17. Memento Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/Memento.java`

**Purpose:** Captures and externalizes an object's internal state without violating encapsulation.

**Key Features:**
- State preservation
- Undo/redo support
- Encapsulated state

**Usage:**
```java
Originator originator = new Originator();
Caretaker caretaker = new Caretaker();
caretaker.saveState(originator.createMemento());
originator.restoreMemento(caretaker.getMemento());
```

**When to Use:**
- When you need to save and restore the state of an object
- When direct access to an object's state would expose implementation details and break encapsulation

---

### 18. Observer Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/Observer.java`

**Purpose:** Defines a one-to-many dependency between objects so that when one object changes state, all its dependents are notified.

**Key Features:**
- Event notification
- Loose coupling
- Broadcast communication

**Usage:**
```java
Subject subject = new ConcreteSubject();
Observer observer = new ConcreteObserver();
subject.attach(observer);
subject.setState("new state");
```

**When to Use:**
- When a change to one object requires changing others, and you don't know how many objects need to be changed
- When an object should be able to notify other objects without making assumptions about who those objects are

---

### 19. State Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/State.java`

**Purpose:** Allows an object to alter its behavior when its internal state changes.

**Key Features:**
- State-dependent behavior
- State transitions
- Encapsulated state logic

**Usage:**
```java
Context context = new Context();
context.setState(new ConcreteStateA());
context.request();
```

**When to Use:**
- When an object's behavior depends on its state, and it must change its behavior at run-time depending on that state
- When operations have large, multipart conditional statements that depend on the object's state

---

### 20. Strategy Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/Strategy.java`

**Purpose:** Defines a family of algorithms, encapsulates each one, and makes them interchangeable.

**Key Features:**
- Algorithm encapsulation
- Runtime strategy selection
- Eliminates conditional statements

**Usage:**
```java
Context context = new Context();
context.setStrategy(new ConcreteStrategyA());
context.executeStrategy();
```

**When to Use:**
- When you have a family of related algorithms and want to encapsulate them
- When you want to use different algorithms within an object and be able to switch from one algorithm to another at run time

---

### 21. Template Method Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/TemplateMethod.java`

**Purpose:** Defines the skeleton of an algorithm in a method, deferring some steps to subclasses.

**Key Features:**
- Algorithm skeleton
- Hook methods
- Code reuse

**Usage:**
```java
AbstractClass template = new ConcreteClass();
template.templateMethod();
```

**When to Use:**
- When you want to let clients extend only particular steps of an algorithm, but not the whole algorithm or its structure
- When you have several classes that contain almost identical algorithms with some minor differences

---

### 22. Visitor Pattern
**File:** `src/main/java/ch/hearc/patterns/behavioral/Visitor.java`

**Purpose:** Represents an operation to be performed on elements of an object structure.

**Key Features:**
- Operation separation
- Double dispatch
- Extensible operations

**Usage:**
```java
Visitor visitor = new ConcreteVisitor();
Element element = new ConcreteElement();
element.accept(visitor);
```

**When to Use:**
- When you want to perform operations on a collection of objects with different types
- When you want to add new operations to a class hierarchy without changing the classes
- When you want to separate algorithms from the objects on which they operate

---

## 🚀 Advanced Features

### 23. Pattern Combinations
**File:** `src/main/java/ch/hearc/patterns/examples/PatternCombinations.java`

**Purpose:** Demonstrates how multiple design patterns can be combined to solve complex problems.

**Features:**
- Factory + Strategy + Observer for e-commerce
- Singleton + Factory + Decorator for logging
- Real-world pattern integration

### 24. Performance Benchmarks
**File:** `src/main/java/ch/hearc/patterns/benchmarks/PatternBenchmark.java`

**Purpose:** Provides performance measurements and comparisons for different pattern implementations.

**Features:**
- Execution time measurement
- Memory usage analysis
- Performance optimization insights

### 25. Improved Builder Pattern
**File:** `src/main/java/ch/hearc/patterns/improvements/BuilderImprovements.java`

**Purpose:** Demonstrates advanced Builder pattern implementations with validation and immutability.

**Features:**
- Input validation
- Immutable objects
- Optional parameters
- Error handling

### 26. Performance Monitoring
**File:** `src/main/java/ch/hearc/patterns/improvements/PerformanceMonitoring.java`

**Purpose:** Provides real-time performance monitoring and optimization utilities.

**Features:**
- Performance metrics collection
- Memory usage tracking
- Thread safety monitoring
- Caching strategies

### 27. Advanced Testing
**File:** `src/main/java/ch/hearc/patterns/improvements/AdvancedTesting.java`

**Purpose:** Demonstrates advanced testing techniques for design patterns.

**Features:**
- Property-based testing
- Thread safety testing
- Integration testing
- Contract testing

---

## 📊 Project Statistics

- **23 Design Patterns** implemented (Complete GoF Collection)
- **6 Advanced Features** for monitoring and testing
- **3 Categories** of patterns (Creational, Structural, Behavioral)
- **100% English** documentation and code
- **Professional-grade** implementations with validation and error handling

---

## 🎯 Usage Guide

### Running Individual Patterns
```bash
# Compile the project
mvn clean compile

# Run a specific pattern
java -cp "target/classes" ch.hearc.patterns.Main singleton
java -cp "target/classes" ch.hearc.patterns.Main factory
java -cp "target/classes" ch.hearc.patterns.Main builder
# ... and so on for all 23 patterns
```

### Running All Patterns
```bash
java -cp "target/classes" ch.hearc.patterns.Main all
```

### Running Advanced Features
```bash
java -cp "target/classes" ch.hearc.patterns.Main combinations
java -cp "target/classes" ch.hearc.patterns.Main benchmark
java -cp "target/classes" ch.hearc.patterns.Main improved
java -cp "target/classes" ch.hearc.patterns.Main monitoring
java -cp "target/classes" ch.hearc.patterns.Main testing
```

---

## 📁 Project Structure

```
src/main/java/ch/hearc/patterns/
├── creation/           # Creational Patterns (5)
│   ├── Singleton.java
│   ├── FactoryMethod.java
│   ├── Builder.java
│   ├── AbstractFactory.java
│   └── PrototypeDemo.java
├── structural/         # Structural Patterns (7)
│   ├── Adapter.java
│   ├── Bridge.java
│   ├── Composite.java
│   ├── Decorator.java
│   ├── Facade.java
│   ├── Flyweight.java
│   └── Proxy.java
├── behavioral/         # Behavioral Patterns (11)
│   ├── ChainOfResponsibility.java
│   ├── Command.java
│   ├── Iterator.java
│   ├── Mediator.java
│   ├── Memento.java
│   ├── Observer.java
│   ├── State.java
│   ├── Strategy.java
│   ├── TemplateMethod.java
│   └── Visitor.java
├── examples/           # Pattern Combinations
├── benchmarks/         # Performance Benchmarks
├── improvements/       # Advanced Implementations
└── Main.java          # Main Entry Point
```

---

## 🎓 Learning Path

1. **Start with Creational Patterns** - Learn how objects are created
2. **Move to Structural Patterns** - Understand object composition and relationships
3. **Explore Behavioral Patterns** - Master object communication and responsibility
4. **Study Pattern Combinations** - See how patterns work together
5. **Analyze Performance** - Understand the impact of design choices
6. **Practice Advanced Features** - Apply patterns in real-world scenarios

---

## 🔧 Development Environment

- **Java Version:** 8 or higher
- **Build Tool:** Apache Maven
- **IDE:** Any Java IDE (IntelliJ IDEA, Eclipse, VS Code)
- **Testing:** JUnit 5

---

## 📚 Additional Resources

- **Design Patterns: Elements of Reusable Object-Oriented Software** by GoF
- **Head First Design Patterns** by Freeman & Robson
- **Clean Code** by Robert C. Martin
- **Refactoring** by Martin Fowler

---

*This project serves as both a learning resource and a practical reference for software design patterns. Each implementation includes comprehensive examples, performance considerations, and real-world usage scenarios.*
